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

    private ModFeatures() {
    }

    public static void register(IEventBus bus) {
        FEATURES.register(bus);
    }
}
