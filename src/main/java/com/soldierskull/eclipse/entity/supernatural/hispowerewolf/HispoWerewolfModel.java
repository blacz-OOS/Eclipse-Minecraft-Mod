package com.soldierskull.eclipse.entity.supernatural.hispowerewolf;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

/**
 * Modelo do Lobisomem Hispo (GERADO por gen_hispo.py a partir de uma única lista de caixas -
 * a textura hispo_werewolf.png é empacotada da mesma lista, então o UV sempre bate).
 *
 * Silhueta: quadrúpede de postura baixa, tronco alongado com peito e ombros largos e quadril mais
 * baixo; membros dianteiros compridos e musculosos com patas em forma de mão e garras; pernas
 * traseiras digitígradas (coxa, canela, metatarso e pé); crânio robusto, focinho largo, mandíbula
 * pesada articulada e presas; pelagem em volumes angulares na nuca, nos ombros, na coluna e nos flancos.
 *
 * Animações: andar e correr (marcha diagonal), rosnar/postura agressiva, ataque (garras + mordida),
 * investida (salto), recuperação (ofegante, vulnerável) e morte. A instância do modelo é compartilhada
 * por todos os Hispos, então a pose é restaurada por inteiro a cada quadro (resetPose).
 */
public class HispoWerewolfModel extends EntityModel<HispoWerewolfEntity> {

    private static final float DEG = 0.017453292F;

    private final ModelRenderer all;
    private final ModelRenderer chest;
    private final ModelRenderer abdomen;
    private final ModelRenderer hips;
    private final ModelRenderer ruff;
    private final ModelRenderer mane;
    private final ModelRenderer spikeA;
    private final ModelRenderer spikeB;
    private final ModelRenderer spikeC;
    private final ModelRenderer tuftR;
    private final ModelRenderer tuftL;
    private final ModelRenderer spineD;
    private final ModelRenderer spineE;
    private final ModelRenderer spineF;
    private final ModelRenderer flankR;
    private final ModelRenderer flankL;
    private final ModelRenderer neck;
    private final ModelRenderer head;
    private final ModelRenderer jaw;
    private final ModelRenderer earR;
    private final ModelRenderer earL;
    private final ModelRenderer cheekR;
    private final ModelRenderer cheekL;
    private final ModelRenderer armR;
    private final ModelRenderer foreR;
    private final ModelRenderer handR;
    private final ModelRenderer armL;
    private final ModelRenderer foreL;
    private final ModelRenderer handL;
    private final ModelRenderer thighR;
    private final ModelRenderer shinR;
    private final ModelRenderer metaR;
    private final ModelRenderer footR;
    private final ModelRenderer thighL;
    private final ModelRenderer shinL;
    private final ModelRenderer metaL;
    private final ModelRenderer footL;
    private final ModelRenderer tail;
    private final ModelRenderer tailTip;

    private final ModelRenderer[] poseParts;
    private final float[][] basePose;

    public HispoWerewolfModel() {
        texWidth = 128;
        texHeight = 128;

        all = new ModelRenderer(this);
        all.setPos(0.0F, 24.0F, 0.0F);

        chest = new ModelRenderer(this);
        chest.setPos(0.0F, -18.0F, -5.0F);
        all.addChild(chest);
        chest.texOffs(0, 0).addBox(-6.5F, -6.0F, -6.0F, 13.0F, 12.0F, 12.0F, 0.0F, false);

        abdomen = new ModelRenderer(this);
        abdomen.setPos(0.0F, -17.0F, 3.0F);
        all.addChild(abdomen);
        abdomen.texOffs(50, 0).addBox(-5.0F, -5.0F, -1.0F, 10.0F, 10.0F, 10.0F, 0.0F, false);

        hips = new ModelRenderer(this);
        hips.setPos(0.0F, -16.5F, 12.0F);
        all.addChild(hips);
        hips.texOffs(0, 24).addBox(-5.0F, -4.5F, -2.0F, 10.0F, 9.0F, 7.0F, 0.0F, false);

        ruff = new ModelRenderer(this);
        ruff.setPos(0.0F, 6.0F, -2.0F);
        chest.addChild(ruff);
        setRotationAngle(ruff, 0.2F, 0.0F, 0.0F);
        ruff.texOffs(32, 66).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 3.0F, 7.0F, 0.0F, false);

