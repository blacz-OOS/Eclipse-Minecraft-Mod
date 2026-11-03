package com.soldierskull.eclipse.block;

import com.soldierskull.eclipse.player.race.VampireBlood;

import net.minecraft.block.Block;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.material.PushReaction;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.state.properties.BedPart;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.block.BlockRenderType;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;

/**
 * Caixão do Vampiro: funciona como uma cama de 2 blocos (pé e cabeça), mas só vampiros podem
 * deitar nele, e só de dia (ver CoffinEvents). Com ninguém dentro a tampa fica aberta; ao deitar
 * (OCCUPIED) ela fecha com animação. O corpo (2 blocos) é desenhado pelo modelo do bloco do PÉ (o
 * da CABEÇA é vazio, ver blockstates/coffin.json) e a tampa pelo CoffinRenderer.
 */
public class CoffinBlock extends BedBlock {

    private static final VoxelShape SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 14.0D, 16.0D);

    public CoffinBlock(Properties properties) {
        super(DyeColor.BLACK, properties);
    }

    /** A cama do jogo é desenhada por um TileEntityRenderer; o caixão usa modelo comum. */
    @Override
    public BlockRenderType getRenderShape(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader world, BlockPos pos, ISelectionContext context) {
        return SHAPE;
    }

    /** A cama guarda só a cor; o caixão tem um TileEntity só no PÉ, para animar a tampa. */
    @Override
    public TileEntity newBlockEntity(IBlockReader world) {
        return null;
    }

    @Override
    public boolean hasTileEntity(BlockState state) {
        return state.getValue(PART) == BedPart.FOOT;
    }

    @Override
    public TileEntity createTileEntity(BlockState state, IBlockReader world) {
        return state.getValue(PART) == BedPart.FOOT ? new CoffinTileEntity() : null;
    }

    @Override
    public ActionResultType use(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockRayTraceResult hit) {
        if (world.isClientSide) {
            return ActionResultType.SUCCESS;
        }
        if (!VampireBlood.isVampire(player)) {
            player.displayClientMessage(new TranslationTextComponent("message.eclipse.coffin.vampires_only"), true);
            return ActionResultType.SUCCESS;
        }
        if (state.getValue(PART) != BedPart.HEAD) {
            pos = pos.relative(state.getValue(HorizontalBlock.FACING));
            state = world.getBlockState(pos);
            if (!state.is(this)) {
                return ActionResultType.CONSUME;
            }
        }
        if (state.getValue(OCCUPIED)) {
            player.displayClientMessage(new TranslationTextComponent("block.minecraft.bed.occupied"), true);
            return ActionResultType.SUCCESS;
        }
        player.startSleepInBed(pos).ifLeft(result -> {
            if (result == PlayerEntity.SleepResult.NOT_POSSIBLE_NOW) {
                player.displayClientMessage(new TranslationTextComponent("message.eclipse.coffin.only_day"), true);
            } else if (result.getMessage() != null) {
                player.displayClientMessage(result.getMessage(), true);
            }
        });
        return ActionResultType.SUCCESS;
    }

    /** Caixão não quica como a cama. */
    @Override
    public void fallOn(World world, BlockPos pos, Entity entity, float distance) {
        entity.causeFallDamage(distance, 1.0F);
    }

    @Override
    public void updateEntityAfterFallOn(IBlockReader world, Entity entity) {
        entity.setDeltaMovement(entity.getDeltaMovement().multiply(1.0D, 0.0D, 1.0D));
    }

    @Override
    public PushReaction getPistonPushReaction(BlockState state) {
        return PushReaction.DESTROY;
    }
}
