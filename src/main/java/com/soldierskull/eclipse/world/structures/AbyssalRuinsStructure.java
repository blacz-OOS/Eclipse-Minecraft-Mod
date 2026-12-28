package com.soldierskull.eclipse.world.structures;

import com.mojang.serialization.Codec;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MutableBoundingBox;
import net.minecraft.util.registry.DynamicRegistries;

import net.minecraft.block.BlockState;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraft.world.gen.feature.structure.AbstractVillagePiece;
import net.minecraft.world.gen.feature.structure.Structure;
import net.minecraft.world.gen.feature.structure.StructurePiece;
import net.minecraft.world.gen.feature.structure.StructureStart;
import net.minecraft.world.gen.feature.template.TemplateManager;


/**
 * Estrutura Jigsaw das Abyssal Ruins.
 *
 * Compatível com Forge 1.16.5 utilizando Mojang Official Mappings.
 */
public class AbyssalRuinsStructure extends Structure<NoFeatureConfig> {

    public AbyssalRuinsStructure(Codec<NoFeatureConfig> codec) {
        super(codec);
    }

    /**
     * BUGFIX: a classe base Structure só preenche seu mapa privado
     * estático "STEP" (o que step() consulta) para as estruturas
     * vanilla, através de um método register() privado chamado no
     * carregamento da própria classe Structure. Nossa estrutura é
     * registrada pelo DeferredRegister do Forge, um caminho
     * totalmente diferente que nunca passa por aquele register()
     * privado - então o "STEP" nunca ganha uma entrada pra essa
     * estrutura, e o step() padrão (STEP.get(this)) sempre
     * retornava null aqui, causando NullPointerException em
     * Biome.lambda$new$17 na hora de construir QUALQUER bioma
     * (esse campo do Biome itera todas as estruturas registradas
     * globalmente, não só as do bioma específico).
     *
     * Como step() é público e não é final, sobrescrever aqui
     * resolve sem precisar de reflection.
     */
    @Override
    public GenerationStage.Decoration step() {
        return GenerationStage.Decoration.SURFACE_STRUCTURES;
    }

    @Override
    public IStartFactory<NoFeatureConfig> getStartFactory() {
        return Start::new;
    }

    public static class Start extends CarvingStart {

        /**
         * Profundidade máxima da geração Jigsaw.
         */
        /** Raiz + 2-3 trechos de poco + sala de descida + ~8 pecas de corredor/salas. */
        private static final int DEPTH = 14;

        /** Superficie do Abismo aceita para a entrada (ceu aberto, relevo de ~62 a ~150); salas vao ate perto do fundo. */
        private static final int GROUND_MIN = 62;
        private static final int GROUND_MAX = 150;
        private static final int MIN_Y = 8;

        /** Altura do chao achada na primeira coluna; as demais colunas procuram perto dela. */
        private int abyssRef = Integer.MIN_VALUE;

        @Override
        protected int sampleGround(ChunkGenerator generator, int x, int z) {
            IBlockReader column = generator.getBaseColumn(x, z);
            boolean first = abyssRef == Integer.MIN_VALUE;
            int top = first ? GROUND_MAX : abyssRef + MAX_SLOPE;
            int bottom = first ? GROUND_MIN : abyssRef - MAX_SLOPE - 1;
            BlockPos.Mutable p = new BlockPos.Mutable();
            for (int y = top; y >= bottom; y--) {
                p.set(x, y, z);
                BlockState here = column.getBlockState(p);
                if (here.isAir() || !here.getFluidState().isEmpty()) {
                    continue;
                }
                p.set(x, y + 1, z);
                if (column.getBlockState(p).isAir()) {
                    if (first) {
                        abyssRef = y + 1;
                    }
                    return y + 1;
                }
            }
            return first ? Integer.MIN_VALUE : abyssRef;
        }

        public Start(
                Structure<NoFeatureConfig> structure,
                int chunkX,
                int chunkZ,
                MutableBoundingBox box,
                int references,
                long seed
        ) {
            super(
                    structure,
                    chunkX,
                    chunkZ,
                    box,
                    references,
                    seed
            );
        }

        /** Subterranea: esvazia o volume inteiro de cada peca (salas e corredores ficam ocos). */
        @Override
        protected boolean underground() {
            return true;
        }

        /**
         * Na entrada do Abismo a peca 0 e a entrada de superficie (preserva o chao e ganha
         * fundacao). Deduzido do nome do template, pois nada do Start e salvo.
         */
        @Override
        protected boolean isSurfacePiece(StructurePiece piece) {
            return !this.pieces.isEmpty() && piece == this.pieces.get(0)
                    && piece instanceof AbstractVillagePiece
                    && ((AbstractVillagePiece) piece).getElement().toString().contains("entrance_surface");
        }

        @Override
        public void generatePieces(
                DynamicRegistries dynamicRegistries,
                ChunkGenerator generator,
                TemplateManager templateManager,
                int chunkX,
                int chunkZ,
                Biome biome,
                NoFeatureConfig config
        ) {
            // Entrada evidente no CHAO do Abismo + poco ate as salas subterraneas.
            this.abyssRef = Integer.MIN_VALUE;
            this.addGroundedPieces(dynamicRegistries, generator, templateManager,
                    chunkX, chunkZ, "abyssal_ruins/entrance_surface", DEPTH, MIN_Y);
        }
    }
}
