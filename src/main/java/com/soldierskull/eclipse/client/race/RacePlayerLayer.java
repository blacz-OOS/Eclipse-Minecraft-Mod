package com.soldierskull.eclipse.client.race;

import java.util.Map;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.soldierskull.eclipse.player.race.RaceVisual;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.IEntityRenderer;
import net.minecraft.client.renderer.entity.LivingRenderer;
import net.minecraft.client.renderer.entity.PlayerRenderer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.entity.model.PlayerModel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.ResourceLocation;

/**
 * Camada que desenha a aparência racial por cima do jogador: traços permanentes do Vampiro e o
 * modelo padrão de lobisomem enquanto a Transformação está ativa (ver RaceVisual). Humanos não
 * mudam. Fica invisível junto com o jogador (poção de invisibilidade, espectador).
 */
public class RacePlayerLayer extends LayerRenderer<AbstractClientPlayerEntity, PlayerModel<AbstractClientPlayerEntity>> {

    static final ResourceLocation WEREWOLF_TEXTURE =
            new ResourceLocation("eclipse", "textures/entity/race/werewolf_player.png");
    private static final ResourceLocation GLABRO_TEXTURE =
            new ResourceLocation("eclipse", "textures/entity/race/werewolf_glabro_player.png");
    private static final ResourceLocation VAMPIRE_TEXTURE =
            new ResourceLocation("eclipse", "textures/entity/race/vampire_player.png");

    private final WerewolfOverlayModel werewolfModel = new WerewolfOverlayModel();
    private final VampireOverlayModel vampireModel = new VampireOverlayModel();
    private final GlabroOverlayModel glabroModel = new GlabroOverlayModel();

    public RacePlayerLayer(IEntityRenderer<AbstractClientPlayerEntity, PlayerModel<AbstractClientPlayerEntity>> renderer) {
        super(renderer);
    }

    /** Liga a camada aos dois renderizadores de jogador (skin normal e slim). */
    public static void registerLayers() {
        Map<String, PlayerRenderer> skins = Minecraft.getInstance().getEntityRenderDispatcher().getSkinMap();
        for (PlayerRenderer renderer : skins.values()) {
            renderer.addLayer(new RacePlayerLayer(renderer));
            renderer.addLayer(new VampireCapeLayer(renderer));
        }
    }

    @Override
    public void render(MatrixStack stack, IRenderTypeBuffer buffers, int light, AbstractClientPlayerEntity player,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (player.isInvisible() || player.isSpectator()) {
            return;
        }
        RaceVisual visual = ClientRaceVisuals.get(player);
        RaceOverlayModel model;
        ResourceLocation texture;
        if (visual == RaceVisual.WEREWOLF_FORM) {
            model = this.werewolfModel;
            texture = WEREWOLF_TEXTURE;
        } else if (visual == RaceVisual.GLABRO) {
            model = this.glabroModel;
            texture = GLABRO_TEXTURE;
        } else if (visual == RaceVisual.VAMPIRE) {
            model = this.vampireModel;
            texture = VAMPIRE_TEXTURE;
        } else {
            return; // NONE; a Forma Alfa é desenhada por AlphaFormRenderer (substitui o jogador)
        }

        model.setup(getParentModel(), player, limbSwing, limbSwingAmount, ageInTicks, partialTicks);
        int overlay = LivingRenderer.getOverlayCoords(player, 0.0F);
        model.renderShell(stack, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), light, overlay);
        model.renderEyes(stack, buffers.getBuffer(RenderType.eyes(texture)), LightTexture.pack(15, 15),
                OverlayTexture.NO_OVERLAY);
    }
}
