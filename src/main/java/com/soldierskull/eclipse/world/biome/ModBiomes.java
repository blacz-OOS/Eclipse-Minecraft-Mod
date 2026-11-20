package com.soldierskull.eclipse.world.biome;

import com.soldierskull.eclipse.Eclipse;
import com.soldierskull.eclipse.block.ModBlocks;

import net.minecraft.block.Blocks;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeAmbience;
import net.minecraft.world.biome.BiomeGenerationSettings;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.gen.surfacebuilders.SurfaceBuilder;
import net.minecraft.world.gen.surfacebuilders.SurfaceBuilderConfig;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Registro em codigo do bioma Death Lands (Overworld).
 *
 * O Forge precisa que o bioma exista no registro nativo para poder usa-lo com
 * BiomeManager.addBiome (a tela "Criar Novo Mundo" ainda nao carrega datapacks).
 * Esta versao e apenas a base; o JSON data/eclipse/worldgen/biome/death_lands.json
 * a sobrescreve ao carregar o mundo, trazendo spawns, arvores e minerios.
 */
public final class ModBiomes {

    public static final DeferredRegister<Biome> BIOMES =
            DeferredRegister.create(ForgeRegistries.BIOMES, Eclipse.MOD_ID);

    public static final RegistryObject<Biome> DEATH_LANDS =
            BIOMES.register("death_lands", ModBiomes::createDeathLands);

    private ModBiomes() {
    }

    public static void register(IEventBus bus) {
        BIOMES.register(bus);
    }

    private static Biome createDeathLands() {
        BiomeGenerationSettings.Builder generation = new BiomeGenerationSettings.Builder()
                .surfaceBuilder(SurfaceBuilder.DEFAULT.configured(new SurfaceBuilderConfig(
                        ModBlocks.DEATH_GRASS_BLOCK.get().defaultBlockState(),
                        Blocks.DIRT.defaultBlockState(),
                        Blocks.GRAVEL.defaultBlockState())));

        return new Biome.Builder()
                .precipitation(Biome.RainType.NONE)
                .biomeCategory(Biome.Category.FOREST)
                .depth(0.1F)
                .scale(0.2F)
                .temperature(0.4F)
                .downfall(0.0F)
                .specialEffects(new BiomeAmbience.Builder()
                        .waterColor(3813968)
                        .waterFogColor(1771048)
                        .fogColor(1710618)
                        .skyColor(1315860)
                        .grassColorOverride(1710618)
                        .foliageColorOverride(2368548)
                        .build())
                .mobSpawnSettings(new MobSpawnInfo.Builder().build())
                .generationSettings(generation.build())
                .build();
    }
}
