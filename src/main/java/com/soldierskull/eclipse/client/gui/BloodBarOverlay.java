package com.soldierskull.eclipse.client.gui;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.soldierskull.eclipse.player.race.VampireBlood;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.gui.ForgeIngameGui;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Troca a barra de fome pela barra de SANGUE enquanto o jogador for Vampiro: 10 gotas no mesmo
 * lugar da fome (o valor é o próprio nível de fome, ver VampireBlood). Raças humanas e lobisomens
 * continuam com a barra de fome normal.
 */
@Mod.EventBusSubscriber(modid = "eclipse", value = Dist.CLIENT)
public final class BloodBarOverlay {

    private static final ResourceLocation TEXTURE = new ResourceLocation("eclipse", "textures/gui/blood_bar.png");
    private static final int TEX_SIZE = 32;
    private static final int DROP = 9;

    private BloodBarOverlay() {
    }

    @SubscribeEvent
    public static void onRenderFood(RenderGameOverlayEvent.Pre event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.FOOD) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        PlayerEntity player = mc.player;
        if (player == null || mc.options.hideGui || !VampireBlood.isVampire(player)) {
            return;
        }
        event.setCanceled(true);
        if (mc.gameMode == null || !mc.gameMode.canHurtPlayer()) {
            return; // criativo/espectador: sem barra, como a fome
        }

        MatrixStack matrix = event.getMatrixStack();
        int blood = player.getFoodData().getFoodLevel();
        int left = mc.getWindow().getGuiScaledWidth() / 2 + 91;
        int top = mc.getWindow().getGuiScaledHeight() - ForgeIngameGui.right_height;
        ForgeIngameGui.right_height += 10;

        mc.getTextureManager().bind(TEXTURE);
        RenderSystem.enableBlend();
        for (int i = 0; i < 10; i++) {
            int x = left - i * 8 - DROP;
            int u = blood >= i * 2 + 2 ? 0 : (blood == i * 2 + 1 ? DROP : DROP * 2);
            AbstractGui.blit(matrix, x, top, u, 0, DROP, DROP, TEX_SIZE, TEX_SIZE);
        }
        RenderSystem.disableBlend();
    }
}
