package com.soldierskull.eclipse.client.race;

import com.soldierskull.eclipse.item.ModItems;

import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.client.renderer.entity.IEntityRenderer;
import net.minecraft.client.renderer.entity.layers.ElytraLayer;
import net.minecraft.client.renderer.entity.model.PlayerModel;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/** Desenha a Capa de Vampiro com o modelo de asas da Elytra e uma textura própria (asas de morcego). */
public class VampireCapeLayer extends ElytraLayer<AbstractClientPlayerEntity, PlayerModel<AbstractClientPlayerEntity>> {

    private static final ResourceLocation TEXTURE = new ResourceLocation("eclipse", "textures/entity/vampire_cape.png");

    public VampireCapeLayer(IEntityRenderer<AbstractClientPlayerEntity, PlayerModel<AbstractClientPlayerEntity>> renderer) {
        super(renderer);
    }

    @Override
    public boolean shouldRender(ItemStack stack, AbstractClientPlayerEntity entity) {
        return stack.getItem() == ModItems.VAMPIRE_CAPE.get();
    }

    @Override
    public ResourceLocation getElytraTexture(ItemStack stack, AbstractClientPlayerEntity entity) {
        return TEXTURE;
    }
}
