package com.soldierskull.eclipse.client.render;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.soldierskull.eclipse.block.CoffinBlock;
import com.soldierskull.eclipse.block.CoffinTileEntity;

import net.minecraft.block.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.model.IBakedModel;
import net.minecraft.client.renderer.tileentity.TileEntityRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraftforge.client.model.data.EmptyModelData;

/**
 * Desenha a tampa do caixão girando na dobradiça (aresta +x do modelo, a 14/16 de altura). Aberta
 * ela está a -125 graus; ao deitar, fecha em 6 ticks (suavizado). O corpo do caixão vem do modelo
 * do bloco (blockstates/coffin.json); o modelo da tampa (coffin_lid) é registrado como modelo
 * extra em CoffinClientEvents.
 */
public class CoffinRenderer extends TileEntityRenderer<CoffinTileEntity> {

    public static final ResourceLocation LID_MODEL = new ResourceLocation("eclipse", "block/coffin_lid");
    private static final float OPEN_ANGLE = -125.0F;

    public CoffinRenderer(TileEntityRendererDispatcher dispatcher) {
        super(dispatcher);
    }

    @Override
    public void render(CoffinTileEntity coffin, float partialTicks, MatrixStack matrix, IRenderTypeBuffer buffer,
                       int light, int overlay) {
        BlockState state = coffin.getBlockState();
        if (!(state.getBlock() instanceof CoffinBlock)) {
            return;
        }
        coffin.ensureInitialized();
        float progress = MathHelper.lerp(partialTicks, coffin.prevProgress, coffin.progress);
        float eased = progress * progress * (3.0F - 2.0F * progress);
        float angle = OPEN_ANGLE * (1.0F - eased);

        IBakedModel lid = Minecraft.getInstance().getModelManager().getModel(LID_MODEL);
        IVertexBuilder consumer = buffer.getBuffer(RenderType.cutout());

        matrix.pushPose();
        // o modelo aponta a cabeça para +z; gira como o "y" do blockstate (sentido horário visto de cima)
        matrix.translate(0.5D, 0.0D, 0.5D);
        matrix.mulPose(Vector3f.YP.rotationDegrees(-state.getValue(CoffinBlock.FACING).toYRot()));
        matrix.translate(-0.5D, 0.0D, -0.5D);
        // dobradiça
        matrix.translate(1.0D, 14.0D / 16.0D, 0.0D);
        matrix.mulPose(Vector3f.ZP.rotationDegrees(angle));
        matrix.translate(-1.0D, -14.0D / 16.0D, 0.0D);

        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(
                matrix.last(), consumer, state, lid, 1.0F, 1.0F, 1.0F, light, overlay, EmptyModelData.INSTANCE);
        matrix.popPose();
    }
}
