package com.soldierskull.eclipse.world.biome;

import com.soldierskull.eclipse.Eclipse;

import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModFeatures {

    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, Eclipse.MOD_ID);

    public static final RegistryObject<Feature<NoFeatureConfig>> DEATH_LANDS_TREES =
            FEATURES.register("death_lands_trees", DeathLandsTreesFeature::new);

    // Flora do Abismo (ver block/AbyssFloraBlock e world/flora/AbyssFloraFeature)
    public static final RegistryObject<Feature<NoFeatureConfig>> ABYSS_GHOST_CAPS = FEATURES.register("abyss_ghost_caps",
            () -> new com.soldierskull.eclipse.world.flora.AbyssFloraFeature(
                    () -> (com.soldierskull.eclipse.block.AbyssFloraBlock) com.soldierskull.eclipse.block.ModBlocks.GHOST_CAP.get(), 5, false));
    public static final RegistryObject<Feature<NoFeatureConfig>> ABYSS_SOUL_BLOSSOMS = FEATURES.register("abyss_soul_blossoms",
            () -> new com.soldierskull.eclipse.world.flora.AbyssFloraFeature(
                    () -> (com.soldierskull.eclipse.block.AbyssFloraBlock) com.soldierskull.eclipse.block.ModBlocks.SOUL_BLOSSOM.get(), 4, false));
    public static final RegistryObject<Feature<NoFeatureConfig>> ABYSS_MURK_REEDS = FEATURES.register("abyss_murk_reeds",
            () -> new com.soldierskull.eclipse.world.flora.AbyssFloraFeature(
                    () -> (com.soldierskull.eclipse.block.AbyssFloraBlock) com.soldierskull.eclipse.block.ModBlocks.MURK_REED.get(), 6, false));
    public static final RegistryObject<Feature<NoFeatureConfig>> ABYSS_CRYSTAL_THISTLES = FEATURES.register("abyss_crystal_thistles",
            () -> new com.soldierskull.eclipse.world.flora.AbyssFloraFeature(
                    () -> (com.soldierskull.eclipse.block.AbyssFloraBlock) com.soldierskull.eclipse.block.ModBlocks.CRYSTAL_THISTLE.get(), 8, true));

    private ModFeatures() {
    }

    public static void register(IEventBus bus) {
        FEATURES.register(bus);
    }
}
