package com.soldierskull.eclipse.entity.npc.werewolf;

import com.soldierskull.eclipse.Eclipse;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

/** Textura 64x64: textures/entity/werewolf_npc.png (inclui focinho, orelhas e cauda). */
public class WerewolfNPCRenderer extends MobRenderer<WerewolfNPCEntity, WerewolfNPCModel<WerewolfNPCEntity>> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(Eclipse.MOD_ID, "textures/entity/werewolf_npc.png");

    public WerewolfNPCRenderer(EntityRendererManager manager) {
        super(manager, new WerewolfNPCModel<>(), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(WerewolfNPCEntity entity) {
        return TEXTURE;
    }
}
