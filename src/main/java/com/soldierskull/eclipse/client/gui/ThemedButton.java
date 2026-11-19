package com.soldierskull.eclipse.client.gui;

import com.mojang.blaze3d.matrix.MatrixStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.ITextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Botão desenhado com as cores de um {@link NpcTheme} (sem textura). Usado nas telas de NPC e de status. */
@OnlyIn(Dist.CLIENT)
public class ThemedButton extends Button {

    private final NpcTheme theme;
    /** Aba atualmente aberta: fica com o destaque do "hover" e uma barrinha embaixo. */
    public boolean selected = false;

    public ThemedButton(NpcTheme theme, int x, int y, int w, int h, ITextComponent label, Button.IPressable onPress) {
        super(x, y, w, h, label, onPress);
        this.theme = theme;
    }

    @Override
    public void renderButton(MatrixStack m, int mouseX, int mouseY, float partialTicks) {
        boolean hovered = this.active && mouseX >= this.x && mouseY >= this.y
                && mouseX < this.x + this.width && mouseY < this.y + this.height;
        int bg = !this.active ? this.theme.buttonDisabled : (hovered || this.selected ? this.theme.buttonHover : this.theme.button);
        AbstractGui.fill(m, this.x, this.y, this.x + this.width, this.y + this.height, bg);
        NpcTheme.frame(m, this.x, this.y, this.width, this.height, this.active ? this.theme.border : this.theme.borderDark);
        if (this.selected) {
            AbstractGui.fill(m, this.x + 2, this.y + this.height - 3, this.x + this.width - 2, this.y + this.height - 2, this.theme.accent);
        }
        FontRenderer font = Minecraft.getInstance().font;
        String text = this.getMessage().getString();
        int maxWidth = this.width - 8;
        if (font.width(text) > maxWidth) {
            while (text.length() > 1 && font.width(text + "…") > maxWidth) {
                text = text.substring(0, text.length() - 1);
            }
            text = text + "…";
        }
        int color = !this.active ? 0xFF7A7A7A : (hovered || this.selected ? 0xFFFFFFFF : this.theme.accent);
        font.draw(m, text, this.x + (this.width - font.width(text)) / 2F, this.y + (this.height - 8) / 2F, color);
    }
}
