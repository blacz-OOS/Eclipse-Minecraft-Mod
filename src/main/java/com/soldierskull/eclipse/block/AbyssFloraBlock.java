package com.soldierskull.eclipse.block;

import java.util.function.Predicate;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.BushBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.IBlockReader;

/** Planta do Abismo: so sobrevive em certos chaos (soul sand, pedra, grama morta...). Modelo "cross" vanilla. */
public class AbyssFloraBlock extends BushBlock {

    private static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 12.0D, 14.0D);

    private final Predicate<BlockState> ground;

    public AbyssFloraBlock(Properties properties, Predicate<BlockState> ground) {
        super(properties);
        this.ground = ground;
    }

    /** Chao valido para esta planta (usado tambem pela geracao do mundo). */
    public boolean canGrowOn(BlockState state) {
        return this.ground.test(state);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, IBlockReader world, BlockPos pos) {
        return this.ground.test(state);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader world, BlockPos pos, ISelectionContext context) {
        return SHAPE;
    }
}
