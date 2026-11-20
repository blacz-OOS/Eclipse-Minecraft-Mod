package com.soldierskull.eclipse.world;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import com.soldierskull.eclipse.Eclipse;
import com.soldierskull.eclipse.block.ModOres;

import net.minecraft.block.Block;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.WorldGenRegistries;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.OreFeatureConfig;
import net.minecraft.world.gen.placement.Placement;
import net.minecraft.world.gen.placement.TopSolidRangeConfig;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * Geracao de minerios no mundo (Forge 1.16.5): cada minerio vira uma
 * ConfiguredFeature registrada no setup e adicionada aos biomas certos no
 * BiomeLoadingEvent, no estagio UNDERGROUND_ORES.
 *
 * Os minerios do Abismo so nascem no bioma eclipse:abyss; os demais, no
 * mundo comum (todos os biomas, ou so as categorias listadas). Todos
 * substituem pedra natural (stone/granite/diorite/andesite).
 *
 * Os numeros (tamanho da veia, quantidade por chunk, faixa de altura) estao
 * todos na lista GENS abaixo: ajuste ali para balancear.
 */
public final class OreGeneration {

    private static final ResourceLocation ABYSS_BIOME = new ResourceLocation(Eclipse.MOD_ID, "abyss");

    private enum Where { OVERWORLD, ABYSS }

    private static final class Gen {
        final String name;
        final Supplier<Block> block;
        final int veinSize;
        final int count;
        final int minY;
        final int maxY;
        final Where where;
        /** Categorias de bioma permitidas no mundo comum; null = todas. */
        final Set<Biome.Category> categories;
        ConfiguredFeature<?, ?> configured;

        Gen(String name, Supplier<Block> block, int veinSize, int count, int minY, int maxY,
            Where where, Set<Biome.Category> categories) {
            this.name = name;
            this.block = block;
            this.veinSize = veinSize;
            this.count = count;
            this.minY = minY;
            this.maxY = maxY;
            this.where = where;
            this.categories = categories;
        }
    }

    private static Set<Biome.Category> cats(Biome.Category... c) {
        return new HashSet<>(Arrays.asList(c));
    }

    private static final List<Gen> GENS = new ArrayList<>();

    static {
        // ---- Mundo comum ----
        GENS.add(new Gen("silver_ore", ModOres.SILVER.ore::get, 8, 6, 0, 64, Where.OVERWORLD, null));
        GENS.add(new Gen("ruby_ore", ModOres.RUBY.ore::get, 4, 3, 0, 24, Where.OVERWORLD, null));
        GENS.add(new Gen("espectum_ore", ModOres.ESPECTUM.ore::get, 4, 2, 0, 32, Where.OVERWORLD, null));
        // Lunar (lobisomem): montanhas, neve e taiga.
        GENS.add(new Gen("lunar_ore", ModOres.LUNAR.ore::get, 6, 5, 40, 120, Where.OVERWORLD,
                cats(Biome.Category.EXTREME_HILLS, Biome.Category.ICY, Biome.Category.TAIGA)));
        // Florium: florestas, selvas e pantanos.
        GENS.add(new Gen("florium_ore", ModOres.FLORIUM.ore::get, 6, 5, 16, 80, Where.OVERWORLD,
                cats(Biome.Category.FOREST, Biome.Category.JUNGLE, Biome.Category.SWAMP)));

        // ---- Abismo ----
        GENS.add(new Gen("tenebrium_ore", ModOres.TENEBRIUM.ore::get, 3, 2, 4, 40, Where.ABYSS, null));
        GENS.add(new Gen("cinderite_ore", ModOres.CINDERITE.ore::get, 7, 8, 8, 100, Where.ABYSS, null));
        GENS.add(new Gen("aetherite_ore", ModOres.AETHERITE.ore::get, 4, 3, 30, 110, Where.ABYSS, null));
    }

    private OreGeneration() {
    }

    /** Registra as ConfiguredFeatures. Ligado ao FMLCommonSetupEvent em Eclipse.java. */
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            for (Gen gen : GENS) {
                gen.configured = Feature.ORE
                        .configured(new OreFeatureConfig(
                                OreFeatureConfig.FillerBlockType.NATURAL_STONE,
                                gen.block.get().defaultBlockState(),
                                gen.veinSize))
                        .decorated(Placement.RANGE.configured(new TopSolidRangeConfig(gen.minY, 0, gen.maxY)))
                        .squared()
                        .count(gen.count);

                Registry.register(
                        WorldGenRegistries.CONFIGURED_FEATURE,
                        new ResourceLocation(Eclipse.MOD_ID, gen.name),
                        gen.configured);
            }
        });
    }

    /** Adiciona os minerios aos biomas. Ligado ao Forge event bus em Eclipse.java. */
    public static void onBiomeLoad(BiomeLoadingEvent event) {
        ResourceLocation name = event.getName();
        Biome.Category category = event.getCategory();
        if (name == null) {
            return;
        }

        boolean abyss = name.equals(ABYSS_BIOME)
                || name.equals(com.soldierskull.eclipse.world.biome.DeathLands.DEATH_LANDS_ABYSS);
        boolean overworldLike = !abyss
                && category != Biome.Category.NETHER
                && category != Biome.Category.THEEND
                && category != Biome.Category.NONE;

        for (Gen gen : GENS) {
            if (gen.configured == null) {
                continue;
            }
            boolean applies;
            if (gen.where == Where.ABYSS) {
                applies = abyss;
            } else {
                applies = overworldLike && (gen.categories == null || gen.categories.contains(category));
            }
            if (applies) {
                event.getGeneration().addFeature(GenerationStage.Decoration.UNDERGROUND_ORES, gen.configured);
            }
        }
    }
}
