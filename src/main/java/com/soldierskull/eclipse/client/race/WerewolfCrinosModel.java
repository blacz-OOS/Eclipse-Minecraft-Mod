package com.soldierskull.eclipse.client.race;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.Hand;
import net.minecraft.util.HandSide;
import net.minecraft.util.math.MathHelper;

/**
 * Modelo da Forma Alfa do Lobisomem (Crinos, ~2,6 blocos). Gerado no Blockbench
 * (werewolf_crinos_player.bbmodel); os ossos não têm rotação própria (a pose curvada está nos
 * cubos "_r1"), então setupAnim só soma as rotações de cada animação. Textura 128x128:
 * textures/entity/race/werewolf_alpha_player.png.
 */
public class WerewolfCrinosModel extends EntityModel<AbstractClientPlayerEntity> {
	private final ModelRenderer root;
	private final ModelRenderer body;
	private final ModelRenderer pelvis_r1;
	private final ModelRenderer abdomen;
	private final ModelRenderer abdomen_ridge_r1;
	private final ModelRenderer chest;
	private final ModelRenderer mane_chest_ruff_r1;
	private final ModelRenderer neck;
	private final ModelRenderer neck_mane_r1;
	private final ModelRenderer head;
	private final ModelRenderer head_mane_r1;
	private final ModelRenderer cheek_fur_right_r1;
	private final ModelRenderer cheek_fur_left_r1;
	private final ModelRenderer jaw;
	private final ModelRenderer right_ear;
	private final ModelRenderer right_ear_base_r1;
	private final ModelRenderer right_ear_tip;
	private final ModelRenderer right_ear_tip_cube_r1;
	private final ModelRenderer left_ear;
	private final ModelRenderer left_ear_base_r1;
	private final ModelRenderer left_ear_tip;
	private final ModelRenderer left_ear_tip_cube_r1;
	private final ModelRenderer right_arm;
	private final ModelRenderer right_upper_arm_r1;
	private final ModelRenderer right_shoulder_fur_r1;
	private final ModelRenderer right_forearm;
	private final ModelRenderer right_forearm_fur_r1;
	private final ModelRenderer right_hand;
	private final ModelRenderer right_thumb_claw_r1;
	private final ModelRenderer right_thumb_r1;
	private final ModelRenderer right_claw_3_r1;
	private final ModelRenderer right_finger_3_r1;
	private final ModelRenderer right_claw_2_r1;
	private final ModelRenderer right_finger_2_r1;
	private final ModelRenderer right_claw_1_r1;
	private final ModelRenderer right_finger_1_r1;
	private final ModelRenderer right_palm_r1;
	private final ModelRenderer left_arm;
	private final ModelRenderer left_upper_arm_r1;
	private final ModelRenderer left_shoulder_fur_r1;
	private final ModelRenderer left_forearm;
	private final ModelRenderer left_forearm_fur_r1;
	private final ModelRenderer left_hand;
	private final ModelRenderer left_thumb_claw_r1;
	private final ModelRenderer left_thumb_r1;
	private final ModelRenderer left_claw_3_r1;
	private final ModelRenderer left_finger_3_r1;
	private final ModelRenderer left_claw_2_r1;
	private final ModelRenderer left_finger_2_r1;
	private final ModelRenderer left_claw_1_r1;
	private final ModelRenderer left_finger_1_r1;
	private final ModelRenderer left_palm_r1;
	private final ModelRenderer tail_1;
	private final ModelRenderer tail_base_r1;
	private final ModelRenderer tail_2;
	private final ModelRenderer tail_mid_r1;
	private final ModelRenderer tail_3;
	private final ModelRenderer tail_tip_r1;
	private final ModelRenderer right_leg;
	private final ModelRenderer right_thigh_muscle_r1;
	private final ModelRenderer right_shin;
	private final ModelRenderer right_calf_r1;
	private final ModelRenderer right_knee_fur_r1;
	private final ModelRenderer right_foot;
	private final ModelRenderer right_metatarsus_r1;
	private final ModelRenderer right_hock_spur_r1;
	private final ModelRenderer right_paw;
	private final ModelRenderer left_leg;
	private final ModelRenderer left_thigh_muscle_r1;
	private final ModelRenderer left_shin;
	private final ModelRenderer left_calf_r1;
	private final ModelRenderer left_knee_fur_r1;
	private final ModelRenderer left_foot;
	private final ModelRenderer left_metatarsus_r1;
	private final ModelRenderer left_hock_spur_r1;
	private final ModelRenderer left_paw;

