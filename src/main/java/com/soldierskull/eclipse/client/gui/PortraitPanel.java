package com.soldierskull.eclipse.client.gui;

import java.util.List;

import com.mojang.blaze3d.matrix.MatrixStack;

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
            InventoryScreen.renderEntityInInventory(cx, feetY, 44, (float) (cx - mouseX), (float) (feetY - 50 - mouseY), entity);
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
