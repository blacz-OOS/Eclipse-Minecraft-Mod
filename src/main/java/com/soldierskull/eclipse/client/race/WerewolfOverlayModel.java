package com.soldierskull.eclipse.client.race;

import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

/**
 * Aparência do jogador Lobisomem: pelagem cinza-carvão e marrom cobrindo cabeça, tronco, braços e
 * pernas, focinho largo com mandíbula pesada e presas, orelhas pontudas, juba angular nos ombros,
 * espinhos de pelo ao longo da coluna, cauda de duas peças, garras nas mãos e nos pés, e olhos
 * vermelhos brilhantes. A pelagem fica um pouco maior que o corpo (0,3), então armaduras (0,5 e 1,0)
 * continuam visíveis por cima.
 *
 * Mapa da textura werewolf_player.png (64x64): pelo em quase tudo; região (0,56) osso das garras,
 * (16,56) presas, (32,56) olhos vermelhos, (0,48) focinho preto do nariz.
 */
public class WerewolfOverlayModel extends RaceOverlayModel {

    private static final float FUR = 0.3F;

    private final ModelRenderer jaw;
    private final ModelRenderer earR;
    private final ModelRenderer earL;
    private final ModelRenderer tail;
    private final ModelRenderer tailTip;
    private final ModelRenderer spikeA;
    private final ModelRenderer spikeB;
    private final ModelRenderer spikeC;

    public WerewolfOverlayModel() {
        // ---- cabeça ----
        this.head.texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, FUR);
        // crânio: sobrancelha pesada e costeletas
        this.head.texOffs(0, 16).addBox(-4.3F, -6.5F, -4.6F, 8.6F, 1.1F, 0.9F);
        this.head.texOffs(0, 18).addBox(-5.1F, -3.6F, -2.2F, 1.1F, 3.2F, 3.4F);
        this.head.texOffs(0, 18).addBox(4.0F, -3.6F, -2.2F, 1.1F, 3.2F, 3.4F);
        // focinho largo
        this.head.texOffs(0, 24).addBox(-2.6F, -4.1F, -8.2F, 5.2F, 3.1F, 4.2F);
        this.head.texOffs(0, 48).addBox(-1.6F, -4.5F, -8.6F, 3.2F, 1.5F, 0.8F);
        // presas superiores
        this.head.texOffs(16, 56).addBox(-2.0F, -1.0F, -7.7F, 0.8F, 1.5F, 0.8F);
        this.head.texOffs(16, 56).addBox(1.2F, -1.0F, -7.7F, 0.8F, 1.5F, 0.8F);

        // mandíbula pesada (articulada: abre ao atacar)
        this.jaw = new ModelRenderer(this);
        this.jaw.setPos(0.0F, -1.0F, -4.0F);
        this.jaw.texOffs(0, 32).addBox(-2.2F, 0.0F, -3.4F, 4.4F, 1.5F, 3.6F);
        this.jaw.texOffs(16, 56).addBox(-1.7F, -0.8F, -3.2F, 0.7F, 0.9F, 0.7F);
        this.jaw.texOffs(16, 56).addBox(1.0F, -0.8F, -3.2F, 0.7F, 0.9F, 0.7F);
        this.head.addChild(this.jaw);

        // orelhas pontudas
        this.earR = new ModelRenderer(this);
        this.earR.setPos(-2.8F, -8.0F, 0.0F);
        this.earR.zRot = -0.25F;
        this.earR.texOffs(0, 40).addBox(-1.6F, -3.8F, -0.8F, 3.2F, 4.0F, 1.6F);
        this.earR.texOffs(0, 40).addBox(-0.9F, -5.0F, -0.5F, 1.8F, 1.4F, 1.0F);
        this.head.addChild(this.earR);
        this.earL = new ModelRenderer(this);
        this.earL.setPos(2.8F, -8.0F, 0.0F);
        this.earL.zRot = 0.25F;
        this.earL.texOffs(0, 40).addBox(-1.6F, -3.8F, -0.8F, 3.2F, 4.0F, 1.6F);
        this.earL.texOffs(0, 40).addBox(-0.9F, -5.0F, -0.5F, 1.8F, 1.4F, 1.0F);
        this.head.addChild(this.earL);

        // olhos vermelhos (passe emissivo)
        this.eyes.texOffs(32, 56).addBox(-3.0F, -5.5F, -4.5F, 2.2F, 0.9F, 0.2F);
        this.eyes.texOffs(32, 56).addBox(0.8F, -5.5F, -4.5F, 2.2F, 0.9F, 0.2F);

