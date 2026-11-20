package com.soldierskull.eclipse.entity.supernatural.brasilianwerewolf;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.soldierskull.eclipse.Eclipse;
import com.soldierskull.eclipse.entity.supernatural.ModSupernaturalEntities;
import com.soldierskull.eclipse.event.eclipse.EclipseEventManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Surgimento do boss Brasilian Werewolf.
 *
 * Regras:
 *  - existe no máximo UM por vez no mundo (guardado em BrasilianWerewolfData; um segundo que tente
 *    entrar no mundo é barrado enquanto o primeiro estiver vivo);
 *  - só surge durante o ECLIPSE, e só em 1 de cada 7 Eclipses (sorteio de 1/7 feito quando o
 *    Eclipse começa e guardado no mundo, então reiniciar o jogo no meio não sorteia de novo);
 *  - num Eclipse sorteado, nasce na primeira checagem (a cada 10s) em que algum jogador do
 *    Overworld esteja em bioma de mata (floresta, selva, taiga, savana, planície) - ou seja,
 *    nunca no Abismo nem nas Terras Mortas;
 *  - nasce de 28 a 40 blocos do jogador escolhido, com um uivo de aviso.
 *
 * Não há spawn natural por bioma: uma futura estrutura deve usar {@link #canSpawn(ServerWorld)}
 * e {@link #trySpawnNear(ServerWorld, ServerPlayerEntity)} para respeitar o limite de um por vez.
 */
@Mod.EventBusSubscriber(modid = Eclipse.MOD_ID)
public final class BrasilianWerewolfSpawnHandler {

    private static final int CHECK_INTERVAL_TICKS = 200;
    /** 1 chance em 7 por Eclipse. */
    private static final int ECLIPSE_ODDS = 7;
    private static final double MIN_DISTANCE = 28.0D;
    private static final double MAX_DISTANCE = 40.0D;

    private BrasilianWerewolfSpawnHandler() {
    }

    /** Há (ou pode haver) um Brasilian Werewolf vivo? */
    public static boolean canSpawn(ServerWorld world) {
        BrasilianWerewolfData data = BrasilianWerewolfData.get(world);
        UUID id = data.getBossId();
        if (id == null) {
            return true;
        }
        // Boss registrado: só libera se ele estiver carregado e morto (num chunk descarregado, presume-se vivo).
        Entity boss = world.getEntity(id);
        return boss != null && !boss.isAlive();
    }

    @SubscribeEvent
    public static void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world.isClientSide
                || event.world.dimension() != World.OVERWORLD
                || event.world.getGameTime() % CHECK_INTERVAL_TICKS != 0) {
            return;
        }
        ServerWorld world = (ServerWorld) event.world;
        BrasilianWerewolfData data = BrasilianWerewolfData.get(world);

        if (!EclipseEventManager.isActive(world)) {
            if (data.isInEclipse()) {
                data.endEclipse();
            }
            return;
        }
        if (!data.isInEclipse()) {
            data.beginEclipse(world.random.nextInt(ECLIPSE_ODDS) == 0);
        }
        if (!data.isEclipseWon() || data.isEclipseSpawned() || !canSpawn(world)) {
            return;
        }

        List<ServerPlayerEntity> candidates = new ArrayList<>();
        for (ServerPlayerEntity player : world.players()) {
            if (player.isAlive() && !player.isSpectator()
                    && isWolfBiome(world.getBiome(player.blockPosition()).getBiomeCategory())) {
                candidates.add(player);
            }
        }
        if (candidates.isEmpty()) {
            return;
        }
        ServerPlayerEntity target = candidates.get(world.random.nextInt(candidates.size()));
        if (trySpawnNear(world, target)) {
            data.setEclipseSpawned(true);
        }
    }

    /** Faz nascer o boss perto do jogador, se ainda não houver um. Retorna true se nasceu. */
    public static boolean trySpawnNear(ServerWorld world, ServerPlayerEntity player) {
        if (!canSpawn(world)) {
            return false;
        }
        double angle = world.random.nextDouble() * Math.PI * 2.0D;
        double dist = MIN_DISTANCE + world.random.nextDouble() * (MAX_DISTANCE - MIN_DISTANCE);
        int x = (int) Math.floor(player.getX() + Math.cos(angle) * dist);
        int z = (int) Math.floor(player.getZ() + Math.sin(angle) * dist);
        if (!world.hasChunkAt(new BlockPos(x, 64, z))) {
            return false;
        }
        int y = world.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);

        BrasilianWerewolfEntity boss = ModSupernaturalEntities.BRASILIAN_WEREWOLF.get().create(world);
        if (boss == null) {
            return false;
        }
        boss.moveTo(x + 0.5D, y, z + 0.5D, world.random.nextFloat() * 360.0F, 0.0F);
        boss.finalizeSpawn(world, world.getCurrentDifficultyAt(boss.blockPosition()),
                net.minecraft.entity.SpawnReason.EVENT, null, null);
        if (!world.addFreshEntity(boss)) {
            return false;
        }
        world.playSound(null, boss.blockPosition(), SoundEvents.WOLF_HOWL, SoundCategory.HOSTILE, 8.0F, 0.4F);
        player.displayClientMessage(new TranslationTextComponent("message.eclipse.brasilian_werewolf.spawn"), false);
        return true;
    }

    /** Barra um segundo Brasilian Werewolf (spawn por comando, ovo etc.) enquanto o primeiro vive. */
    @SubscribeEvent
    public static void onJoinWorld(EntityJoinWorldEvent event) {
        if (event.getWorld().isClientSide || !(event.getEntity() instanceof BrasilianWerewolfEntity)) {
            return;
        }
        ServerWorld world = (ServerWorld) event.getWorld();
        BrasilianWerewolfData data = BrasilianWerewolfData.get(world);
        UUID current = data.getBossId();
        UUID id = event.getEntity().getUUID();
        if (current != null && !current.equals(id)) {
            Entity other = world.getEntity(current);
            if (other != null && other.isAlive()) {
                event.setCanceled(true);
                return;
            }
        }
        data.setBossId(id);
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity().level.isClientSide || !(event.getEntity() instanceof BrasilianWerewolfEntity)) {
            return;
        }
        BrasilianWerewolfData data = BrasilianWerewolfData.get((ServerWorld) event.getEntity().level);
        if (event.getEntity().getUUID().equals(data.getBossId())) {
            data.setBossId(null);
        }
    }

    private static boolean isWolfBiome(Biome.Category c) {
        return c == Biome.Category.FOREST || c == Biome.Category.JUNGLE || c == Biome.Category.TAIGA
                || c == Biome.Category.SAVANNA || c == Biome.Category.PLAINS;
    }
}