	public WerewolfCrinosModel() {
		texWidth = 128;
		texHeight = 128;

		root = new ModelRenderer(this);
		root.setPos(0.0F, 24.0F, 0.0F);
		

		body = new ModelRenderer(this);
		body.setPos(0.0F, -18.0F, 3.0F);
		root.addChild(body);
		

		pelvis_r1 = new ModelRenderer(this);
		pelvis_r1.setPos(0.0F, 0.0F, 0.0F);
		body.addChild(pelvis_r1);
		setRotationAngle(pelvis_r1, 0.1745F, 0.0F, 0.0F);
		pelvis_r1.texOffs(0, 44).addBox(-5.0F, -3.0F, -3.0F, 10.0F, 6.0F, 6.0F, 0.0F, false);

		abdomen = new ModelRenderer(this);
		abdomen.setPos(0.0F, -2.0F, -0.5F);
		body.addChild(abdomen);
		

		abdomen_ridge_r1 = new ModelRenderer(this);
		abdomen_ridge_r1.setPos(0.0F, 0.0F, 0.0F);
		abdomen.addChild(abdomen_ridge_r1);
		setRotationAngle(abdomen_ridge_r1, 0.2618F, 0.0F, 0.0F);
		abdomen_ridge_r1.texOffs(96, 9).addBox(-3.5F, -6.0F, -4.0F, 7.0F, 6.0F, 2.0F, 0.0F, false);
		abdomen_ridge_r1.texOffs(46, 12).addBox(-4.5F, -7.0F, -3.0F, 9.0F, 7.0F, 6.0F, 0.0F, false);

		chest = new ModelRenderer(this);
		chest.setPos(0.0F, -6.7615F, -1.8117F);
		abdomen.addChild(chest);
		

		mane_chest_ruff_r1 = new ModelRenderer(this);
		mane_chest_ruff_r1.setPos(0.0F, 0.0F, 0.0F);
		chest.addChild(mane_chest_ruff_r1);
		setRotationAngle(mane_chest_ruff_r1, 0.5585F, 0.0F, 0.0F);
		mane_chest_ruff_r1.texOffs(20, 91).addBox(-4.5F, -6.0F, -6.0F, 9.0F, 5.0F, 2.0F, 0.0F, false);
		mane_chest_ruff_r1.texOffs(60, 54).addBox(-5.0F, -9.0F, 2.5F, 10.0F, 4.0F, 5.0F, 0.0F, false);
		mane_chest_ruff_r1.texOffs(0, 17).addBox(-8.0F, -10.0F, -2.5F, 16.0F, 4.0F, 7.0F, 0.0F, false);
		mane_chest_ruff_r1.texOffs(60, 95).addBox(-6.5F, -8.0F, -6.5F, 6.0F, 6.0F, 3.0F, 0.0F, false);
		mane_chest_ruff_r1.texOffs(42, 94).addBox(0.5F, -8.0F, -6.5F, 6.0F, 6.0F, 3.0F, 0.0F, false);
		mane_chest_ruff_r1.texOffs(0, 0).addBox(-7.0F, -9.0F, -4.0F, 14.0F, 9.0F, 8.0F, 0.0F, false);

		neck = new ModelRenderer(this);
		neck.setPos(0.0F, -6.2385F, -4.1883F);
		chest.addChild(neck);
		

		neck_mane_r1 = new ModelRenderer(this);
		neck_mane_r1.setPos(0.0F, 0.0F, 0.0F);
		neck.addChild(neck_mane_r1);
		setRotationAngle(neck_mane_r1, 0.9599F, 0.0F, 0.0F);
		neck_mane_r1.texOffs(0, 71).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 5.0F, 4.0F, 0.0F, false);
		neck_mane_r1.texOffs(60, 63).addBox(-3.0F, -4.0F, -3.0F, 6.0F, 4.0F, 6.0F, 0.0F, false);

		head = new ModelRenderer(this);
		head.setPos(0.0F, -1.5F, -3.0F);
		neck.addChild(head);
		head.texOffs(0, 28).addBox(-4.0F, -6.5F, -5.5F, 8.0F, 8.0F, 8.0F, 0.0F, false);
		head.texOffs(78, 95).addBox(-4.0F, -7.5F, -6.5F, 8.0F, 2.0F, 3.0F, 0.0F, false);
		head.texOffs(78, 73).addBox(-2.5F, -3.0F, -11.5F, 5.0F, 4.0F, 6.0F, 0.0F, false);
		head.texOffs(46, 25).addBox(-2.0F, -3.0F, -12.5F, 4.0F, 2.0F, 1.0F, 0.0F, false);
		head.texOffs(24, 75).addBox(1.5F, 0.5F, -10.5F, 1.0F, 2.0F, 1.0F, 0.0F, false);
		head.texOffs(74, 108).addBox(-2.5F, 0.5F, -10.5F, 1.0F, 2.0F, 1.0F, 0.0F, false);

		head_mane_r1 = new ModelRenderer(this);
		head_mane_r1.setPos(0.0F, -5.5F, 1.5F);
		head.addChild(head_mane_r1);
		setRotationAngle(head_mane_r1, -0.384F, 0.0F, 0.0F);
		head_mane_r1.texOffs(44, 0).addBox(-4.5F, -1.5F, -3.0F, 9.0F, 4.5F, 7.0F, 0.0F, false);

		cheek_fur_right_r1 = new ModelRenderer(this);
		cheek_fur_right_r1.setPos(0.0F, 0.0F, 0.0F);
		head.addChild(cheek_fur_right_r1);
		setRotationAngle(cheek_fur_right_r1, 0.0F, 0.0F, -0.2094F);
		cheek_fur_right_r1.texOffs(94, 100).addBox(-6.5F, -2.0F, -2.5F, 2.5F, 4.5F, 5.0F, 0.0F, false);

