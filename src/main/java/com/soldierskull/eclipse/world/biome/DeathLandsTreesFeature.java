package com.soldierskull.eclipse.world.biome;

import java.util.Random;

import com.soldierskull.eclipse.block.ModBlocks;
import com.soldierskull.eclipse.world.tree.ModTreeFeatures;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;

/** Gera 2 ou 3 árvores mortas por chunk nas Death Lands (Overworld e Abismo). */
public class DeathLandsTreesFeature extends Feature<NoFeatureConfig> {

    public DeathLandsTreesFeature() {
        super(NoFeatureConfig.CODEC);
    }

    @Override
    public boolean place(ISeedReader world, ChunkGenerator generator, Random random,
            BlockPos origin, NoFeatureConfig config) {

        int target = 2 + random.nextInt(2);
        int placed = 0;

        for (int attempt = 0; attempt < 14 && placed < target; attempt++) {
            int x = origin.getX() + random.nextInt(16);
            int z = origin.getZ() + random.nextInt(16);
            BlockPos ground = findGround(world, x, z);
            if (ground == null) {
                continue;
            }
            if (ModTreeFeatures.getDeadwoodTree().place(world, generator, random, ground.above())) {
                placed++;
            }
        }
        return placed > 0;
    }

    private BlockPos findGround(ISeedReader world, int x, int z) {
        int top = world.getHeight(Heightmap.Type.WORLD_SURFACE_WG, x, z);
        if (top > 120) {
            top = 120;
        }
        for (int y = top; y > 2; y--) {
            BlockPos pos = new BlockPos(x, y, z);
            if (!world.getBlockState(pos).is(ModBlocks.DEATH_GRASS_BLOCK.get())) {
                continue;
            }
            for (int h = 1; h <= 9; h++) {
                if (!world.isEmptyBlock(pos.above(h))) {
                    return null;
                }
            }
            return pos;
        }
        return null;
    }
}
