package com.soldierskull.eclipse.world.tree;

import com.soldierskull.eclipse.block.ModBlocks;

import net.minecraft.block.Blocks;
import net.minecraft.world.gen.feature.BaseTreeFeatureConfig;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.FeatureSpread;
import net.minecraft.world.gen.feature.TwoLayerFeature;
import net.minecraft.world.gen.foliageplacer.BlobFoliagePlacer;
import net.minecraft.world.gen.trunkplacer.StraightTrunkPlacer;
import net.minecraft.world.gen.blockstateprovider.SimpleBlockStateProvider;

public final class ModTreeFeatures {

    private ModTreeFeatures() {
    }

    public static ConfiguredFeature<BaseTreeFeatureConfig, ?> getDeadwoodTree() {

        return new DeadwoodTreeFeature().configured(

                new BaseTreeFeatureConfig.Builder(

                        // Tronco
                        new SimpleBlockStateProvider(
                                ModBlocks.DEADWOOD_LOG.get()
                                        .defaultBlockState()
                        ),

                        // Folhas
                        // Não serão usadas pela nossa Feature.
                        new SimpleBlockStateProvider(
                                Blocks.AIR.defaultBlockState()
                        ),

                        /*
                         * Configuração obrigatória da árvore vanilla.
                         * Nossa DeadwoodTreeFeature ignora a copa.
                         */
                        new BlobFoliagePlacer(
                                FeatureSpread.fixed(1),
                                FeatureSpread.fixed(0),
                                1
                        ),

                        new StraightTrunkPlacer(
                                1,
                                0,
                                0
                        ),

                        new TwoLayerFeature(
                                1,
                                0,
                                1
                        )

                )
                        .ignoreVines()
                        .build()
        );
    }
}