        // ---- tronco ----
        this.body.texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, FUR);
        // juba: ombros largos e nuca
        this.body.texOffs(16, 24).addBox(-5.4F, -1.2F, -3.3F, 10.8F, 3.6F, 6.6F);
        // espinhos de pelo angulares ao longo da coluna
        this.spikeA = new ModelRenderer(this);
        this.spikeA.setPos(0.0F, 0.5F, 2.4F);
        this.spikeA.xRot = -0.65F;
        this.spikeA.texOffs(40, 24).addBox(-1.3F, -3.4F, 0.0F, 2.6F, 3.4F, 1.4F);
        this.body.addChild(this.spikeA);
        this.spikeB = new ModelRenderer(this);
        this.spikeB.setPos(0.0F, 4.0F, 2.4F);
        this.spikeB.xRot = -0.5F;
        this.spikeB.texOffs(40, 24).addBox(-1.0F, -3.0F, 0.0F, 2.0F, 3.0F, 1.2F);
        this.body.addChild(this.spikeB);
        this.spikeC = new ModelRenderer(this);
        this.spikeC.setPos(0.0F, 7.5F, 2.4F);
        this.spikeC.xRot = -0.4F;
        this.spikeC.texOffs(40, 24).addBox(-0.8F, -2.6F, 0.0F, 1.6F, 2.6F, 1.0F);
        this.body.addChild(this.spikeC);

        // cauda
        this.tail = new ModelRenderer(this);
        this.tail.setPos(0.0F, 10.0F, 2.0F);
        this.tail.xRot = 0.95F;
        this.tail.texOffs(32, 0).addBox(-1.6F, 0.0F, -1.6F, 3.2F, 7.0F, 3.2F);
        this.body.addChild(this.tail);
        this.tailTip = new ModelRenderer(this);
        this.tailTip.setPos(0.0F, 7.0F, 0.0F);
        this.tailTip.xRot = 0.35F;
        this.tailTip.texOffs(32, 12).addBox(-1.3F, 0.0F, -1.3F, 2.6F, 5.0F, 2.6F);
        this.tail.addChild(this.tailTip);

        // ---- braços: pelo comprido + garras ----
        this.rightArm.texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, FUR);
        this.leftArm.texOffs(40, 16).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, FUR);
        for (int i = 0; i < 3; i++) {
            this.rightArm.texOffs(0, 56).addBox(-2.7F + i * 1.2F, 10.0F, -1.9F, 0.7F, 2.6F, 0.7F);
            this.leftArm.texOffs(0, 56).addBox(-0.7F + i * 1.2F, 10.0F, -1.9F, 0.7F, 2.6F, 0.7F);
        }

        // ---- pernas: pelo + garras nos pés ----
        this.rightLeg.texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, FUR);
        this.leftLeg.texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, FUR);
        for (int i = 0; i < 3; i++) {
            this.rightLeg.texOffs(0, 56).addBox(-1.9F + i * 1.3F, 11.4F, -3.1F, 0.7F, 0.8F, 1.3F);
            this.leftLeg.texOffs(0, 56).addBox(-1.9F + i * 1.3F, 11.4F, -3.1F, 0.7F, 0.8F, 1.3F);
        }
    }

    @Override
    protected void animate(AbstractClientPlayerEntity player, float limbSwing, float limbSwingAmount,
                           float ageInTicks, float partialTicks) {
        // cauda: balanço lento parado, mais amplo e rápido ao correr; levanta em pé de caça
        float sway = MathHelper.sin(ageInTicks * 0.08F) * 0.12F
                + MathHelper.sin(limbSwing * 0.6662F) * 0.28F * limbSwingAmount;
        this.tail.yRot = sway;
        this.tail.xRot = 0.95F - 0.35F * limbSwingAmount;
        this.tailTip.yRot = sway * 0.8F;

        // orelhas tremem de leve
        this.earR.zRot = -0.25F + MathHelper.sin(ageInTicks * 0.21F) * 0.06F;
        this.earL.zRot = 0.25F + MathHelper.sin(ageInTicks * 0.17F + 1.0F) * 0.06F;

        // pelos eriçam ao correr
        float bristle = 0.12F * limbSwingAmount;
        this.spikeA.xRot = -0.65F - bristle;
        this.spikeB.xRot = -0.5F - bristle;
        this.spikeC.xRot = -0.4F - bristle;

        // mandíbula: ofegante parado, abre ao atacar (mordida junto do golpe)
        float attack = player.getAttackAnim(partialTicks);
        float open = 0.08F + 0.03F * (MathHelper.sin(ageInTicks * 0.09F) + 1.0F);
        if (attack > 0.0F) {
            open += 0.55F * MathHelper.sin(attack * (float) Math.PI);
        }
        this.jaw.xRot = open;
    }
}
