package com.soldierskull.eclipse.entity.supernatural.brasilianwerewolf;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.soldierskull.eclipse.Eclipse;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

/** Textura 128x128: textures/entity/brasilian_werewolf.png (a mesma do modelo Blockbench). */
public class BrasilianWerewolfRenderer extends MobRenderer<BrasilianWerewolfEntity, BrasilianWerewolfModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(Eclipse.MOD_ID, "textures/entity/brasilian_werewolf.png");

    public BrasilianWerewolfRenderer(EntityRendererManager manager) {
        super(manager, new BrasilianWerewolfModel(), 2.2F);
    }

    /** O modelo tem ~1.3 blocos; o boss e 2x o Mapinguari, entao escala 3x. */
    @Override
    protected void scale(BrasilianWerewolfEntity entity, MatrixStack matrixStack, float partialTickTime) {
        matrixStack.scale(BrasilianWerewolfEntity.MODEL_SCALE, BrasilianWerewolfEntity.MODEL_SCALE,
                BrasilianWerewolfEntity.MODEL_SCALE);
    }

    /** A queda da morte ja e feita pela animacao MORTE do modelo (a vanilla giraria 90 graus por cima). */
    @Override
    protected float getFlipDegrees(BrasilianWerewolfEntity entity) {
        return 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(BrasilianWerewolfEntity entity) {
        return TEXTURE;
    }
}
