package com.soldierskull.eclipse.client.race;

import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

/**
 * Transformação base ("glabro") do Lobisomem, a que a noite impõe: o jogador mantém a pele e o corpo
 * e ganha só orelhas lupinas, um semi-focinho com nariz e presas, uma franja/crina de pelo escuro,
 * costeletas, um colar de pelo nos ombros e olhos âmbar brilhantes. Ficha de referência: "Glabro".
 *
 * Mapa da textura werewolf_glabro_player.png (64x64): pelo escuro em quase tudo; (0,40) focinho,
 * (0,48) nariz, (16,56) presas, (32,56) olhos âmbar, (40,40) orelha (rosa por dentro).
 */
public class GlabroOverlayModel extends RaceOverlayModel {

    private final ModelRenderer earR;
    private final ModelRenderer earL;

    public GlabroOverlayModel() {
        // crina: topo da cabeça, nuca e costeletas
        this.head.texOffs(0, 0).addBox(-4.5F, -8.7F, -4.5F, 9.0F, 3.0F, 9.0F);
        this.head.texOffs(0, 14).addBox(-4.5F, -8.4F, 3.6F, 9.0F, 6.0F, 1.0F);
        this.head.texOffs(22, 14).addBox(-5.0F, -8.0F, -1.0F, 1.0F, 4.0F, 5.0F);
        this.head.texOffs(22, 14).addBox(4.0F, -8.0F, -1.0F, 1.0F, 4.0F, 5.0F);
        // franja caindo sobre a testa
        this.head.texOffs(0, 24).addBox(-4.3F, -5.9F, -4.7F, 2.0F, 1.0F, 1.0F);
        this.head.texOffs(0, 24).addBox(-0.6F, -5.9F, -4.7F, 1.2F, 1.0F, 1.0F);
        this.head.texOffs(0, 24).addBox(2.3F, -5.9F, -4.7F, 2.0F, 1.0F, 1.0F);
        // tufos nas bochechas
        this.head.texOffs(36, 14).addBox(-5.2F, -3.0F, -2.0F, 1.0F, 3.0F, 3.0F);
        this.head.texOffs(36, 14).addBox(4.2F, -3.0F, -2.0F, 1.0F, 3.0F, 3.0F);

        // semi-focinho, nariz e presas
        this.head.texOffs(0, 40).addBox(-2.0F, -2.9F, -6.2F, 4.0F, 3.0F, 2.0F);
        this.head.texOffs(0, 48).addBox(-1.0F, -3.1F, -6.5F, 2.0F, 1.0F, 1.0F);
        this.head.texOffs(16, 56).addBox(-1.6F, -0.2F, -6.0F, 0.6F, 1.0F, 0.5F);
        this.head.texOffs(16, 56).addBox(1.0F, -0.2F, -6.0F, 0.6F, 1.0F, 0.5F);

        // orelhas lupinas
        this.earR = new ModelRenderer(this);
        this.earR.setPos(-3.0F, -8.4F, 0.5F);
        this.earR.zRot = -0.22F;
        this.earR.texOffs(40, 40).addBox(-1.5F, -4.0F, -0.5F, 3.0F, 4.0F, 1.0F);
        this.head.addChild(this.earR);
        this.earL = new ModelRenderer(this);
        this.earL.setPos(3.0F, -8.4F, 0.5F);
        this.earL.zRot = 0.22F;
        this.earL.texOffs(40, 40).addBox(-1.5F, -4.0F, -0.5F, 3.0F, 4.0F, 1.0F);
        this.head.addChild(this.earL);

        // olhos âmbar (passe emissivo), sobre os olhos da skin
        this.eyes.texOffs(32, 56).addBox(-3.0F, -4.3F, -4.15F, 2.0F, 1.0F, 0.1F);
        this.eyes.texOffs(32, 56).addBox(1.0F, -4.3F, -4.15F, 2.0F, 1.0F, 0.1F);

        // colar de pelo nos ombros
        this.body.texOffs(0, 26).addBox(-4.5F, -0.6F, -2.5F, 9.0F, 2.0F, 5.0F);
    }

    @Override
    protected void animate(AbstractClientPlayerEntity player, float limbSwing, float limbSwingAmount,
                           float ageInTicks, float partialTicks) {
        // orelhas tremem de leve e se abaixam um pouco ao correr
        float back = 0.08F * limbSwingAmount;
        this.earR.zRot = -0.22F + MathHelper.sin(ageInTicks * 0.19F) * 0.05F - back;
        this.earL.zRot = 0.22F + MathHelper.sin(ageInTicks * 0.15F + 1.0F) * 0.05F + back;
    }
}
