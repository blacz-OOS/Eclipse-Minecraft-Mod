package com.soldierskull.eclipse.client.race;

import com.soldierskull.eclipse.player.race.RaceVisual;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderArmEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Braço em primeira pessoa das formas de lobisomem. Transformação: pelagem e garras sobre o braço
 * do jogador (a pelagem é um pouco maior que o braço, então aparece por cima dele). Forma Alfa: o
 * braço do jogador é substituído pelo braço do modelo Crinos (render vanilla cancelado).
 */
@Mod.EventBusSubscriber(modid = "eclipse", value = Dist.CLIENT)
public final class RaceFirstPersonHandler {

    private static WerewolfOverlayModel model;

    private RaceFirstPersonHandler() {
    }

    @SubscribeEvent
    public static void onRenderArm(RenderArmEvent event) {
        RaceVisual visual = ClientRaceVisuals.get(event.getPlayer());
        if (visual == RaceVisual.ALPHA_FORM) {
            event.setCanceled(true);
            AlphaFormRenderer.model().renderFirstPersonArm(event.getPoseStack(),
                    event.getMultiBufferSource().getBuffer(RenderType.entityCutoutNoCull(AlphaFormRenderer.TEXTURE)),
                    event.getPackedLight(), OverlayTexture.NO_OVERLAY, event.getArm());
            return;
        }
        if (visual != RaceVisual.WEREWOLF_FORM) {
            return;
        }
        if (model == null) {
            model = new WerewolfOverlayModel();
        }
        model.renderFirstPersonArm(event.getPoseStack(),
                event.getMultiBufferSource().getBuffer(RenderType.entityCutoutNoCull(RacePlayerLayer.WEREWOLF_TEXTURE)),
                event.getPackedLight(), OverlayTexture.NO_OVERLAY, event.getArm(), event.getPlayer());
    }
}
