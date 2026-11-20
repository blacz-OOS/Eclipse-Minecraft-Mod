package com.soldierskull.eclipse.entity.npc.werewolf;

import com.soldierskull.eclipse.entity.npc.render.HumanoidNPCModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.LivingEntity;

/**
 * Biped (64x64) + focinho, orelhas e cauda. As caixas extras usam a area
 * livre da textura (linha y=32..48, a camada de "jaqueta" que o biped nao usa).
 */
public class WerewolfNPCModel<T extends LivingEntity> extends HumanoidNPCModel<T> {

    private final ModelRenderer tail;

    public WerewolfNPCModel() {
        super();

        ModelRenderer snout = new ModelRenderer(this);
        snout.setPos(0.0F, 0.0F, 0.0F);
        snout.texOffs(0, 32).addBox(-2.0F, -3.0F, -8.0F, 4.0F, 3.0F, 4.0F, 0.0F, false);
        this.head.addChild(snout);

        ModelRenderer earR = new ModelRenderer(this);
        earR.setPos(-3.0F, -8.0F, 0.0F);
        earR.zRot = -0.2F;
        earR.texOffs(16, 32).addBox(-1.0F, -3.0F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);
        this.head.addChild(earR);

        ModelRenderer earL = new ModelRenderer(this);
        earL.setPos(3.0F, -8.0F, 0.0F);
        earL.zRot = 0.2F;
        earL.texOffs(16, 32).addBox(-1.0F, -3.0F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, true);
        this.head.addChild(earL);

        tail = new ModelRenderer(this);
        tail.setPos(0.0F, 10.0F, 2.0F);
        tail.xRot = 0.5F;
        tail.texOffs(24, 32).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 2.0F, 6.0F, 0.0F, false);
        this.body.addChild(tail);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        tail.xRot = 0.5F - Math.min(limbSwingAmount, 1.0F) * 0.5F;
        tail.yRot = (float) Math.sin(ageInTicks * 0.12F) * 0.25F;
    }
}
