package com.soldierskull.eclipse.skills;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.soldierskull.eclipse.entity.supernatural.ISupernaturalMob;
import com.soldierskull.eclipse.entity.supernatural.SupernaturalOrigin;
import com.soldierskull.eclipse.stats.PlayerStatsProvider;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingSetAttackTargetEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.server.ServerLifecycleHooks;

/**
 * Liga o sistema de skills ao jogo. Varias classes dizem "chamado por
 * ServerEvents.onPlayerTick / SkillTickEvents", mas esta ultima nao existia
 * no projeto. Se o ServerEvents ja chama alguns destes ticks, NAO ha problema
 * em manter os dois: DetectionEvents, TrapRegistry, MovementEvents.tickFogForm
 * e SkillPassiveEvents se protegem contra chamada dupla (SkillUtil.throttle),
 * e BuffManager/SummonRegistry/EclipseEventManager sao idempotentes.
 *
 * Tambem reaplica no login/respawn os modificadores permanentes de atributo
 * (Velocidade Predatoria, Forca Bestial, Pele de Ferro, Predador Alfa), que
 * nao sao salvos em NBT e se perdiam ao morrer.
 */
@Mod.EventBusSubscriber(modid = "eclipse")
public final class SkillTickEvents {

    /** Registry path da Garrafa de Sangue Vampirico (lang: item.eclipse.vampire_blood_bottle). */
    private static final String BLOOD_BOTTLE_PATH = "vampire_blood_bottle";
    /** Regeneracao Sanguinea: "dobra a cura da Garrafa" = 2x. Regeneracao Superior: "dobra novamente" = 4x no total. */
    private static final float REGEN_SANGUINEA_MULTIPLIER = 2.0F;
    private static final float REGEN_SUPERIOR_MULTIPLIER = 4.0F;

    /** Vida do jogador no instante em que ele comecou a beber a garrafa. */
    private static final Map<UUID, Float> HEALTH_AT_BOTTLE_START = new HashMap<>();

    private SkillTickEvents() {
    }

    // ---------------- Garrafa de Sangue Vampirico (Regeneracao Sanguinea / Superior) ----------------

    private static boolean isBloodBottle(ItemStack stack) {
        return stack.getItem().getRegistryName() != null
                && BLOOD_BOTTLE_PATH.equals(stack.getItem().getRegistryName().getPath());
    }

    @SubscribeEvent
    public static void onUseStart(LivingEntityUseItemEvent.Start event) {
        if (event.getEntityLiving() instanceof ServerPlayerEntity && isBloodBottle(event.getItem())) {
            HEALTH_AT_BOTTLE_START.put(event.getEntityLiving().getUUID(), event.getEntityLiving().getHealth());
        }
    }

    @SubscribeEvent
    public static void onUseStop(LivingEntityUseItemEvent.Stop event) {
        HEALTH_AT_BOTTLE_START.remove(event.getEntityLiving().getUUID()); // soltou antes de terminar: nada a dobrar
    }

    /**
     * O Finish dispara DEPOIS de o item aplicar a propria cura, entao a cura real da garrafa e
     * (vida agora - vida ao comecar a beber). A skill soma o que falta pro multiplicador, sem
     * depender de como a garrafa cura por dentro.
     */
    @SubscribeEvent
    public static void onUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntityLiving() instanceof ServerPlayerEntity) || !isBloodBottle(event.getItem())) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.getEntityLiving();
        Float before = HEALTH_AT_BOTTLE_START.remove(player.getUUID());
        if (before == null) {
            return;
        }
        float healed = player.getHealth() - before;
        if (healed <= 0.01F) {
            return;
        }
        player.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP).ifPresent(stats -> {
            float multiplier = 1.0F;
            if (stats.hasUnlockedSkill("vampiro_regeneracao_superior")) {
                multiplier = REGEN_SUPERIOR_MULTIPLIER;
            } else if (stats.hasUnlockedSkill("vampiro_regeneracao_sanguinea")) {
                multiplier = REGEN_SANGUINEA_MULTIPLIER;
            }
            if (multiplier > 1.0F) {
                player.heal(healed * (multiplier - 1.0F));
            }
        });
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != LogicalSide.SERVER
                || !(event.player instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.player;

        // todo tick: a Forma de Nevoa precisa pegar a colisao com mobs a tempo
        MovementEvents.tickFogForm(player);

        if (player.tickCount % 20 != 0) {
            return;
        }

        // 1x por segundo
        BuffManager.tick(player);
        player.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP).ifPresent(stats -> {
            DetectionEvents.tick(player, stats);
            SkillPassiveEvents.tickSecond(player, stats);
            if (stats.hasUnlockedSkill("cultistas_ritual_de_invocacao")
                    || stats.hasUnlockedSkill("cultistas_invocacao_superior")
                    || stats.hasUnlockedSkill("cultistas_voz_do_abismo")) {
                SummonEvents.tick(player);
            }
        });
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        int tick = server.getTickCount();

        if (tick % 20 == 0) {
            SummonRegistry.tick();
        }
        if (tick % 4 == 0) {
            TrapRegistry.tick();
        }
        for (ServerWorld world : server.getAllLevels()) {
            if (SkillUtil.throttle("eclipse:" + world.dimension().location(), world.getGameTime(), 1)) {
                EclipseEventManager.tick(world);
            }
        }
    }

    // ---------------- login / respawn / logout ----------------

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getPlayer() instanceof ServerPlayerEntity) {
            ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
            MovementEvents.onPlayerLoggedIn(player);
            reapplyAttributes(player);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getPlayer() instanceof ServerPlayerEntity) {
            reapplyAttributes((ServerPlayerEntity) event.getPlayer());
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getPlayer() instanceof ServerPlayerEntity) {
            ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
            MovementEvents.onPlayerLoggedOut(player); // devolve o modo de jogo ANTES de salvar
            BuffManager.clearAll(player.getUUID());
            DamageReduction.clearAll(player.getUUID());
            HEALTH_AT_BOTTLE_START.remove(player.getUUID());
            SkillUtil.forget(player.getUUID());
        }
    }

    private static void reapplyAttributes(ServerPlayerEntity player) {
        player.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP)
                .ifPresent(stats -> SkillAttributeHandler.reapplyAll(player, stats));
    }

    // ---------------- Marca do Culto ----------------

    /**
     * Marca do Culto: criaturas ABISSAIS deixam de escolher o Cultista marcado como
     * alvo, a menos que ele as tenha provocado (ferido recentemente).
     */
    @SubscribeEvent
    public static void onSetTarget(LivingSetAttackTargetEvent event) {
        LivingEntity target = event.getTarget();
        if (!(target instanceof ServerPlayerEntity) || !(event.getEntityLiving() instanceof MobEntity)) {
            return;
        }
        MobEntity mob = (MobEntity) event.getEntityLiving();
        if (!(mob instanceof ISupernaturalMob)
                || ((ISupernaturalMob) mob).getSupernaturalOrigin() != SupernaturalOrigin.ABYSSAL) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) target;
        if (mob.getLastHurtByMob() == player) {
            return; // foi provocada: ataca normalmente
        }
        player.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP).ifPresent(stats -> {
            if (stats.hasUnlockedSkill("cultistas_marca_do_culto")) {
                mob.setTarget(null);
            }
        });
    }
}
