package com.soldierskull.eclipse.world.flora;

import java.util.Random;
import java.util.function.Supplier;

import com.soldierskull.eclipse.block.AbyssFloraBlock;

import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;

/**
 * Espalha uma planta do Abismo em tufos pequenos por chunk. Na superficie usa o heightmap; em modo
 * {@code underground} procura piso de caverna (ar sobre bloco valido) entre y=6 e y=60.
 */
public class AbyssFloraFeature extends Feature<NoFeatureConfig> {

    private final Supplier<AbyssFloraBlock> plant;
    private final int clusters;
    private final boolean underground;

    public AbyssFloraFeature(Supplier<AbyssFloraBlock> plant, int clusters, boolean underground) {
        super(NoFeatureConfig.CODEC);
        this.plant = plant;
        this.clusters = clusters;
        this.underground = underground;
    }

    @Override
    public boolean place(ISeedReader world, ChunkGenerator generator, Random random, BlockPos origin, NoFeatureConfig config) {
        AbyssFloraBlock block = this.plant.get();
        BlockState state = block.defaultBlockState();
        int placedTotal = 0;
        for (int c = 0; c < this.clusters; c++) {
            int cx = origin.getX() + random.nextInt(16);
            int cz = origin.getZ() + random.nextInt(16);
            int cy = this.underground ? 6 + random.nextInt(54) : world.getHeight(Heightmap.Type.WORLD_SURFACE_WG, cx, cz);
            int tufts = 3 + random.nextInt(4);
            for (int i = 0; i < tufts; i++) {
                int x = cx + random.nextInt(5) - 2;
                int z = cz + random.nextInt(5) - 2;
                BlockPos pos = this.underground
                        ? findCaveSpot(world, x, cy + random.nextInt(7) - 3, z, block)
                        : surfaceSpot(world, x, z, block);
                if (pos != null && world.isEmptyBlock(pos) && state.canSurvive(world, pos)) {
                    world.setBlock(pos, state, 2);
                    placedTotal++;
                }
            }
        }
        return placedTotal > 0;
    }

    private static BlockPos surfaceSpot(ISeedReader world, int x, int z, AbyssFloraBlock block) {
        int top = world.getHeight(Heightmap.Type.WORLD_SURFACE_WG, x, z);
        BlockPos pos = new BlockPos(x, top, z);
        return block.canGrowOn(world.getBlockState(pos.below())) ? pos : null;
    }

    /** Desce ate achar ar sobre um chao valido (ate 8 blocos). */
    private static BlockPos findCaveSpot(ISeedReader world, int x, int y, int z, AbyssFloraBlock block) {
        for (int dy = 0; dy < 8; dy++) {
            BlockPos pos = new BlockPos(x, y - dy, z);
            if (pos.getY() < 3) {
                return null;
            }
            if (world.isEmptyBlock(pos) && block.canGrowOn(world.getBlockState(pos.below()))) {
                return pos;
            }
        }
        return null;
    }
}