        mane = new ModelRenderer(this);
        mane.setPos(0.0F, -6.0F, -3.5F);
        chest.addChild(mane);
        setRotationAngle(mane, -0.22F, 0.0F, 0.0F);
        mane.texOffs(48, 40).addBox(-5.0F, -4.0F, -4.0F, 10.0F, 5.0F, 8.0F, 0.0F, false);

        spikeA = new ModelRenderer(this);
        spikeA.setPos(-2.5F, -6.0F, -5.0F);
        chest.addChild(spikeA);
        setRotationAngle(spikeA, 0.5F, 0.0F, -0.3F);
        spikeA.texOffs(74, 66).addBox(-1.5F, -6.0F, -1.5F, 3.0F, 6.0F, 3.0F, 0.0F, false);

        spikeB = new ModelRenderer(this);
        spikeB.setPos(2.5F, -6.0F, -5.0F);
        chest.addChild(spikeB);
        setRotationAngle(spikeB, 0.5F, 0.0F, 0.3F);
        spikeB.texOffs(86, 66).addBox(-1.5F, -6.0F, -1.5F, 3.0F, 6.0F, 3.0F, 0.0F, false);

        spikeC = new ModelRenderer(this);
        spikeC.setPos(0.0F, -6.5F, -1.5F);
        chest.addChild(spikeC);
        setRotationAngle(spikeC, 0.6F, 0.0F, 0.0F);
        spikeC.texOffs(62, 66).addBox(-1.5F, -7.0F, -1.5F, 3.0F, 7.0F, 3.0F, 0.0F, false);

        tuftR = new ModelRenderer(this);
        tuftR.setPos(-6.0F, -5.0F, -2.0F);
        chest.addChild(tuftR);
        setRotationAngle(tuftR, 0.0F, 0.0F, -0.6F);
        tuftR.texOffs(16, 54).addBox(-2.0F, -5.0F, -3.0F, 4.0F, 5.0F, 6.0F, 0.0F, false);

        tuftL = new ModelRenderer(this);
        tuftL.setPos(6.0F, -5.0F, -2.0F);
        chest.addChild(tuftL);
        setRotationAngle(tuftL, 0.0F, 0.0F, 0.6F);
        tuftL.texOffs(36, 54).addBox(-2.0F, -5.0F, -3.0F, 4.0F, 5.0F, 6.0F, 0.0F, false);

        spineD = new ModelRenderer(this);
        spineD.setPos(0.0F, -5.0F, 2.0F);
        abdomen.addChild(spineD);
        setRotationAngle(spineD, 0.7F, 0.0F, 0.0F);
        spineD.texOffs(44, 77).addBox(-1.0F, -5.0F, -1.5F, 2.0F, 5.0F, 3.0F, 0.0F, false);

        spineE = new ModelRenderer(this);
        spineE.setPos(0.0F, -5.0F, 7.0F);
        abdomen.addChild(spineE);
        setRotationAngle(spineE, 0.75F, 0.0F, 0.0F);
        spineE.texOffs(20, 86).addBox(-1.0F, -4.0F, -1.5F, 2.0F, 4.0F, 3.0F, 0.0F, false);

        spineF = new ModelRenderer(this);
        spineF.setPos(0.0F, -4.5F, 3.0F);
        hips.addChild(spineF);
        setRotationAngle(spineF, 0.85F, 0.0F, 0.0F);
        spineF.texOffs(30, 86).addBox(-1.0F, -4.0F, -1.5F, 2.0F, 4.0F, 3.0F, 0.0F, false);

        flankR = new ModelRenderer(this);
        flankR.setPos(-5.0F, -1.0F, 3.0F);
        abdomen.addChild(flankR);
        setRotationAngle(flankR, 0.0F, 0.0F, -0.35F);
        flankR.texOffs(56, 54).addBox(-1.0F, -3.0F, -3.0F, 2.0F, 5.0F, 6.0F, 0.0F, false);

        flankL = new ModelRenderer(this);
        flankL.setPos(5.0F, -1.0F, 3.0F);
        abdomen.addChild(flankL);
        setRotationAngle(flankL, 0.0F, 0.0F, 0.35F);
        flankL.texOffs(72, 54).addBox(-1.0F, -3.0F, -3.0F, 2.0F, 5.0F, 6.0F, 0.0F, false);

