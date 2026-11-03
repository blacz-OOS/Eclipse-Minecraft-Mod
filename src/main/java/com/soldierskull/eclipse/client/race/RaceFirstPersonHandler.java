package com.soldierskull.eclipse.client.race;

import com.soldierskull.eclipse.player.race.RaceVisual;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderArmEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Braço em primeira pessoa da forma de lobisomem: pelagem e garras sobre o braço do jogador.
 * A pelagem é um pouco maior que o braço, então aparece por cima dele mesmo sendo desenhada
 * antes do braço do jogo (o teste de profundidade decide).
 */
@Mod.EventBusSubscriber(modid = "eclipse", value = Dist.CLIENT)
public final class RaceFirstPersonHandler {

    private static WerewolfOverlayModel model;

    private RaceFirstPersonHandler() {
    }

    @SubscribeEvent
    public static void onRenderArm(RenderArmEvent event) {
        if (ClientRaceVisuals.get(event.getPlayer()) != RaceVisual.WEREWOLF_FORM) {
            return;
        }
        if (model == null) {
            model = new WerewolfOverlayModel();
        }
        model.renderFirstPersonArm(event.getPoseStack(),
                event.getMultiBufferSource().getBuffer(RenderType.entityCutoutNoCull(RacePlayerLayer.WEREWOLF_TEXTURE)),
                event.getPackedLight(), OverlayTexture.NO_OVERLAY, event.getArm());
    }
}
