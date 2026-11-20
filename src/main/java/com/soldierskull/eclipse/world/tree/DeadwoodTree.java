package com.soldierskull.eclipse.world.tree;

import java.util.Random;

import net.minecraft.world.gen.feature.BaseTreeFeatureConfig;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.block.trees.Tree;

public class DeadwoodTree extends Tree {

    @Override
    protected ConfiguredFeature<BaseTreeFeatureConfig, ?> getConfiguredFeature(
            Random random,
            boolean largeHive) {

        return ModTreeFeatures.getDeadwoodTree();
    }
}