        neck = new ModelRenderer(this);
        neck.setPos(0.0F, -21.5F, -9.0F);
        all.addChild(neck);
        setRotationAngle(neck, 0.35F, 0.0F, 0.0F);
        neck.texOffs(90, 0).addBox(-4.0F, -4.0F, -8.0F, 8.0F, 8.0F, 9.0F, 0.0F, false);

        head = new ModelRenderer(this);
        head.setPos(0.0F, 0.0F, -8.0F);
        neck.addChild(head);
        setRotationAngle(head, -0.35F, 0.0F, 0.0F);
        head.texOffs(86, 24).addBox(-4.5F, -4.0F, -5.0F, 9.0F, 8.0F, 6.0F, 0.0F, false);
        head.texOffs(66, 86).addBox(-4.5F, -5.5F, -5.5F, 9.0F, 2.0F, 2.0F, 0.0F, false);
        head.texOffs(88, 54).addBox(-3.5F, -1.0F, -11.0F, 7.0F, 5.0F, 6.0F, 0.0F, false);
        head.texOffs(24, 94).addBox(-1.5F, -1.0F, -11.5F, 3.0F, 2.0F, 1.0F, 0.0F, false);
        head.texOffs(32, 94).addBox(-3.5F, 4.0F, -10.0F, 1.0F, 2.0F, 1.0F, 0.0F, false);
        head.texOffs(36, 94).addBox(2.5F, 4.0F, -10.0F, 1.0F, 2.0F, 1.0F, 0.0F, false);

        jaw = new ModelRenderer(this);
        jaw.setPos(0.0F, 4.0F, -4.0F);
        head.addChild(jaw);
        jaw.texOffs(98, 66).addBox(-3.0F, 0.0F, -7.0F, 6.0F, 2.0F, 7.0F, 0.0F, false);
        jaw.texOffs(64, 94).addBox(-2.5F, -1.0F, -6.9F, 1.0F, 1.0F, 1.0F, 0.0F, false);
        jaw.texOffs(68, 94).addBox(1.5F, -1.0F, -6.9F, 1.0F, 1.0F, 1.0F, 0.0F, false);
        jaw.texOffs(52, 86).addBox(-2.0F, 2.0F, -5.0F, 4.0F, 2.0F, 3.0F, 0.0F, false);

        earR = new ModelRenderer(this);
        earR.setPos(-3.0F, -4.0F, -1.5F);
        head.addChild(earR);
        setRotationAngle(earR, 0.0F, 0.0F, -0.25F);
        earR.texOffs(88, 86).addBox(-1.0F, -3.0F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);

        earL = new ModelRenderer(this);
        earL.setPos(3.0F, -4.0F, -1.5F);
        head.addChild(earL);
        setRotationAngle(earL, 0.0F, 0.0F, 0.25F);
        earL.texOffs(94, 86).addBox(-1.0F, -3.0F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);

        cheekR = new ModelRenderer(this);
        cheekR.setPos(-4.0F, 0.0F, -2.0F);
        head.addChild(cheekR);
        setRotationAngle(cheekR, 0.0F, -0.25F, 0.0F);
        cheekR.texOffs(54, 77).addBox(-2.0F, -1.0F, -1.5F, 2.0F, 4.0F, 4.0F, 0.0F, false);

        cheekL = new ModelRenderer(this);
        cheekL.setPos(4.0F, 0.0F, -2.0F);
        head.addChild(cheekL);
        setRotationAngle(cheekL, 0.0F, 0.25F, 0.0F);
        cheekL.texOffs(66, 77).addBox(0.0F, -1.0F, -1.5F, 2.0F, 4.0F, 4.0F, 0.0F, false);