		cheek_fur_left_r1 = new ModelRenderer(this);
		cheek_fur_left_r1.setPos(0.0F, 0.0F, 0.0F);
		head.addChild(cheek_fur_left_r1);
		setRotationAngle(cheek_fur_left_r1, 0.0F, 0.0F, 0.2094F);
		cheek_fur_left_r1.texOffs(78, 100).addBox(4.0F, -2.0F, -2.5F, 2.5F, 4.5F, 5.0F, 0.0F, false);

		jaw = new ModelRenderer(this);
		jaw.setPos(0.0F, 0.5F, -4.5F);
		head.addChild(jaw);
		jaw.texOffs(88, 34).addBox(-2.5F, 0.0F, -6.0F, 5.0F, 2.0F, 6.0F, 0.0F, false);
		jaw.texOffs(108, 32).addBox(1.0F, -1.0F, -6.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
		jaw.texOffs(30, 110).addBox(-2.0F, -1.0F, -6.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
		jaw.texOffs(96, 17).addBox(-1.5F, 2.0F, -5.0F, 3.0F, 1.5F, 3.0F, 0.0F, false);

		right_ear = new ModelRenderer(this);
		right_ear.setPos(-3.0F, -6.5F, 1.0F);
		head.addChild(right_ear);
		

		right_ear_base_r1 = new ModelRenderer(this);
		right_ear_base_r1.setPos(0.0F, 0.0F, 0.0F);
		right_ear.addChild(right_ear_base_r1);
		setRotationAngle(right_ear_base_r1, 0.0F, 0.0F, -0.2443F);
		right_ear_base_r1.texOffs(18, 105).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F, 0.0F, false);

		right_ear_tip = new ModelRenderer(this);
		right_ear_tip.setPos(-0.8F, -2.9F, 0.0F);
		right_ear.addChild(right_ear_tip);
		

		right_ear_tip_cube_r1 = new ModelRenderer(this);
		right_ear_tip_cube_r1.setPos(0.0F, 0.0F, 0.0F);
		right_ear_tip.addChild(right_ear_tip_cube_r1);
		setRotationAngle(right_ear_tip_cube_r1, 0.0F, 0.0F, -0.4189F);
		right_ear_tip_cube_r1.texOffs(54, 69).addBox(-1.0F, -3.0F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);

		left_ear = new ModelRenderer(this);
		left_ear.setPos(3.0F, -6.5F, 1.0F);
		head.addChild(left_ear);
		

		left_ear_base_r1 = new ModelRenderer(this);
		left_ear_base_r1.setPos(0.0F, 0.0F, 0.0F);
		left_ear.addChild(left_ear_base_r1);
		setRotationAngle(left_ear_base_r1, 0.0F, 0.0F, 0.2443F);
		left_ear_base_r1.texOffs(26, 105).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F, 0.0F, false);

		left_ear_tip = new ModelRenderer(this);
		left_ear_tip.setPos(0.8F, -2.9F, 0.0F);
		left_ear.addChild(left_ear_tip);
		

		left_ear_tip_cube_r1 = new ModelRenderer(this);
		left_ear_tip_cube_r1.setPos(0.0F, 0.0F, 0.0F);
		left_ear_tip.addChild(left_ear_tip_cube_r1);
		setRotationAngle(left_ear_tip_cube_r1, 0.0F, 0.0F, 0.4189F);
		left_ear_tip_cube_r1.texOffs(106, 62).addBox(-1.0F, -3.0F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);

		right_arm = new ModelRenderer(this);
		right_arm.setPos(-9.5F, -4.2385F, -3.6883F);
		chest.addChild(right_arm);
		right_arm.texOffs(0, 80).addBox(-3.0F, -2.5F, -2.5F, 6.0F, 5.0F, 5.0F, 0.0F, false);

		right_upper_arm_r1 = new ModelRenderer(this);
		right_upper_arm_r1.setPos(0.0F, 0.0F, 0.0F);
		right_arm.addChild(right_upper_arm_r1);
		setRotationAngle(right_upper_arm_r1, -0.0698F, 0.0F, 0.2443F);
		right_upper_arm_r1.texOffs(44, 82).addBox(-2.5F, 2.0F, -2.5F, 5.0F, 7.0F, 5.0F, 0.0F, false);

		right_shoulder_fur_r1 = new ModelRenderer(this);
		right_shoulder_fur_r1.setPos(0.0F, 0.0F, 0.0F);
		right_arm.addChild(right_shoulder_fur_r1);
		setRotationAngle(right_shoulder_fur_r1, 0.0F, 0.0F, -0.1396F);
		right_shoulder_fur_r1.texOffs(38, 103).addBox(-2.5F, -4.5F, -2.0F, 5.0F, 2.5F, 4.0F, 0.0F, false);

		right_forearm = new ModelRenderer(this);
		right_forearm.setPos(-2.172F, 8.7114F, -0.6278F);
		right_arm.addChild(right_forearm);
		

