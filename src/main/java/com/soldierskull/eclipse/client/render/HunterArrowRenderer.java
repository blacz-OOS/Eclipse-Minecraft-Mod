package com.soldierskull.eclipse.client.render;

import com.soldierskull.eclipse.entity.projectile.HunterArrowEntity;

import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

/** Desenha a Flecha Especial e a Flecha de Chifre com texturas próprias. */
public class HunterArrowRenderer extends ArrowRenderer<HunterArrowEntity> {

    private static final ResourceLocation SPECIAL = new ResourceLocation("eclipse", "textures/entity/projectiles/hunter_special_arrow.png");
    private static final ResourceLocation HORN = new ResourceLocation("eclipse", "textures/entity/projectiles/hunter_horn_arrow.png");

    public HunterArrowRenderer(EntityRendererManager manager) {
        super(manager);
    }

    @Override
    public ResourceLocation getTextureLocation(HunterArrowEntity arrow) {
        return arrow.isSuperior() ? HORN : SPECIAL;
    }
}
