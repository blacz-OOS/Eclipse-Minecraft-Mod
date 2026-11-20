package com.soldierskull.eclipse.entity.supernatural.vampire;

import com.soldierskull.eclipse.Eclipse;
import com.soldierskull.eclipse.entity.npc.render.HumanoidNPCModel;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

/** Textura 64x64 no layout padrao de skin: textures/entity/vampire.png. */
public class VampireRenderer extends MobRenderer<VampireEntity, HumanoidNPCModel<VampireEntity>> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(Eclipse.MOD_ID, "textures/entity/vampire.png");

    public VampireRenderer(EntityRendererManager manager) {
        super(manager, new HumanoidNPCModel<>(), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(VampireEntity entity) {
        return TEXTURE;
    }
}