        armR = new ModelRenderer(this);
        armR.setPos(-7.5F, -18.8203F, -6.0F);
        all.addChild(armR);
        setRotationAngle(armR, 0.15F, 0.0F, 0.0F);
        armR.texOffs(0, 40).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 8.0F, 6.0F, 0.0F, false);

        foreR = new ModelRenderer(this);
        foreR.setPos(0.0F, 8.0F, 0.0F);
        armR.addChild(foreR);
        setRotationAngle(foreR, -0.3F, 0.0F, 0.0F);
        foreR.texOffs(100, 40).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F, 0.0F, false);

        handR = new ModelRenderer(this);
        handR.setPos(0.0F, 8.0F, 0.0F);
        foreR.addChild(handR);
        setRotationAngle(handR, 0.15F, 0.0F, 0.0F);
        handR.texOffs(0, 77).addBox(-2.5F, 0.0F, -3.5F, 5.0F, 3.0F, 6.0F, 0.0F, false);
        handR.texOffs(100, 86).addBox(-2.0F, 1.5F, -6.5F, 1.0F, 1.0F, 3.0F, 0.0F, false);
        handR.texOffs(108, 86).addBox(-0.5F, 1.5F, -6.5F, 1.0F, 1.0F, 3.0F, 0.0F, false);
        handR.texOffs(116, 86).addBox(1.0F, 1.5F, -6.5F, 1.0F, 1.0F, 3.0F, 0.0F, false);

        armL = new ModelRenderer(this);
        armL.setPos(7.5F, -18.8203F, -6.0F);
        all.addChild(armL);
        setRotationAngle(armL, 0.15F, 0.0F, 0.0F);
        armL.texOffs(24, 40).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 8.0F, 6.0F, 0.0F, false);

        foreL = new ModelRenderer(this);
        foreL.setPos(0.0F, 8.0F, 0.0F);
        armL.addChild(foreL);
        setRotationAngle(foreL, -0.3F, 0.0F, 0.0F);
        foreL.texOffs(0, 54).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F, 0.0F, false);

        handL = new ModelRenderer(this);
        handL.setPos(0.0F, 8.0F, 0.0F);
        foreL.addChild(handL);
        setRotationAngle(handL, 0.15F, 0.0F, 0.0F);
        handL.texOffs(22, 77).addBox(-2.5F, 0.0F, -3.5F, 5.0F, 3.0F, 6.0F, 0.0F, false);
        handL.texOffs(0, 94).addBox(-2.0F, 1.5F, -6.5F, 1.0F, 1.0F, 3.0F, 0.0F, false);
        handL.texOffs(8, 94).addBox(-0.5F, 1.5F, -6.5F, 1.0F, 1.0F, 3.0F, 0.0F, false);
        handL.texOffs(16, 94).addBox(1.0F, 1.5F, -6.5F, 1.0F, 1.0F, 3.0F, 0.0F, false);

        thighR = new ModelRenderer(this);
        thighR.setPos(-5.5F, -17.8992F, 14.0F);
        all.addChild(thighR);
        setRotationAngle(thighR, -0.6F, 0.0F, 0.0F);
        thighR.texOffs(34, 24).addBox(-3.0F, -1.5F, -3.5F, 6.0F, 9.0F, 7.0F, 0.0F, false);

        shinR = new ModelRenderer(this);
        shinR.setPos(0.0F, 7.0F, 0.0F);
        thighR.addChild(shinR);
        setRotationAngle(shinR, 1.35F, 0.0F, 0.0F);
        shinR.texOffs(0, 66).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F, 0.0F, false);

        metaR = new ModelRenderer(this);
        metaR.setPos(0.0F, 7.0F, 0.0F);
        shinR.addChild(metaR);
        setRotationAngle(metaR, -0.75F, 0.0F, 0.0F);
        metaR.texOffs(78, 77).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F, 0.0F, false);

        footR = new ModelRenderer(this);
        footR.setPos(0.0F, 5.0F, 0.0F);
        metaR.addChild(footR);
        footR.texOffs(90, 77).addBox(-2.0F, 0.0F, -4.0F, 4.0F, 2.0F, 6.0F, 0.0F, false);
        footR.texOffs(40, 94).addBox(-1.5F, 0.5F, -6.0F, 1.0F, 1.0F, 2.0F, 0.0F, false);
        footR.texOffs(46, 94).addBox(0.5F, 0.5F, -6.0F, 1.0F, 1.0F, 2.0F, 0.0F, false);

        thighL = new ModelRenderer(this);
        thighL.setPos(5.5F, -17.8992F, 14.0F);
        all.addChild(thighL);
        setRotationAngle(thighL, -0.6F, 0.0F, 0.0F);
        thighL.texOffs(60, 24).addBox(-3.0F, -1.5F, -3.5F, 6.0F, 9.0F, 7.0F, 0.0F, false);

        shinL = new ModelRenderer(this);
        shinL.setPos(0.0F, 7.0F, 0.0F);
        thighL.addChild(shinL);
        setRotationAngle(shinL, 1.35F, 0.0F, 0.0F);
        shinL.texOffs(16, 66).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F, 0.0F, false);

        metaL = new ModelRenderer(this);
        metaL.setPos(0.0F, 7.0F, 0.0F);
        shinL.addChild(metaL);
        setRotationAngle(metaL, -0.75F, 0.0F, 0.0F);
        metaL.texOffs(110, 77).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F, 0.0F, false);

        footL = new ModelRenderer(this);
        footL.setPos(0.0F, 5.0F, 0.0F);
        metaL.addChild(footL);
        footL.texOffs(0, 86).addBox(-2.0F, 0.0F, -4.0F, 4.0F, 2.0F, 6.0F, 0.0F, false);
        footL.texOffs(52, 94).addBox(-1.5F, 0.5F, -6.0F, 1.0F, 1.0F, 2.0F, 0.0F, false);
        footL.texOffs(58, 94).addBox(0.5F, 0.5F, -6.0F, 1.0F, 1.0F, 2.0F, 0.0F, false);

        tail = new ModelRenderer(this);
        tail.setPos(0.0F, -2.0F, 6.0F);
        hips.addChild(tail);
        setRotationAngle(tail, 0.7F, 0.0F, 0.0F);
        tail.texOffs(84, 40).addBox(-2.0F, -1.0F, -1.5F, 4.0F, 9.0F, 4.0F, 0.0F, false);

        tailTip = new ModelRenderer(this);
        tailTip.setPos(0.0F, 8.0F, 0.0F);
        tail.addChild(tailTip);
        setRotationAngle(tailTip, 0.25F, 0.0F, 0.0F);
        tailTip.texOffs(40, 86).addBox(-1.5F, 0.0F, -1.0F, 3.0F, 4.0F, 3.0F, 0.0F, false);

        this.poseParts = new ModelRenderer[] { all, chest, abdomen, hips, ruff, mane, spikeA, spikeB, spikeC, tuftR, tuftL, spineD, spineE, spineF, flankR, flankL, neck, head, jaw, earR, earL, cheekR, cheekL, armR, foreR, handR, armL, foreL, handL, thighR, shinR, metaR, footR, thighL, shinL, metaL, footL, tail, tailTip };
        this.basePose = new float[this.poseParts.length][6];
        for (int i = 0; i < this.poseParts.length; i++) {
            ModelRenderer p = this.poseParts[i];
            this.basePose[i][0] = p.x;
            this.basePose[i][1] = p.y;
            this.basePose[i][2] = p.z;
            this.basePose[i][3] = p.xRot;
            this.basePose[i][4] = p.yRot;
            this.basePose[i][5] = p.zRot;
        }
    }

    private void resetPose() {
        for (int i = 0; i < this.poseParts.length; i++) {
            ModelRenderer p = this.poseParts[i];
            p.x = this.basePose[i][0];
            p.y = this.basePose[i][1];
            p.z = this.basePose[i][2];
            p.xRot = this.basePose[i][3];
            p.yRot = this.basePose[i][4];
            p.zRot = this.basePose[i][5];
        }
    }

    @Override
    public void setupAnim(HispoWerewolfEntity e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        resetPose();

        int death = e.getDeathTime();
        if (death > 0) {
            animateDeath(death);
            return;
        }

        int state = e.getHispoState();
        boolean aggro = e.isAggressive();
        float aggroF = aggro ? 1.0F : 0.0F;
        float speed = MathHelper.clamp(limbSwingAmount, 0.0F, 1.0F);
        float t = ageInTicks;
        float breath = MathHelper.sin(t * 0.09F);

        // a cabeça acompanha o alvo: pescoço 30%, crânio 70%
        float yaw = MathHelper.clamp(netHeadYaw, -50.0F, 50.0F) * DEG;
        float pitch = MathHelper.clamp(headPitch, -40.0F, 40.0F) * DEG;
        neck.yRot += yaw * 0.3F;
        head.yRot += yaw * 0.7F;
        head.xRot += pitch;

        // respiração e pelagem viva (sempre)
        chest.y += breath * 0.25F;
        mane.y += breath * 0.3F;
        jaw.xRot += 0.05F + 0.03F * (breath + 1.0F) * 0.5F;

        float ph = limbSwing * 0.6662F * (aggro ? 1.25F : 1.0F);
        swayFur(t, speed, ph);

        if (state == HispoWerewolfEntity.STATE_LEAPING) {
            animateLeap(t);
        } else if (state == HispoWerewolfEntity.STATE_RECOVERING) {
            animateRecover(t);
        } else {
            animateLocomotion(ph, speed, aggroF, t);
            if (aggro) {
                // postura de caça: cabeça baixa, rosnado trêmulo, pelos eriçados
                neck.xRot += 0.18F;
                head.xRot -= 0.12F;
                jaw.xRot += 0.16F + 0.04F * MathHelper.sin(t * 0.9F);
                mane.xRot -= 0.12F;
                spikeA.xRot -= 0.2F;
                spikeB.xRot -= 0.2F;
                spikeC.xRot -= 0.25F;
            } else if (speed < 0.02F) {
                // parado: cabeça balança, orelhas e cauda se mexem
                head.yRot += MathHelper.sin(t * 0.035F) * 0.08F;
                earR.zRot += MathHelper.sin(t * 0.21F) * 0.06F;
                earL.zRot += MathHelper.sin(t * 0.17F + 1.0F) * 0.06F;
                tail.yRot += MathHelper.sin(t * 0.05F) * 0.15F;
            }
        }

        // ataque: garras (direita e depois esquerda) + mordida
        float a = e.getAttackAnim(1.0F);
        if (a > 0.0F) {
            float swing = MathHelper.sin(a * (float) Math.PI);
            float swingR = MathHelper.sin(MathHelper.sqrt(a) * (float) Math.PI);
            float swingL = MathHelper.sin(MathHelper.clamp((a - 0.3F) / 0.7F, 0.0F, 1.0F) * (float) Math.PI);
            armR.xRot += -1.9F * swingR;
            armR.zRot += 0.3F * swingR;
            armL.xRot += -1.7F * swingL;
            armL.zRot -= 0.3F * swingL;
            foreR.xRot += 0.5F * swingR;
            foreL.xRot += 0.5F * swingL;
            jaw.xRot += 0.9F * swing;
            neck.xRot -= 0.25F * swing;
            head.xRot -= 0.2F * swing;
            chest.xRot += 0.12F * swing;
        }
    }

    /** Andar/correr com marcha diagonal de quadrúpede (dianteira direita + traseira esquerda). */
    private void animateLocomotion(float ph, float speed, float aggroF, float t) {
        float amp = (0.9F + 0.6F * aggroF) * speed;
        float c = MathHelper.cos(ph);
        float s = MathHelper.sin(ph);

        armR.xRot += c * amp;
        armL.xRot += -c * amp;
        thighL.xRot += c * amp * 0.9F;
        thighR.xRot += -c * amp * 0.9F;

        // flexão dos membros na fase de recuperação (balanço para a frente)
        float flexArmR = Math.max(0.0F, s) * 0.9F * speed;
        float flexArmL = Math.max(0.0F, -s) * 0.9F * speed;
        float flexLegL = Math.max(0.0F, s) * 0.9F * speed;
        float flexLegR = Math.max(0.0F, -s) * 0.9F * speed;
        foreR.xRot += flexArmR;
        foreL.xRot += flexArmL;
        handR.xRot -= flexArmR * 0.4F;
        handL.xRot -= flexArmL * 0.4F;
        shinL.xRot += flexLegL;
        shinR.xRot += flexLegR;
        metaL.xRot -= flexLegL * 0.6F;
        metaR.xRot -= flexLegR * 0.6F;
        // os pés se mantêm paralelos ao chão
        footL.xRot -= (c * amp * 0.9F) + flexLegL - flexLegL * 0.6F;
        footR.xRot -= (-c * amp * 0.9F) + flexLegR - flexLegR * 0.6F;

        // corpo sobe e desce no trote; no galope o peito inclina para a frente
        all.y -= Math.abs(c) * 0.7F * speed;
        chest.xRot -= 0.1F * aggroF * speed;
        hips.xRot += MathHelper.cos(ph * 2.0F) * 0.03F * speed;

        // cauda estica para trás ao correr
        tail.xRot -= speed * (0.3F + 0.5F * aggroF);
        tail.yRot += s * 0.15F * speed;
        tailTip.xRot += MathHelper.sin(ph * 2.0F + 1.0F) * 0.1F * speed;
    }

    /** Investida: salta de patas estendidas e mandíbula escancarada. */
    private void animateLeap(float t) {
        armR.xRot += -2.3F;
        armL.xRot += -2.3F;
        foreR.xRot += -0.35F;
        foreL.xRot += -0.35F;
        handR.xRot += -0.3F;
        handL.xRot += -0.3F;
        thighR.xRot += 0.95F;
        thighL.xRot += 0.95F;
        shinR.xRot -= 0.55F;
        shinL.xRot -= 0.55F;
        footR.xRot -= 0.4F;
        footL.xRot -= 0.4F;
        chest.xRot -= 0.12F;
        neck.xRot -= 0.35F;
        head.xRot -= 0.1F;
        jaw.xRot += 0.75F;
        tail.xRot -= 0.5F;
        mane.xRot += 0.2F;
        spikeA.xRot += 0.2F;
        spikeB.xRot += 0.2F;
        spikeC.xRot += 0.3F;
    }

    /** Depois do salto: ofegante, cabeça baixa, garras caídas - janela para contra-ataque. */
    private void animateRecover(float t) {
        neck.xRot += 0.4F;
        head.xRot += 0.1F;
        jaw.xRot += 0.22F + 0.1F * MathHelper.sin(t * 0.5F);
        armR.xRot += 0.35F;
        armL.xRot += 0.35F;
        chest.y += MathHelper.sin(t * 0.5F) * 0.5F;
        tail.xRot += 0.3F;
        earR.zRot -= 0.25F;
        earL.zRot += 0.25F;
    }

    private void swayFur(float t, float speed, float ph) {
        spikeA.xRot += MathHelper.sin(t * 0.08F) * 0.03F + speed * 0.05F * MathHelper.sin(ph * 2.0F);
        spikeB.xRot += MathHelper.sin(t * 0.08F + 1.0F) * 0.03F + speed * 0.05F * MathHelper.sin(ph * 2.0F + 0.8F);
        spikeC.xRot += MathHelper.sin(t * 0.08F + 2.0F) * 0.03F + speed * 0.06F * MathHelper.sin(ph * 2.0F + 1.6F);
        spineD.xRot += MathHelper.sin(t * 0.07F + 0.5F) * 0.03F + speed * 0.05F * MathHelper.sin(ph * 2.0F + 2.4F);
        spineE.xRot += MathHelper.sin(t * 0.07F + 1.5F) * 0.03F + speed * 0.05F * MathHelper.sin(ph * 2.0F + 3.2F);
        spineF.xRot += MathHelper.sin(t * 0.07F + 2.5F) * 0.03F + speed * 0.05F * MathHelper.sin(ph * 2.0F + 4.0F);
        tuftR.zRot += MathHelper.sin(t * 0.06F) * 0.025F;
        tuftL.zRot -= MathHelper.sin(t * 0.06F) * 0.025F;
    }

    private void animateDeath(int deathTime) {
        float p = MathHelper.clamp(deathTime / 12.0F, 0.0F, 1.0F);
        armR.xRot += 0.5F * p;
        armL.xRot += 0.9F * p;
        thighR.xRot += 0.4F * p;
        thighL.xRot -= 0.3F * p;
        head.xRot += 0.5F * p;
        jaw.xRot += 0.5F * p;
        tail.xRot += 0.6F * p;
        earR.zRot -= 0.4F * p;
        earL.zRot += 0.4F * p;
        mane.xRot += 0.3F * p;
        spikeA.xRot += 0.4F * p;
        spikeB.xRot += 0.4F * p;
        spikeC.xRot += 0.4F * p;
    }

    @Override
    public void renderToBuffer(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        all.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
        modelRenderer.xRot = x;
        modelRenderer.yRot = y;
        modelRenderer.zRot = z;
    }
}
