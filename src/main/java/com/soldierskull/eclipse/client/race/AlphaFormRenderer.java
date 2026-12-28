package com.soldierskull.eclipse.client.race;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.util.math.vector.Vector3f;
import com.soldierskull.eclipse.player.race.RaceVisual;

import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.entity.Pose;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Forma Alfa: no lugar do jogador, desenha o modelo Crinos (WerewolfCrinosModel). Diferente da
 * Transformação (casca sobre o corpo do jogador), este modelo tem proporções próprias, então o
 * render vanilla do jogador é cancelado enquanto a forma está ativa. Em poses que o modelo não
 * cobre (nadando, dormindo, elytra) o jogo desenha o jogador normal.
 */
@Mod.EventBusSubscriber(modid = "eclipse", value = Dist.CLIENT)
public final class AlphaFormRenderer {

    public static final ResourceLocation TEXTURE =
            new ResourceLocation("eclipse", "textures/entity/race/werewolf_alpha_player.png");

    /** Só os pixels dos olhos (o resto transparente): desenhado em passe emissivo, sempre claro. */
    public static final ResourceLocation EYES_TEXTURE =
            new ResourceLocation("eclipse", "textures/entity/race/werewolf_alpha_player_eyes.png");

    private static WerewolfCrinosModel model;

    /** Ligado pelo PortraitPanel enquanto desenha o retrato na GUI: pose neutra, cabeça reta, leve 3/4. */
    public static boolean portraitMode = false;

    private AlphaFormRenderer() {
    }

    static WerewolfCrinosModel model() {
        if (model == null) {
            model = new WerewolfCrinosModel();
        }
        return model;
    }

    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        PlayerEntity player = event.getPlayer();
        if (!(player instanceof AbstractClientPlayerEntity)
                || ClientRaceVisuals.get((AbstractClientPlayerEntity) player) != RaceVisual.ALPHA_FORM) {
            return;
        }
        if (player.isInvisible() || player.isSpectator()
                || (player.getPose() != Pose.STANDING && player.getPose() != Pose.CROUCHING)) {
            return;
        }
        event.setCanceled(true);

        float pt = event.getPartialRenderTick();
        MatrixStack stack = event.getMatrixStack();
        stack.pushPose();

        float bodyYaw = MathHelper.rotLerp(pt, player.yBodyRotO, player.yBodyRot);
        float headYaw = MathHelper.rotLerp(pt, player.yHeadRotO, player.yHeadRot);
        float pitch = MathHelper.lerp(pt, player.xRotO, player.xRot);
        float age = player.tickCount + pt;
        float amt = Math.min(1.0F, MathHelper.lerp(pt, player.animationSpeedOld, player.animationSpeed));
        float swing = player.animationPosition - player.animationSpeed * (1.0F - pt);
        if (portraitMode) {
            // retrato: o render de inventário gira corpo e cabeça até 30° para o mouse e dá pose de caminhada;
            // num modelo largo e curvado isso "amassa" o tronco e descentraliza a cabeça
            headYaw = bodyYaw;
            pitch = 0.0F;
            amt = 0.0F;
            swing = 0.0F;
        }

        stack.mulPose(Vector3f.YP.rotationDegrees(180.0F - bodyYaw + (portraitMode ? -22.0F : 0.0F)));
        if (player.deathTime > 0) {
            float fall = (float) Math.sqrt((player.deathTime + pt - 1.0F) / 20.0F * 1.6F);
            stack.mulPose(Vector3f.ZP.rotationDegrees(Math.min(fall, 1.0F) * 90.0F));
        }
        stack.scale(-1.0F, -1.0F, 1.0F);
        stack.translate(0.0D, -1.501D, 0.0D);

        WerewolfCrinosModel crinos = model();
        crinos.setupAnim((AbstractClientPlayerEntity) player, swing, amt, age, headYaw - bodyYaw, pitch);
        IVertexBuilder buffer = event.getBuffers().getBuffer(crinos.renderType(TEXTURE));
        crinos.renderToBuffer(stack, buffer, event.getLight(), LivingRenderer.getOverlayCoords(player, 0.0F),
                1.0F, 1.0F, 1.0F, 1.0F);
        // olhos brilhantes (mesmo efeito dos olhos de aranha)
        crinos.renderToBuffer(stack, event.getBuffers().getBuffer(RenderType.eyes(EYES_TEXTURE)),
                LightTexture.pack(15, 15), OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        stack.popPose();
    }
}
