package com.soldierskull.eclipse.world.structures;

import com.mojang.serialization.Codec;

import net.minecraft.util.math.MutableBoundingBox;
import net.minecraft.util.registry.DynamicRegistries;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraft.world.gen.feature.structure.Structure;
import net.minecraft.world.gen.feature.template.TemplateManager;

/**
 * Abyssal Rift: moldura de obsidiana chorosa na superfície do mundo comum
 * que serve de entrada para a dimensão do Abismo (ver AbyssalRiftBlock e
 * AbyssTeleporter). Peça única, mesmo padrão de {@link HunterCampStructure}.
 */
public class AbyssalRiftStructure extends Structure<NoFeatureConfig> {

    public AbyssalRiftStructure(Codec<NoFeatureConfig> codec) {
        super(codec);
    }

    /** Mesmo bugfix do step() documentado em AbyssalRuinsStructure. */
    @Override
    public GenerationStage.Decoration step() {
        return GenerationStage.Decoration.SURFACE_STRUCTURES;
    }

    @Override
    public IStartFactory<NoFeatureConfig> getStartFactory() {
        return Start::new;
    }

    public static class Start extends CarvingStart {

        private static final int MAX_DEPTH = 1;

        public Start(Structure<NoFeatureConfig> structure, int chunkX, int chunkZ,
                     MutableBoundingBox box, int references, long seed) {
            super(structure, chunkX, chunkZ, box, references, seed);
        }

        @Override
        protected boolean underground() {
            return false;
        }

        @Override
        public void generatePieces(DynamicRegistries dynamicRegistries, ChunkGenerator generator,
                                   TemplateManager templateManager, int chunkX, int chunkZ,
                                   Biome biome, NoFeatureConfig config) {
            // Altura pela media do terreno sob a pegada, esvaziamento do volume e fundacao: ver CarvingStart.
            this.addGroundedPieces(dynamicRegistries, generator, templateManager, chunkX, chunkZ, "abyssal_rift");
        }
    }
}
