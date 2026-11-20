package com.soldierskull.eclipse.skills;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.GameType;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Efeitos de movimento que precisam de eventos próprios (não cabem em
 * BuffManager nem CombatEvents):
 *   - Salto Predatório (Lobisomem): dano em área ao aterrissar.
 *   - Forma de Névoa (Vampiro): atravessa blocos/mobs + dano ao atravessar mobs.
 *
 * CORRECAO DA FORMA DE NEVOA: antes ela só ligava player.noPhysics = true uma
 * vez. Isso nunca funcionava, por dois motivos: (1) PlayerEntity#tick reescreve
 * noPhysics = isSpectator() a cada tick, apagando o valor na hora; (2) o
 * movimento do jogador é decidido pelo CLIENTE, que continuaria colidindo com
 * os blocos de qualquer jeito. O único noclip que o cliente e o servidor
 * entendem sem pacote próprio é o do modo ESPECTADOR, então a névoa agora troca
 * o jogador para espectador pela duração e devolve o modo anterior ao final
 * (ou ao deslogar). O modo anterior fica gravado no PersistentData do jogador:
 * se o servidor cair no meio da névoa, o jogador volta ao normal no próximo login.
 */
@Mod.EventBusSubscriber(modid = "eclipse")
public class MovementEvents {

    private static final String FOG_PREV_GAMEMODE_KEY = "eclipse_fog_prev_gamemode";
    /** Quanto tempo o Salto Predatório fica "armado" esperando a aterrissagem. */
    private static final long JUMP_WINDOW_MILLIS = 15_000L;

    /** jogadorId -> epoch millis em que o Salto Predatório deixa de valer. */
    private static final Map<UUID, Long> PENDING_PREDATORY_JUMP = new HashMap<>();

    private static final class FogState {
        long endMillis;
        final GameType previous;
        final Vector3d startPos;

        FogState(long endMillis, GameType previous, Vector3d startPos) {
            this.endMillis = endMillis;
            this.previous = previous;
            this.startPos = startPos;
        }
    }

    /** jogadorId -> estado da Forma de Névoa em andamento. */
    private static final Map<UUID, FogState> FOG = new HashMap<>();

    private MovementEvents() {
    }

    // ---- Salto Predatório ----

    public static void markPredatoryJump(UUID playerId) {
        PENDING_PREDATORY_JUMP.put(playerId, System.currentTimeMillis() + JUMP_WINDOW_MILLIS);
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        LivingEntity entity = event.getEntityLiving();
        if (!(entity instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) entity;
        Long validUntil = PENDING_PREDATORY_JUMP.remove(player.getUUID());
        if (validUntil == null || System.currentTimeMillis() > validUntil) {
            return; // nunca aterrissou a tempo (agua, morte...): nao cancela uma queda qualquer depois
        }

        event.setCanceled(true); // o salto nao deveria machucar quem pulou

        List<LivingEntity> nearby = player.level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(2.5D), e -> e != player && e.isAlive());
        for (LivingEntity target : nearby) {
            target.hurt(DamageSource.playerAttack(player), 3.0F);
        }
    }

    // ---- Forma de Névoa ----

    /** Ativa a névoa por `durationMillis` (chamado por VampireSkillEffects.FORMA_DE_NEVOA). */
    public static void startFogForm(ServerPlayerEntity player, long durationMillis) {
        long end = System.currentTimeMillis() + durationMillis;
        FogState existing = FOG.get(player.getUUID());
        if (existing != null) {
            existing.endMillis = Math.max(existing.endMillis, end);
            return;
        }
        GameType previous = player.gameMode.getGameModeForPlayer();
        if (previous == GameType.SPECTATOR) {
            return; // ja esta como espectador (admin): nao mexe
        }
        FOG.put(player.getUUID(), new FogState(end, previous, player.position()));
        player.getPersistentData().putInt(FOG_PREV_GAMEMODE_KEY, previous.getId());
        player.setGameMode(GameType.SPECTATOR);
    }

    /**
     * Chamado a cada tick do jogador - precisa ser todo tick, não 1x/segundo, pra pegar
     * a colisão com mobs a tempo. Protegido contra chamada dupla no mesmo tick.
     */
    public static void tickFogForm(ServerPlayerEntity player) {
        FogState state = FOG.get(player.getUUID());
        if (state == null) {
            return;
        }
        if (!SkillUtil.throttle("fog:" + player.getUUID(), player.level.getGameTime(), 1)) {
            return;
        }
        if (System.currentTimeMillis() >= state.endMillis || !player.isAlive()) {
            endFogForm(player);
            return;
        }

        List<LivingEntity> overlapping = player.level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox(), e -> e != player && e.isAlive() && !e.isSpectator());
        for (LivingEntity target : overlapping) {
            // o proprio tempo de invulnerabilidade do alvo (10 ticks) limita quantos golpes acontecem
            target.hurt(DamageSource.playerAttack(player), 2.5F);
        }
    }

    /** Sai da névoa: devolve o modo de jogo e tira o jogador de dentro de blocos, se for o caso. */
    public static void endFogForm(ServerPlayerEntity player) {
        FogState state = FOG.remove(player.getUUID());
        if (state == null) {
            return;
        }
        player.setGameMode(state.previous);
        player.getPersistentData().remove(FOG_PREV_GAMEMODE_KEY);

        if (!player.level.noCollision(player, player.getBoundingBox())) {
            // terminou dentro de um bloco: sobe ate achar espaco livre; se nao achar, volta ao ponto de partida
            for (int dy = 1; dy <= 24; dy++) {
                AxisAlignedBB moved = player.getBoundingBox().move(0.0D, dy, 0.0D);
                if (player.level.noCollision(player, moved)) {
                    player.teleportTo(player.getX(), player.getY() + dy, player.getZ());
                    return;
                }
            }
            player.teleportTo(state.startPos.x, state.startPos.y, state.startPos.z);
        }
    }

    public static boolean isInFogForm(UUID playerId) {
        return FOG.containsKey(playerId);
    }

    /** Deslogou no meio da névoa: devolve o modo de jogo ANTES de o servidor salvar o jogador. */
    public static void onPlayerLoggedOut(ServerPlayerEntity player) {
        endFogForm(player);
        PENDING_PREDATORY_JUMP.remove(player.getUUID());
    }

    /** Recuperação pós-crash: se sobrou o modo anterior gravado e não há névoa em andamento, restaura. */
    public static void onPlayerLoggedIn(ServerPlayerEntity player) {
        if (FOG.containsKey(player.getUUID()) || !player.getPersistentData().contains(FOG_PREV_GAMEMODE_KEY)) {
            return;
        }
        GameType previous = GameType.byId(player.getPersistentData().getInt(FOG_PREV_GAMEMODE_KEY));
        player.getPersistentData().remove(FOG_PREV_GAMEMODE_KEY);
        player.setGameMode(previous);
        player.sendMessage(new StringTextComponent("\u00a77A névoa se dissipou."), player.getUUID());
    }
}
