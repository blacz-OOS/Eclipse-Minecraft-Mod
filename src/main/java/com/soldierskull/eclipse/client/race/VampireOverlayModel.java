package com.soldierskull.eclipse.client.race;

import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

/**
 * Aparência do jogador Vampiro: mantém a pele do jogador e acrescenta orelhas longas e pontudas,
 * presas visíveis, olhos vermelhos brilhantes e uma gola alta rubro-negra nas costas e laterais do
 * pescoço. Armaduras continuam por cima.
 *
 * Mapa da textura vampire_player.png (64x64): pele pálida na maior parte; região (0,40) tecido da
 * gola, (16,56) presas, (32,56) olhos vermelhos.
 */
public class VampireOverlayModel extends RaceOverlayModel {

    private final ModelRenderer earR;
    private final ModelRenderer earL;
    private final ModelRenderer collarBack;
    private final ModelRenderer collarR;
    private final ModelRenderer collarL;

    public VampireOverlayModel() {
        // orelhas élficas apontando para cima e para fora
        this.earR = new ModelRenderer(this);
        this.earR.setPos(-4.0F, -4.4F, 0.0F);
        this.earR.zRot = 0.5F;
        this.earR.texOffs(0, 0).addBox(-3.4F, -0.6F, -0.5F, 3.4F, 1.2F, 1.0F);
        this.earR.texOffs(0, 4).addBox(-4.6F, -0.4F, -0.4F, 1.4F, 0.8F, 0.8F);
        this.head.addChild(this.earR);
        this.earL = new ModelRenderer(this);
        this.earL.setPos(4.0F, -4.4F, 0.0F);
        this.earL.zRot = -0.5F;
        this.earL.texOffs(0, 0).addBox(0.0F, -0.6F, -0.5F, 3.4F, 1.2F, 1.0F);
        this.earL.texOffs(0, 4).addBox(3.2F, -0.4F, -0.4F, 1.4F, 0.8F, 0.8F);
        this.head.addChild(this.earL);

        // presas
        this.head.texOffs(16, 56).addBox(-1.6F, -1.9F, -4.15F, 0.7F, 1.4F, 0.3F);
        this.head.texOffs(16, 56).addBox(0.9F, -1.9F, -4.15F, 0.7F, 1.4F, 0.3F);

        // olhos vermelhos (passe emissivo), sobre os olhos da skin
        this.eyes.texOffs(32, 56).addBox(-3.0F, -4.0F, -4.1F, 2.0F, 1.0F, 0.1F);
        this.eyes.texOffs(32, 56).addBox(1.0F, -4.0F, -4.1F, 2.0F, 1.0F, 0.1F);

        // gola alta: placa nas costas e duas laterais inclinadas para fora
        this.collarBack = new ModelRenderer(this);
        this.collarBack.setPos(0.0F, 0.2F, 2.1F);
        this.collarBack.xRot = -0.3F;
        this.collarBack.texOffs(0, 40).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 5.0F, 0.8F);
        this.body.addChild(this.collarBack);
        this.collarR = new ModelRenderer(this);
        this.collarR.setPos(-4.4F, 0.2F, 0.0F);
        this.collarR.zRot = -0.3F;
        this.collarR.texOffs(0, 46).addBox(-0.8F, -4.2F, -2.0F, 0.8F, 4.2F, 4.2F);
        this.body.addChild(this.collarR);
        this.collarL = new ModelRenderer(this);
        this.collarL.setPos(4.4F, 0.2F, 0.0F);
        this.collarL.zRot = 0.3F;
        this.collarL.texOffs(0, 46).addBox(0.0F, -4.2F, -2.0F, 0.8F, 4.2F, 4.2F);
        this.body.addChild(this.collarL);
    }

    @Override
    protected void animate(AbstractClientPlayerEntity player, float limbSwing, float limbSwingAmount,
                           float ageInTicks, float partialTicks) {
        // a gola balança com o movimento
        float flare = 0.04F * MathHelper.sin(ageInTicks * 0.1F) + 0.12F * limbSwingAmount;
        this.collarBack.xRot = -0.3F - flare;
        this.collarR.zRot = -0.3F - flare;
        this.collarL.zRot = 0.3F + flare;
    }
}
