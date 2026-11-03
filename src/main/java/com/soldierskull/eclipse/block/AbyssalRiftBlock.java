package com.soldierskull.eclipse.block;

import java.util.Random;

import com.soldierskull.eclipse.client.EclipseClientState;
import com.soldierskull.eclipse.world.dimension.AbyssTeleporter;
import com.soldierskull.eclipse.world.dimension.ModDimensions;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.Direction;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Bloco de "fenda" do Abyssal Rift: o plano que fica dentro da moldura de
 * obsidiana chorosa. Funciona como o portal do Nether (sem colisão,
 * atravessável), mas leva ao Abismo (e, de dentro do Abismo, de volta).
 *
 * O AXIS é o eixo ao longo do qual o plano se estende (mesma convenção do
 * NetherPortalBlock) e gira junto com a estrutura quando ela é gerada
 * rotacionada (ver {@link #rotate}).
 */
public class AbyssalRiftBlock extends Block {

    public static final EnumProperty<Direction.Axis> AXIS = EnumProperty.create(
            "axis", Direction.Axis.class, Direction.Axis.X, Direction.Axis.Z);

    private static final VoxelShape X_SHAPE = Block.box(0, 0, 6, 16, 16, 10);
    private static final VoxelShape Z_SHAPE = Block.box(6, 0, 0, 10, 16, 16);

    public AbyssalRiftBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(AXIS, Direction.Axis.X));
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(AXIS);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader world, BlockPos pos, ISelectionContext context) {
        return state.getValue(AXIS) == Direction.Axis.X ? X_SHAPE : Z_SHAPE;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        switch (rotation) {
            case COUNTERCLOCKWISE_90:
            case CLOCKWISE_90:
                return state.setValue(AXIS, state.getValue(AXIS) == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X);
            default:
                return state;
        }
    }

    @Override
    public void entityInside(BlockState state, World world, BlockPos pos, Entity entity) {
        if (world.isClientSide() || !(entity instanceof ServerPlayerEntity)) {
            return;
        }
        if (entity.isPassenger() || entity.isVehicle()) {
            return;
        }
        AbyssTeleporter.useRift((ServerPlayerEntity) entity, pos, state);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void animateTick(BlockState state, World world, BlockPos pos, Random random) {
        // O cliente recebe o estado do Eclipse via PacketSyncEclipse (EclipseClientState).
        boolean inAbyss = world.dimension().equals(ModDimensions.ABYSS);
        if (!inAbyss && !EclipseClientState.isActive(world.getGameTime())) {
            return; // fenda adormecida: sem particulas
        }
        for (int i = 0; i < 2; i++) {
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + random.nextDouble();
            double z = pos.getZ() + random.nextDouble();
            world.addParticle(ParticleTypes.PORTAL, x, y, z,
                    (random.nextDouble() - 0.5D) * 0.5D,
                    (random.nextDouble() - 0.5D) * 0.5D,
                    (random.nextDouble() - 0.5D) * 0.5D);
        }
    }
}