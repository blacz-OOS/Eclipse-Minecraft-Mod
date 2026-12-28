package com.soldierskull.eclipse.client.gui;

import com.mojang.blaze3d.matrix.MatrixStack;

import net.minecraft.client.gui.AbstractGui;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.Slot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Desenho "estilo Minecraft" para as telas de container do mod: painel com relevo (luz em cima/esquerda, sombra
 * embaixo/direita) e slots 18x18 com a borda escura em cima/esquerda e branca embaixo/direita, como o vanilla.
 * Cada tema muda so as cores do painel.
 */
@OnlyIn(Dist.CLIENT)
public final class GuiStyle {

    /** Cores de um tema de painel. */
    public static final class Theme {
        public final int outline;
        public final int light;
        public final int shadow;
        public final int fill;
        public final int label;

        Theme(int outline, int light, int shadow, int fill, int label) {
            this.outline = outline;
            this.light = light;
            this.shadow = shadow;
            this.fill = fill;
            this.label = label;
        }
    }

    /** Roxo do Eclipse (destilaria e demais maquinas de alquimia). */
    public static final Theme ECLIPSE = new Theme(0xFF0E0A16, 0xFF8D6CC4, 0xFF3A2A58, 0xFF2A2038, 0xFFD8C8FF);
    /** Cinza escuro dos Caçadores (bolsa do caçador). */
    public static final Theme HUNTER = new Theme(0xFF000000, 0xFF707070, 0xFF2A2A2A, 0xFF202020, 0xFFE0E0E0);

    public static final int SLOT_FILL = 0xFF8B8B8B;
    private static final int SLOT_DARK = 0xFF373737;
    private static final int SLOT_LIGHT = 0xFFFFFFFF;

    private GuiStyle() {
    }

    public static void panel(MatrixStack ms, int x, int y, int w, int h, Theme t) {
        AbstractGui.fill(ms, x, y, x + w, y + h, t.outline);
        AbstractGui.fill(ms, x + 1, y + 1, x + w - 1, y + h - 1, t.light);
        AbstractGui.fill(ms, x + w - 3, y + 2, x + w - 1, y + h - 1, t.shadow);
        AbstractGui.fill(ms, x + 2, y + h - 3, x + w - 1, y + h - 1, t.shadow);
        AbstractGui.fill(ms, x + 3, y + 3, x + w - 3, y + h - 3, t.fill);
    }

    /** Um slot 18x18 com o canto superior esquerdo em (x, y) - o item fica em (x + 1, y + 1). */
    public static void slot(MatrixStack ms, int x, int y, int fill) {
        AbstractGui.fill(ms, x, y, x + 18, y + 18, SLOT_LIGHT);
        AbstractGui.fill(ms, x, y, x + 17, y + 17, SLOT_DARK);
        AbstractGui.fill(ms, x + 1, y + 1, x + 17, y + 17, fill);
    }

    /** Desenha o fundo de todos os slots do container (maquina + inventario + hotbar). */
    public static void slots(MatrixStack ms, int originX, int originY, Container menu) {
        for (Slot slot : menu.slots) {
            slot(ms, originX + slot.x - 1, originY + slot.y - 1, SLOT_FILL);
        }
    }
}
