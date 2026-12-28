package com.soldierskull.eclipse.client.gui;

import java.util.List;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.IReorderingProcessor;
import net.minecraft.util.text.ITextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Painel de retrato (entidade que segue o mouse + placa com até duas linhas de texto). */
@OnlyIn(Dist.CLIENT)
public final class PortraitPanel {

    private PortraitPanel() {
    }

    public static void draw(MatrixStack m, FontRenderer font, NpcTheme theme, int px, int py, int pw, int ph,
                            LivingEntity entity, ITextComponent plateText, int mouseX, int mouseY) {
        theme.drawPanel(m, px, py, pw, ph);
        NpcTheme.verticalGradient(m, px + 1, py + 2, px + pw - 1, py + ph - 1, 0x20000000, theme.barBg);

        if (entity != null) {
            int cx = px + pw / 2;
            int feetY = py + ph - 34;
            // O modelo precisa caber na moldura em altura E largura: entidades altas/largas
            // (Forma Alfa ~2,9 blocos, com braços abertos) reduzem a escala; cabeça e garras nunca passam da borda.
            float h = Math.max(0.6F, entity.getBbHeight());
            float availH = feetY - (py + 6);
            float availW = pw - 8;
            float byH = availH / (h * 1.05F);
            float byW = availW / (h * 0.75F);   // largura aproximada do modelo = ~0,75 x altura
            int scale = Math.max(12, Math.round(Math.min(44.0F, Math.min(byH, byW))));

            // recorte: nada do retrato vaza para fora do painel
            Minecraft mc = Minecraft.getInstance();
            double gs = mc.getWindow().getGuiScale();
            int winH = mc.getWindow().getHeight();
            RenderSystem.enableScissor((int) ((px + 1) * gs), (int) (winH - (py + ph - 1) * gs),
                    (int) ((pw - 2) * gs), (int) ((ph - 2) * gs));
            // O olhar segue o mouse só de leve: o render vanilla gira corpo E cabeça até ~30°, o que num
            // modelo largo e curvado (Forma Alfa) deixa a cabeça fora do centro e o tronco "amassado".
            float lookX = Math.max(-18.0F, Math.min(18.0F, (cx - mouseX) * 0.12F));
            float lookY = Math.max(-10.0F, Math.min(10.0F, (feetY - 50 - mouseY) * 0.08F));
            com.soldierskull.eclipse.client.race.AlphaFormRenderer.portraitMode = true;
            try {
                InventoryScreen.renderEntityInInventory(cx, feetY, scale, lookX, lookY, entity);
            } finally {
                com.soldierskull.eclipse.client.race.AlphaFormRenderer.portraitMode = false;
            }
            RenderSystem.disableScissor();
        }

        int plateY = py + ph - 28;
        NpcTheme.frame(m, px + 4, plateY, pw - 8, 24, theme.borderDark);
        List<IReorderingProcessor> lines = font.split(plateText, pw - 14);
        int lineCount = Math.min(2, lines.size());
        int textY = plateY + (24 - lineCount * 10) / 2 + 1;
        for (int i = 0; i < lineCount; i++) {
            IReorderingProcessor line = lines.get(i);
            font.draw(m, line, px + (pw - font.width(line)) / 2F, textY + i * 10, theme.accent);
        }
    }
}
