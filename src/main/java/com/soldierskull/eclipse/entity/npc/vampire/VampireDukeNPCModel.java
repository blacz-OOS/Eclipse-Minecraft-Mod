package com.soldierskull.eclipse.entity.npc.vampire;

import com.soldierskull.eclipse.entity.npc.render.HumanoidNPCModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.LivingEntity;

/**
 * Biped (64x64) + capa e gola alta. As caixas extras usam a area livre da
 * textura (linha y=32..48, a camada de "jaqueta" que o biped nao usa).
 */
public class VampireDukeNPCModel<T extends LivingEntity> extends HumanoidNPCModel<T> {

    private final ModelRenderer cape;
    private final ModelRenderer collar;

    public VampireDukeNPCModel() {
        super();

        cape = new ModelRenderer(this);
        cape.setPos(0.0F, 0.5F, 2.2F);
        cape.texOffs(0, 32).addBox(-5.0F, 0.0F, 0.0F, 10.0F, 14.0F, 1.0F, 0.0F, false);
        this.body.addChild(cape);

        collar = new ModelRenderer(this);
        collar.setPos(0.0F, 0.0F, 0.0F);
        collar.texOffs(24, 32).addBox(-5.0F, -1.0F, -2.5F, 10.0F, 3.0F, 5.0F, 0.0F, false);
        this.body.addChild(collar);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        cape.xRot = 0.12F + Math.min(limbSwingAmount, 1.0F) * 0.7F + (float) Math.sin(ageInTicks * 0.08F) * 0.03F;
    }
}
