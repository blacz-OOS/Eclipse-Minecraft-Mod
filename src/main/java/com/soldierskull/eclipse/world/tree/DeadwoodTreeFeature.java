package com.soldierskull.eclipse.world.tree;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import com.soldierskull.eclipse.block.ModBlocks;

import net.minecraft.block.BlockState;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.feature.BaseTreeFeatureConfig;
import net.minecraft.world.gen.feature.Feature;

public class DeadwoodTreeFeature extends Feature<BaseTreeFeatureConfig> {

    public DeadwoodTreeFeature() {
        super(BaseTreeFeatureConfig.CODEC);
    }

    @Override
    public boolean place(
            ISeedReader world,
            ChunkGenerator generator,
            Random random,
            BlockPos pos,
            BaseTreeFeatureConfig config) {

        // Precisa estar sobre terra/grama
        if (!Feature.isGrassOrDirt(world, pos.below())
                && !world.isStateAtPosition(pos.below(), st -> st.is(ModBlocks.DEATH_GRASS_BLOCK.get()))) {
            return false;
        }

        /*
         * ==========================================
         * TRONCO
         * ==========================================
         */

        BlockPos current = pos;

        int trunkHeight = 7;

        for (int y = 0; y < trunkHeight; y++) {

            // Pequeno desvio do tronco
            // para não ficar perfeitamente reto.
            if (y > 2 && random.nextInt(5) == 0) {

                int side = random.nextBoolean() ? 1 : -1;

                if (random.nextBoolean()) {
                    current = current.offset(side, 0, 0);
                } else {
                    current = current.offset(0, 0, side);
                }
            }

            placeLog(
                    world,
                    current,
                    logState(Direction.Axis.Y)
            );

            current = current.above();
        }

        /*
         * Ponto central do topo.
         */
        BlockPos top = current.below();

        /*
         * ==========================================
         * GALHOS PRINCIPAIS
         * ==========================================
         */

        List<Direction> directions = new ArrayList<>();

        directions.add(Direction.NORTH);
        directions.add(Direction.SOUTH);
        directions.add(Direction.EAST);
        directions.add(Direction.WEST);

        Collections.shuffle(directions, random);

        /*
         * 4 galhos principais.
         *
         * Todos nascem do topo ou
         * imediatamente abaixo dele.
         */
        for (int i = 0; i < 4; i++) {

            Direction direction = directions.get(i);

            BlockPos start = top;

            if (i >= 2) {
                start = top.below();
            }

            int length = 3 + random.nextInt(2);

            placeBranch(
                    world,
                    random,
                    start,
                    direction,
                    length
            );
        }

        /*
         * ==========================================
         * GALHOS SECUNDÁRIOS
         * ==========================================
         */

        if (random.nextBoolean()) {

            placeBranch(
                    world,
                    random,
                    top,
                    directions.get(0),
                    2
            );
        }

        if (random.nextBoolean()) {

            placeBranch(
                    world,
                    random,
                    top.below(),
                    directions.get(1),
                    2
            );
        }

        /*
         * ==========================================
         * PONTA DO TRONCO
         * ==========================================
         */

        if (random.nextBoolean()) {

            placeLog(
                    world,
                    top.above(),
                    logState(Direction.Axis.Y)
            );
        }

        return true;
    }

    /**
     * Cria um galho que se espalha para o lado
     * enquanto sobe gradualmente.
     */
    private void placeBranch(
            ISeedReader world,
            Random random,
            BlockPos start,
            Direction direction,
            int length) {

        BlockPos current = start;

        for (int i = 0; i < length; i++) {

            current = current.relative(direction);

            /*
             * A cada 2 blocos aproximadamente,
             * o galho sobe.
             */
            if (i > 0 && i % 2 == 0) {
                current = current.above();
            }

            placeLog(
                    world,
                    current,
                    logState(direction.getAxis())
            );
        }

        /*
         * Algumas pontas continuam mais uma vez
         * para cima, criando o aspecto de galho seco.
         */
        if (random.nextBoolean()) {

            current = current.above();

            placeLog(
                    world,
                    current,
                    logState(Direction.Axis.Y)
            );
        }
    }

    /**
     * Coloca o bloco apenas se estiver no ar.
     */
    private void placeLog(
            ISeedReader world,
            BlockPos pos,
            BlockState state) {

        if (Feature.isAir(world, pos)) {
            setBlock(world, pos, state);
        }
    }

    /**
     * Define a orientação do deadwood_log.
     */
    private BlockState logState(Direction.Axis axis) {

        BlockState state =
                ModBlocks.DEADWOOD_LOG.get().defaultBlockState();

        if (state.hasProperty(RotatedPillarBlock.AXIS)) {

            state = state.setValue(
                    RotatedPillarBlock.AXIS,
                    axis
            );
        }

        return state;
    }
}