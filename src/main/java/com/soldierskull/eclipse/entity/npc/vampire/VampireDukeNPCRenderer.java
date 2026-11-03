package com.soldierskull.eclipse.entity.npc.vampire;

import com.soldierskull.eclipse.Eclipse;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

/** Textura 64x64: textures/entity/vampire_duke_npc.png (inclui capa e gola). */
public class VampireDukeNPCRenderer extends MobRenderer<VampireDukeNPCEntity, VampireDukeNPCModel<VampireDukeNPCEntity>> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(Eclipse.MOD_ID, "textures/entity/vampire_duke_npc.png");

    public VampireDukeNPCRenderer(EntityRendererManager manager) {
        super(manager, new VampireDukeNPCModel<>(), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(VampireDukeNPCEntity entity) {
        return TEXTURE;
    }
}