		right_forearm_fur_r1 = new ModelRenderer(this);
		right_forearm_fur_r1.setPos(0.0F, 0.0F, 0.0F);
		right_forearm.addChild(right_forearm_fur_r1);
		setRotationAngle(right_forearm_fur_r1, -0.5934F, 0.0F, 0.0873F);
		right_forearm_fur_r1.texOffs(54, 73).addBox(-3.0F, 1.0F, -3.0F, 6.0F, 3.0F, 6.0F, 0.0F, false);
		right_forearm_fur_r1.texOffs(64, 83).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 7.0F, 5.0F, 0.0F, false);

		right_hand = new ModelRenderer(this);
		right_hand.setPos(-0.5058F, 5.7812F, -3.9144F);
		right_forearm.addChild(right_hand);
		

		right_thumb_claw_r1 = new ModelRenderer(this);
		right_thumb_claw_r1.setPos(3.0778F, 4.136F, -3.1753F);
		right_hand.addChild(right_thumb_claw_r1);
		setRotationAngle(right_thumb_claw_r1, 0.3381F, -0.0886F, 0.0023F);
		right_thumb_claw_r1.texOffs(10, 110).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, 0.0F, false);

		right_thumb_r1 = new ModelRenderer(this);
		right_thumb_r1.setPos(2.2797F, 1.795F, -1.3284F);
		right_hand.addChild(right_thumb_r1);
		setRotationAngle(right_thumb_r1, -0.6591F, -0.0804F, -0.243F);
		right_thumb_r1.texOffs(24, 71).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, 0.0F, false);

		right_claw_3_r1 = new ModelRenderer(this);
		right_claw_3_r1.setPos(-1.8072F, 4.5342F, -3.8567F);
		right_hand.addChild(right_claw_3_r1);
		setRotationAngle(right_claw_3_r1, 0.384F, 0.0F, -0.1292F);
		right_claw_3_r1.texOffs(0, 110).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, 0.0F, false);

		right_finger_3_r1 = new ModelRenderer(this);
		right_finger_3_r1.setPos(-1.2903F, 2.295F, -1.9284F);
		right_hand.addChild(right_finger_3_r1);
		setRotationAngle(right_finger_3_r1, -0.6981F, 0.0F, 0.2269F);
		right_finger_3_r1.texOffs(28, 64).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, 0.0F, false);

		right_claw_2_r1 = new ModelRenderer(this);
		right_claw_2_r1.setPos(-0.1203F, 4.5931F, -3.8567F);
		right_hand.addChild(right_claw_2_r1);
		setRotationAngle(right_claw_2_r1, 0.384F, 0.0F, -0.1745F);
		right_claw_2_r1.texOffs(34, 109).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, 0.0F, false);

		right_finger_2_r1 = new ModelRenderer(this);
		right_finger_2_r1.setPos(-0.1203F, 2.295F, -1.9284F);
		right_hand.addChild(right_finger_2_r1);
		setRotationAngle(right_finger_2_r1, -0.6981F, 0.0F, 0.0F);
		right_finger_2_r1.texOffs(28, 60).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, 0.0F, false);

		right_claw_1_r1 = new ModelRenderer(this);
		right_claw_1_r1.setPos(1.5667F, 4.5342F, -3.8567F);
		right_hand.addChild(right_claw_1_r1);
		setRotationAngle(right_claw_1_r1, 0.384F, 0.0F, -0.2199F);
		right_claw_1_r1.texOffs(108, 96).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, 0.0F, false);

		right_finger_1_r1 = new ModelRenderer(this);
		right_finger_1_r1.setPos(1.0497F, 2.295F, -1.9284F);
		right_hand.addChild(right_finger_1_r1);
		setRotationAngle(right_finger_1_r1, -0.6981F, 0.0F, -0.2269F);
		right_finger_1_r1.texOffs(28, 56).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, 0.0F, false);

		right_palm_r1 = new ModelRenderer(this);
		right_palm_r1.setPos(0.0F, 0.0F, 0.0F);
		right_hand.addChild(right_palm_r1);
		setRotationAngle(right_palm_r1, -0.6981F, 0.0F, 0.0524F);
		right_palm_r1.texOffs(104, 82).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 3.0F, 4.0F, 0.0F, false);

		left_arm = new ModelRenderer(this);
		left_arm.setPos(9.5F, -4.2385F, -3.6883F);
		chest.addChild(left_arm);
		left_arm.texOffs(84, 63).addBox(-3.0F, -2.5F, -2.5F, 6.0F, 5.0F, 5.0F, 0.0F, false);

		left_upper_arm_r1 = new ModelRenderer(this);
		left_upper_arm_r1.setPos(0.0F, 0.0F, 0.0F);
		left_arm.addChild(left_upper_arm_r1);
		setRotationAngle(left_upper_arm_r1, -0.0698F, 0.0F, -0.2443F);
		left_upper_arm_r1.texOffs(84, 83).addBox(-2.5F, 2.0F, -2.5F, 5.0F, 7.0F, 5.0F, 0.0F, false);

		left_shoulder_fur_r1 = new ModelRenderer(this);
		left_shoulder_fur_r1.setPos(0.0F, 0.0F, 0.0F);
		left_arm.addChild(left_shoulder_fur_r1);
		setRotationAngle(left_shoulder_fur_r1, 0.0F, 0.0F, 0.1396F);
		left_shoulder_fur_r1.texOffs(56, 104).addBox(-2.5F, -4.5F, -2.0F, 5.0F, 2.5F, 4.0F, 0.0F, false);

		left_forearm = new ModelRenderer(this);
		left_forearm.setPos(2.172F, 8.7114F, -0.6278F);
		left_arm.addChild(left_forearm);
		

		left_forearm_fur_r1 = new ModelRenderer(this);
		left_forearm_fur_r1.setPos(0.0F, 0.0F, 0.0F);
		left_forearm.addChild(left_forearm_fur_r1);
		setRotationAngle(left_forearm_fur_r1, -0.5934F, 0.0F, -0.0873F);
		left_forearm_fur_r1.texOffs(76, 0).addBox(-3.0F, 1.0F, -3.0F, 6.0F, 3.0F, 6.0F, 0.0F, false);
		left_forearm_fur_r1.texOffs(88, 22).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 7.0F, 5.0F, 0.0F, false);

		left_hand = new ModelRenderer(this);
		left_hand.setPos(0.5058F, 5.7812F, -3.9144F);
		left_forearm.addChild(left_hand);
		

		left_thumb_claw_r1 = new ModelRenderer(this);
		left_thumb_claw_r1.setPos(-2.7778F, 4.136F, -2.1753F);
		left_hand.addChild(left_thumb_claw_r1);
		setRotationAngle(left_thumb_claw_r1, 0.3244F, 0.1313F, -0.0396F);
		left_thumb_claw_r1.texOffs(26, 110).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, 0.0F, false);

		left_thumb_r1 = new ModelRenderer(this);
		left_thumb_r1.setPos(-2.2797F, 1.795F, -0.3284F);
		left_hand.addChild(left_thumb_r1);
		setRotationAngle(left_thumb_r1, -0.6632F, 0.0F, 0.2269F);
		left_thumb_r1.texOffs(6, 107).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, 0.0F, false);

		left_claw_3_r1 = new ModelRenderer(this);
		left_claw_3_r1.setPos(-1.5667F, 4.5342F, -3.8567F);
		left_hand.addChild(left_claw_3_r1);
		setRotationAngle(left_claw_3_r1, 0.384F, 0.0F, 0.2199F);
		left_claw_3_r1.texOffs(22, 110).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, 0.0F, false);

		left_finger_3_r1 = new ModelRenderer(this);
		left_finger_3_r1.setPos(-1.0497F, 2.295F, -1.9284F);
		left_hand.addChild(left_finger_3_r1);
		setRotationAngle(left_finger_3_r1, -0.6981F, 0.0F, 0.2269F);
		left_finger_3_r1.texOffs(34, 105).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, 0.0F, false);

		left_claw_2_r1 = new ModelRenderer(this);
		left_claw_2_r1.setPos(0.1203F, 4.5931F, -3.8567F);
		left_hand.addChild(left_claw_2_r1);
		setRotationAngle(left_claw_2_r1, 0.384F, 0.0F, 0.1745F);
		left_claw_2_r1.texOffs(18, 110).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, 0.0F, false);

		left_finger_2_r1 = new ModelRenderer(this);
		left_finger_2_r1.setPos(0.1203F, 2.295F, -1.9284F);
		left_hand.addChild(left_finger_2_r1);
		setRotationAngle(left_finger_2_r1, -0.6981F, 0.0F, 0.0F);
		left_finger_2_r1.texOffs(74, 104).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, 0.0F, false);

		left_claw_1_r1 = new ModelRenderer(this);
		left_claw_1_r1.setPos(1.8072F, 4.5342F, -3.8567F);
		left_hand.addChild(left_claw_1_r1);
		setRotationAngle(left_claw_1_r1, 0.384F, 0.0F, 0.1292F);
		left_claw_1_r1.texOffs(14, 110).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, 0.0F, false);

		left_finger_1_r1 = new ModelRenderer(this);
		left_finger_1_r1.setPos(1.2903F, 2.295F, -1.9284F);
		left_hand.addChild(left_finger_1_r1);
		setRotationAngle(left_finger_1_r1, -0.6981F, 0.0F, -0.2269F);
		left_finger_1_r1.texOffs(38, 98).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, 0.0F, false);

		left_palm_r1 = new ModelRenderer(this);
		left_palm_r1.setPos(0.0F, 0.0F, 0.0F);
		left_hand.addChild(left_palm_r1);
		setRotationAngle(left_palm_r1, -0.6981F, 0.0F, -0.0524F);
		left_palm_r1.texOffs(104, 89).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 3.0F, 4.0F, 0.0F, false);

		tail_1 = new ModelRenderer(this);
		tail_1.setPos(0.0F, -0.5F, 3.0F);
		body.addChild(tail_1);
		

		tail_base_r1 = new ModelRenderer(this);
		tail_base_r1.setPos(0.0F, 0.0F, 0.0F);
		tail_1.addChild(tail_base_r1);
		setRotationAngle(tail_base_r1, 1.2217F, 0.0F, 0.0F);
		tail_base_r1.texOffs(100, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F, 0.0F, false);

		tail_2 = new ModelRenderer(this);
		tail_2.setPos(0.0F, 1.7101F, 4.6985F);
		tail_1.addChild(tail_2);
		

		tail_mid_r1 = new ModelRenderer(this);
		tail_mid_r1.setPos(0.0F, 0.0F, 0.0F);
		tail_2.addChild(tail_mid_r1);
		setRotationAngle(tail_mid_r1, 1.0472F, 0.0F, 0.0F);
		tail_mid_r1.texOffs(100, 73).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F, 0.0F, false);

		tail_3 = new ModelRenderer(this);
		tail_3.setPos(0.0F, 2.5F, 4.3301F);
		tail_2.addChild(tail_3);
		

		tail_tip_r1 = new ModelRenderer(this);
		tail_tip_r1.setPos(0.0F, 0.0F, 0.0F);
		tail_3.addChild(tail_tip_r1);
		setRotationAngle(tail_tip_r1, 0.7854F, 0.0F, 0.0F);
		tail_tip_r1.texOffs(90, 52).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 5.0F, 5.0F, 0.0F, false);

		right_leg = new ModelRenderer(this);
		right_leg.setPos(-4.0F, -18.0F, 3.0F);
		root.addChild(right_leg);
		

		right_thigh_muscle_r1 = new ModelRenderer(this);
		right_thigh_muscle_r1.setPos(0.0F, 0.0F, 0.0F);
		right_leg.addChild(right_thigh_muscle_r1);
		setRotationAngle(right_thigh_muscle_r1, -0.6109F, 0.0F, 0.0F);
		right_thigh_muscle_r1.texOffs(32, 28).addBox(-4.0F, -1.0F, -4.0F, 8.0F, 5.0F, 8.0F, 0.0F, false);
		right_thigh_muscle_r1.texOffs(32, 54).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 8.0F, 7.0F, 0.0F, false);

		right_shin = new ModelRenderer(this);
		right_shin.setPos(0.0F, 6.5532F, -4.5886F);
		right_leg.addChild(right_shin);
		

		right_calf_r1 = new ModelRenderer(this);
		right_calf_r1.setPos(0.0F, 0.0F, 0.0F);
		right_shin.addChild(right_calf_r1);
		setRotationAngle(right_calf_r1, 0.6981F, 0.0F, 0.0F);
		right_calf_r1.texOffs(64, 25).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 4.0F, 6.0F, 0.0F, false);
		right_calf_r1.texOffs(76, 9).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 8.0F, 5.0F, 0.0F, false);

		right_knee_fur_r1 = new ModelRenderer(this);
		right_knee_fur_r1.setPos(0.0F, 0.0F, 0.0F);
		right_shin.addChild(right_knee_fur_r1);
		setRotationAngle(right_knee_fur_r1, 0.0873F, 0.0F, 0.0F);
		right_knee_fur_r1.texOffs(20, 98).addBox(-2.5F, -1.0F, -4.0F, 5.0F, 3.0F, 4.0F, 0.0F, false);

		right_foot = new ModelRenderer(this);
		right_foot.setPos(0.0F, 6.1284F, 5.1423F);
		right_shin.addChild(right_foot);
		

		right_metatarsus_r1 = new ModelRenderer(this);
		right_metatarsus_r1.setPos(0.0F, 0.0F, 0.0F);
		right_foot.addChild(right_metatarsus_r1);
		setRotationAngle(right_metatarsus_r1, -0.7854F, 0.0F, 0.0F);
		right_metatarsus_r1.texOffs(0, 90).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 5.0F, 5.0F, 0.0F, false);

		right_hock_spur_r1 = new ModelRenderer(this);
		right_hock_spur_r1.setPos(0.0F, 0.0F, 0.0F);
		right_foot.addChild(right_hock_spur_r1);
		setRotationAngle(right_hock_spur_r1, 0.6981F, 0.0F, 0.0F);
		right_hock_spur_r1.texOffs(44, 78).addBox(-1.0F, -1.0F, 1.0F, 2.0F, 2.0F, 2.0F, 0.0F, false);

		right_paw = new ModelRenderer(this);
		right_paw.setPos(0.0F, 3.5355F, -3.5355F);
		right_foot.addChild(right_paw);
		right_paw.texOffs(64, 45).addBox(-3.0F, -0.2171F, -6.0F, 6.0F, 2.0F, 6.5F, 0.0F, false);
		right_paw.texOffs(56, 25).addBox(1.2F, 0.7829F, -8.0F, 1.0F, 1.0F, 2.0F, 0.0F, false);
		right_paw.texOffs(10, 107).addBox(1.2F, 0.7829F, -9.5F, 1.0F, 1.0F, 1.5F, 0.0F, false);
		right_paw.texOffs(76, 22).addBox(-0.5F, 0.7829F, -8.0F, 1.0F, 1.0F, 2.0F, 0.0F, false);
		right_paw.texOffs(108, 17).addBox(-0.5F, 0.7829F, -9.5F, 1.0F, 1.0F, 1.5F, 0.0F, false);
		right_paw.texOffs(82, 22).addBox(-2.2F, 0.7829F, -8.0F, 1.0F, 1.0F, 2.0F, 0.0F, false);
		right_paw.texOffs(108, 20).addBox(-2.2F, 0.7829F, -9.5F, 1.0F, 1.0F, 1.5F, 0.0F, false);

		left_leg = new ModelRenderer(this);
		left_leg.setPos(4.0F, -18.0F, 3.0F);
		root.addChild(left_leg);
		

		left_thigh_muscle_r1 = new ModelRenderer(this);
		left_thigh_muscle_r1.setPos(0.0F, 0.0F, 0.0F);
		left_leg.addChild(left_thigh_muscle_r1);
		setRotationAngle(left_thigh_muscle_r1, -0.6109F, 0.0F, 0.0F);
		left_thigh_muscle_r1.texOffs(32, 41).addBox(-4.0F, -1.0F, -4.0F, 8.0F, 5.0F, 8.0F, 0.0F, false);
		left_thigh_muscle_r1.texOffs(0, 56).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 8.0F, 7.0F, 0.0F, false);

		left_shin = new ModelRenderer(this);
		left_shin.setPos(0.0F, 6.5532F, -4.5886F);
		left_leg.addChild(left_shin);
		

		left_calf_r1 = new ModelRenderer(this);
		left_calf_r1.setPos(0.0F, 0.0F, 0.0F);
		left_shin.addChild(left_calf_r1);
		setRotationAngle(left_calf_r1, 0.6981F, 0.0F, 0.0F);
		left_calf_r1.texOffs(64, 35).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 4.0F, 6.0F, 0.0F, false);
		left_calf_r1.texOffs(24, 78).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 8.0F, 5.0F, 0.0F, false);

		left_knee_fur_r1 = new ModelRenderer(this);
		left_knee_fur_r1.setPos(0.0F, 0.0F, 0.0F);
		left_shin.addChild(left_knee_fur_r1);
		setRotationAngle(left_knee_fur_r1, 0.0873F, 0.0F, 0.0F);
		left_knee_fur_r1.texOffs(0, 100).addBox(-2.5F, -1.0F, -4.0F, 5.0F, 3.0F, 4.0F, 0.0F, false);

		left_foot = new ModelRenderer(this);
		left_foot.setPos(0.0F, 6.1284F, 5.1423F);
		left_shin.addChild(left_foot);
		

		left_metatarsus_r1 = new ModelRenderer(this);
		left_metatarsus_r1.setPos(0.0F, 0.0F, 0.0F);
		left_foot.addChild(left_metatarsus_r1);
		setRotationAngle(left_metatarsus_r1, -0.7854F, 0.0F, 0.0F);
		left_metatarsus_r1.texOffs(90, 42).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 5.0F, 5.0F, 0.0F, false);

		left_hock_spur_r1 = new ModelRenderer(this);
		left_hock_spur_r1.setPos(0.0F, 0.0F, 0.0F);
		left_foot.addChild(left_hock_spur_r1);
		setRotationAngle(left_hock_spur_r1, 0.6981F, 0.0F, 0.0F);
		left_hock_spur_r1.texOffs(100, 96).addBox(-1.0F, -1.0F, 1.0F, 2.0F, 2.0F, 2.0F, 0.0F, false);

		left_paw = new ModelRenderer(this);
		left_paw.setPos(0.0F, 3.5355F, -3.5355F);
		left_foot.addChild(left_paw);
		left_paw.texOffs(28, 69).addBox(-3.0F, -0.2171F, -6.0F, 6.0F, 2.0F, 6.5F, 0.0F, false);
		left_paw.texOffs(106, 66).addBox(1.2F, 0.7829F, -8.0F, 1.0F, 1.0F, 2.0F, 0.0F, false);
		left_paw.texOffs(108, 23).addBox(1.2F, 0.7829F, -9.5F, 1.0F, 1.0F, 1.5F, 0.0F, false);
		left_paw.texOffs(106, 69).addBox(-0.5F, 0.7829F, -8.0F, 1.0F, 1.0F, 2.0F, 0.0F, false);
		left_paw.texOffs(108, 26).addBox(-0.5F, 0.7829F, -9.5F, 1.0F, 1.0F, 1.5F, 0.0F, false);
		left_paw.texOffs(0, 107).addBox(-2.2F, 0.7829F, -8.0F, 1.0F, 1.0F, 2.0F, 0.0F, false);
		left_paw.texOffs(108, 29).addBox(-2.2F, 0.7829F, -9.5F, 1.0F, 1.0F, 1.5F, 0.0F, false);

		initAnimation();
	}

	private ModelRenderer[] animated;
	private float[] rightArmPos;
	private float[] leftArmPos;

	/** Chamado no fim do construtor: guarda os ossos que as animações mexem e a posição de repouso dos braços. */
	private void initAnimation() {
		animated = new ModelRenderer[] { body, abdomen, chest, neck, head, jaw, right_ear, left_ear,
				right_arm, right_forearm, right_hand, left_arm, left_forearm, left_hand,
				tail_1, tail_2, tail_3, right_leg, right_shin, right_foot, left_leg, left_shin, left_foot };
		rightArmPos = new float[] { right_arm.x, right_arm.y, right_arm.z };
		leftArmPos = new float[] { left_arm.x, left_arm.y, left_arm.z };
	}

	@Override
	public void setupAnim(AbstractClientPlayerEntity p, float limbSwing, float amt, float age, float netYaw, float pitch) {
		for (ModelRenderer bone : animated) {
			bone.xRot = 0.0F;
			bone.yRot = 0.0F;
			bone.zRot = 0.0F;
		}
		right_arm.setPos(rightArmPos[0], rightArmPos[1], rightArmPos[2]);
		left_arm.setPos(leftArmPos[0], leftArmPos[1], leftArmPos[2]);

		final float rad = (float) Math.PI / 180.0F;
		float walk = limbSwing * 0.6662F;
		amt = Math.min(amt, 1.0F);

		// cabeça acompanha a câmera; o pescoço absorve uma parte
		head.yRot = netYaw * rad * 0.8F;
		head.xRot = pitch * rad * 0.8F;
		neck.yRot = netYaw * rad * 0.2F;
		neck.xRot = pitch * rad * 0.2F;

		// respiração
		chest.xRot += MathHelper.sin(age * 0.067F) * 0.025F;

		// pernas: em jogo, xRot negativo = perna para frente; o joelho dobra mais quando ela avança
		float rl = MathHelper.cos(walk) * 1.0F * amt;
		float ll = MathHelper.cos(walk + (float) Math.PI) * 1.0F * amt;
		right_leg.xRot = rl;
		left_leg.xRot = ll;
		right_shin.xRot = Math.max(0.0F, -rl) * 1.1F;
		left_shin.xRot = Math.max(0.0F, -ll) * 1.1F;
		right_foot.xRot = -right_shin.xRot * 0.7F;
		left_foot.xRot = -left_shin.xRot * 0.7F;

		// braços balançam contra as pernas
		right_arm.xRot = -rl * 0.9F;
		left_arm.xRot = -ll * 0.9F;
		right_forearm.xRot = Math.min(0.0F, right_arm.xRot) * 0.6F;
		left_forearm.xRot = Math.min(0.0F, left_arm.xRot) * 0.6F;

		// corrida: tronco inclinado, cauda erguida
		body.xRot += 0.15F * amt;
		head.xRot -= 0.15F * amt;
		float sway = MathHelper.sin(age * 0.08F) * 0.12F + MathHelper.sin(walk) * 0.3F * amt;
		tail_1.yRot = sway;
		tail_2.yRot = sway * 0.7F;
		tail_3.yRot = sway * 0.5F;
		tail_1.xRot = 0.25F * amt;

		// agachar
		if (p.isCrouching()) {
			body.xRot += 0.4F;
			head.xRot -= 0.3F;
		}

		// orelhas tremem
		right_ear.zRot = MathHelper.sin(age * 0.21F) * 0.06F;
		left_ear.zRot = MathHelper.sin(age * 0.17F + 1.0F) * 0.06F;

		// mandíbula: ofegante parado, abre no golpe
		float open = 0.08F + 0.03F * (MathHelper.sin(age * 0.09F) + 1.0F);

		// golpe de garra
		float a = p.getAttackAnim(Minecraft.getInstance().getFrameTime());
		if (a > 0.0F) {
			float strike = MathHelper.sin((1.0F - (1.0F - a) * (1.0F - a)) * (float) Math.PI);
			float arc = MathHelper.sin(a * (float) Math.PI);
			HandSide side = p.swingingArm == Hand.MAIN_HAND ? p.getMainArm() : p.getMainArm().getOpposite();
			ModelRenderer arm = side == HandSide.RIGHT ? right_arm : left_arm;
			ModelRenderer fore = side == HandSide.RIGHT ? right_forearm : left_forearm;
			arm.xRot += -1.9F * strike;
			fore.xRot += -0.6F * strike;
			chest.xRot += 0.25F * arc;
			head.xRot -= 0.15F * arc;
			open += 0.6F * arc;
		}
		jaw.xRot = open;
	}

	/**
	 * Braço em primeira pessoa: o osso do braço (com antebraço e mão) na posição de ombro do braço
	 * vanilla, sem rotação, dentro da matriz que o jogo já montou para a mão.
	 */
	public void renderFirstPersonArm(MatrixStack stack, IVertexBuilder buffer, int light, int overlay, HandSide side) {
		boolean right = side == HandSide.RIGHT;
		ModelRenderer arm = right ? right_arm : left_arm;
		ModelRenderer fore = right ? right_forearm : left_forearm;
		ModelRenderer hand = right ? right_hand : left_hand;
		arm.setPos(right ? -5.0F : 5.0F, 2.0F, 0.0F);
		arm.xRot = 0.0F;
		arm.yRot = 0.0F;
		arm.zRot = 0.0F;
		fore.xRot = 0.0F;
		hand.xRot = 0.0F;
		stack.pushPose();
		stack.scale(0.8F, 0.8F, 0.8F);
		arm.render(stack, buffer, light, overlay);
		stack.popPose();
		arm.setPos(right ? rightArmPos[0] : leftArmPos[0], right ? rightArmPos[1] : leftArmPos[1],
				right ? rightArmPos[2] : leftArmPos[2]);
	}

	@Override
	public void renderToBuffer(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		root.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
	}

	public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
		modelRenderer.xRot = x;
		modelRenderer.yRot = y;
		modelRenderer.zRot = z;
	}
}
