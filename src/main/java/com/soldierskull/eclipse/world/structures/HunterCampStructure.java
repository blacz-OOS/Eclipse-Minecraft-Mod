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
 * Estrutura Jigsaw do Hunter Camp - ao contrário da Abyssal Ruins (várias
 * peças conectadas, subterrânea), esta é UMA peça só, na superfície
 * (Etapa 2: "Hunter Camp existe só como .nbt parado, nunca gerava no
 * mundo" - corrigido aqui). Mesmo padrão de {@link AbyssalRuinsStructure}
 * pra reaproveitar os bugfixes já resolvidos lá (STEP/step(),
 * STRUCTURES_REGISTRY, DimensionStructuresSettings via reflection - ver
 * {@link StructureRegistryHandler}).
 */
public class HunterCampStructure extends Structure<NoFeatureConfig> {

    public HunterCampStructure(Codec<NoFeatureConfig> codec) {
        super(codec);
    }

    /** Mesmo bugfix do step() documentado em AbyssalRuinsStructure - obrigatório pra não dar NPE na hora de construir QUALQUER bioma. */
    @Override
    public GenerationStage.Decoration step() {
        return GenerationStage.Decoration.SURFACE_STRUCTURES;
    }

    @Override
    public IStartFactory<NoFeatureConfig> getStartFactory() {
        return Start::new;
    }

    public static class Start extends CarvingStart {

        /** Peça única - não precisa de profundidade além de 1. */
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
            this.addGroundedPieces(dynamicRegistries, generator, templateManager, chunkX, chunkZ, "hunter_camp");
        }
    }
}
