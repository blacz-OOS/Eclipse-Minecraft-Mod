package com.soldierskull.eclipse.entity.supernatural.hispowerewolf;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.IEntityRenderer;
import net.minecraft.client.renderer.entity.layers.AbstractEyesLayer;
import net.minecraft.util.ResourceLocation;

/** Olhos brancos do Hispo, brilhando no escuro (textura hispo_werewolf_eyes.png). */
public class HispoEyesLayer extends AbstractEyesLayer<HispoWerewolfEntity, HispoWerewolfModel> {
    private static final RenderType RENDER_TYPE = RenderType.eyes(new ResourceLocation("eclipse", "textures/entity/hispo_werewolf_eyes.png"));

    public HispoEyesLayer(IEntityRenderer<HispoWerewolfEntity, HispoWerewolfModel> renderer) {
        super(renderer);
    }

    @Override
    public RenderType renderType() {
        return RENDER_TYPE;
    }
}
