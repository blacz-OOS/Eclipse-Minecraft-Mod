package com.soldierskull.eclipse.alchemy;

import javax.annotation.Nullable;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.Potions;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.shapes.IBooleanFunction;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;

/**
 * Caldeirao do Eclipse: enche-se de agua (balde / garrafa de agua), recebe ingredientes com clique direito,
 * precisa de fogo ou lava embaixo e de Ritual Power de um altar proximo. Clique de mao vazia inicia a mistura;
 * agachado + mao vazia devolve os ingredientes. Receitas em data/eclipse/cauldron.
 */
public class EclipseCauldronBlock extends Block {

    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, 3);
    public static final BooleanProperty BREWING = BooleanProperty.create("brewing");

    private static final VoxelShape SHAPE = VoxelShapes.join(Block.box(0, 0, 0, 16, 16, 16),
            Block.box(2, 4, 2, 14, 16, 14), IBooleanFunction.ONLY_FIRST);

    public EclipseCauldronBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(LEVEL, 0).setValue(BREWING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(LEVEL, BREWING);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader world, BlockPos pos, ISelectionContext context) {
        return SHAPE;
    }

    @Override
    public boolean hasTileEntity(BlockState state) {
        return true;
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(BlockState state, IBlockReader world) {
        return new EclipseCauldronTileEntity();
    }

    @Override
    public ActionResultType use(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand,
                                BlockRayTraceResult hit) {
        if (world.isClientSide) {
            return ActionResultType.SUCCESS;
        }
        TileEntity te = world.getBlockEntity(pos);
        if (!(te instanceof EclipseCauldronTileEntity)) {
            return ActionResultType.PASS;
        }
        EclipseCauldronTileEntity cauldron = (EclipseCauldronTileEntity) te;
        ItemStack held = player.getItemInHand(hand);
        int level = state.getValue(LEVEL);

        if (cauldron.isBrewing()) {
            player.displayClientMessage(new TranslationTextComponent("message.eclipse.cauldron.brewing"), true);
            return ActionResultType.CONSUME;
        }

        // ---- agua ----
        if (held.getItem() == Items.WATER_BUCKET) {
            if (level < 3) {
                if (!player.abilities.instabuild) {
                    player.setItemInHand(hand, new ItemStack(Items.BUCKET));
                }
                world.setBlock(pos, state.setValue(LEVEL, 3), 3);
                world.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundCategory.BLOCKS, 1.0F, 1.0F);
            }
            return ActionResultType.CONSUME;
        }
        if (held.getItem() == Items.BUCKET) {
            if (level == 3 && cauldron.isEmpty()) {
                if (!player.abilities.instabuild) {
                    held.shrink(1);
                    giveOrDrop(player, new ItemStack(Items.WATER_BUCKET));
                }
                world.setBlock(pos, state.setValue(LEVEL, 0), 3);
                world.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundCategory.BLOCKS, 1.0F, 1.0F);
            }
            return ActionResultType.CONSUME;
        }
        if (held.getItem() == Items.POTION && PotionUtils.getPotion(held) == Potions.WATER) {
            if (level < 3) {
                if (!player.abilities.instabuild) {
                    held.shrink(1);
                    giveOrDrop(player, new ItemStack(Items.GLASS_BOTTLE));
                }
                world.setBlock(pos, state.setValue(LEVEL, level + 1), 3);
                world.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundCategory.BLOCKS, 1.0F, 1.0F);
            }
            return ActionResultType.CONSUME;
        }
        // garrafa vazia agachado = retira 1 nivel de agua (sem agachar, a garrafa entra como ingrediente)
        if (held.getItem() == Items.GLASS_BOTTLE && player.isShiftKeyDown()) {
            if (level > 0 && cauldron.isEmpty()) {
                if (!player.abilities.instabuild) {
                    held.shrink(1);
                    giveOrDrop(player, PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER));
                }
                world.setBlock(pos, state.setValue(LEVEL, level - 1), 3);
                world.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundCategory.BLOCKS, 1.0F, 1.0F);
            }
            return ActionResultType.CONSUME;
        }

        // ---- mao vazia ----
        if (held.isEmpty()) {
            if (player.isShiftKeyDown()) {
                cauldron.returnContents(player);
                player.displayClientMessage(new TranslationTextComponent("message.eclipse.cauldron.emptied"), true);
            } else {
                cauldron.tryStart(player, state);
            }
            return ActionResultType.CONSUME;
        }

        // ---- ingrediente ----
        // sem fogo/lava embaixo o caldeirao nao aceita ingredientes (so agua)
        if (!cauldron.hasHeat()) {
            player.displayClientMessage(new TranslationTextComponent("message.eclipse.cauldron.no_heat"), true);
            return ActionResultType.CONSUME;
        }
        if (level <= 0) {
            player.displayClientMessage(new TranslationTextComponent("message.eclipse.cauldron.no_water"), true);
            return ActionResultType.CONSUME;
        }
        if (cauldron.addItem(held)) {
            if (!player.abilities.instabuild) {
                held.shrink(1);
            }
            world.playSound(null, pos, SoundEvents.GENERIC_SPLASH, SoundCategory.BLOCKS, 0.4F, 1.4F);
            player.displayClientMessage(new TranslationTextComponent("message.eclipse.cauldron.added",
                    cauldron.getItemCount()), true);
        } else {
            player.displayClientMessage(new TranslationTextComponent("message.eclipse.cauldron.full"), true);
        }
        return ActionResultType.CONSUME;
    }

    private static void giveOrDrop(PlayerEntity player, ItemStack stack) {
        if (!player.inventory.add(stack)) {
            player.drop(stack, false);
        }
    }

    @Override
    public void onRemove(BlockState state, World world, BlockPos pos, BlockState newState, boolean isMoving) {
        if (state.getBlock() != newState.getBlock()) {
            TileEntity te = world.getBlockEntity(pos);
            if (te instanceof EclipseCauldronTileEntity && !world.isClientSide) {
                ((EclipseCauldronTileEntity) te).dropContentsIfIdle(world, pos);
            }
        }
        super.onRemove(state, world, pos, newState, isMoving);
    }
}
