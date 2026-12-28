package com.soldierskull.eclipse.entity.supernatural.hispowerewolf;

import com.soldierskull.eclipse.Eclipse;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

/** Modelo HispoWerewolfModel - textura em textures/entity/hispo_werewolf.png (128x128). */
public class HispoWerewolfRenderer extends MobRenderer<HispoWerewolfEntity, HispoWerewolfModel> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(Eclipse.MOD_ID, "textures/entity/hispo_werewolf.png");

    public HispoWerewolfRenderer(EntityRendererManager manager) {
        super(manager, new HispoWerewolfModel(), 0.9F);
        this.addLayer(new HispoEyesLayer(this));
    }

    @Override
    public ResourceLocation getTextureLocation(HispoWerewolfEntity entity) {
        return TEXTURE;
    }
}
