package com.soldierskull.eclipse.entity.supernatural.spawn;

import java.util.Random;

import com.soldierskull.eclipse.entity.supernatural.ModSupernaturalEntities;

import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.gen.Heightmap;

/**
 * Regras de spawn dos 6 mobs do Abismo (os mesmos listados em
 * data/eclipse/worldgen/biome/abyss.json). Sem este registro eles ficavam sem
 * regra de posicionamento: podiam nascer em qualquer espaço livre, inclusive
 * flutuando no meio da caverna.
 *
 * - Mobs de chão (Mão Abissal, Verme de Sangue, Carniçal de Cinzas, Diabrete
 *   de Brasa): precisam de um bloco sólido embaixo.
 * - Mobs voadores (Parasita do Éter, Observador do Vazio): sem restrição de
 *   chão.
 *
 * Em nenhum caso há exigência de escuridão: o Abismo não tem céu, e a luz
 * ambiente já é baixa. Como todo monstro, não nascem em dificuldade Pacífica.
 * Registrado a partir do FMLCommonSetupEvent (ver StructureRegistryHandler).
 */
public final class AbyssSpawnPredicates {

    private AbyssSpawnPredicates() {
    }

    public static void setup() {
        registerGround(ModSupernaturalEntities.ABYSSAL_HAND.get());
        registerGround(ModSupernaturalEntities.BLOOD_WORM.get());
        registerGround(ModSupernaturalEntities.ASH_GHOUL.get());
        registerGround(ModSupernaturalEntities.EMBER_IMP.get());

        registerFlying(ModSupernaturalEntities.AETHER_PARASITE.get());
        registerFlying(ModSupernaturalEntities.VOID_OBSERVER.get());
    }

    private static void registerGround(EntityType<? extends MobEntity> type) {
        EntitySpawnPlacementRegistry.register(type,
                EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                AbyssSpawnPredicates::canSpawnOnGround);
    }

    private static void registerFlying(EntityType<? extends MobEntity> type) {
        EntitySpawnPlacementRegistry.register(type,
                EntitySpawnPlacementRegistry.PlacementType.NO_RESTRICTIONS,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                AbyssSpawnPredicates::canSpawnInAir);
    }

    private static boolean canSpawnOnGround(EntityType<? extends MobEntity> type, IServerWorld world,
                                            SpawnReason reason, BlockPos pos, Random random) {
        return world.getDifficulty() != Difficulty.PEACEFUL
                && MobEntity.checkMobSpawnRules(type, world, reason, pos, random);
    }

    private static boolean canSpawnInAir(EntityType<? extends MobEntity> type, IServerWorld world,
                                         SpawnReason reason, BlockPos pos, Random random) {
        return world.getDifficulty() != Difficulty.PEACEFUL;
    }
}
