package com.soldierskull.eclipse.client.book;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.soldierskull.eclipse.ritual.Ritual;
import com.soldierskull.eclipse.ritual.RitualRing;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.IReorderingProcessor;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Página do Livro de Rituais com o diagrama do círculo do ritual (anéis redondos de giz com glifos, anéis de
 * pedra do Altar da Lua ou a estrutura 9x9 do Altar do Abismo) e a legenda "gizes e medidas".
 */
@OnlyIn(Dist.CLIENT)
public final class RitualCirclePage implements CustomPage {

    private static final int INK = EclipseBookScreen.INK;
    private static final int LINE = 10;
    /** Lado máximo do diagrama: com a legenda (até 4 linhas) tudo cabe em PAGE_H. */
    private static final int MAX_DIAGRAM = 88;

    private final Ritual ritual;

    public RitualCirclePage(Ritual ritual) {
        this.ritual = ritual;
    }

    private static ResourceLocation glyph(RitualRing.Tone tone, int variant) {
        String name = tone == RitualRing.Tone.WHITE ? "ritual" : tone == RitualRing.Tone.PURPLE ? "lunar" : "blood";
        return new ResourceLocation("eclipse", "textures/block/" + name + "_glyph_" + variant + ".png");
    }

    private static String chalkName(RitualRing.Tone tone) {
        String key = tone == RitualRing.Tone.WHITE ? "block.eclipse.ritual_chalk"
                : tone == RitualRing.Tone.PURPLE ? "block.eclipse.lunar_chalk" : "block.eclipse.blood_chalk";
        return new TranslationTextComponent(key).getString();
    }

    private static int toneColor(RitualRing.Tone tone) {
        return tone == RitualRing.Tone.WHITE ? 0xFFF2EEE2 : tone == RitualRing.Tone.PURPLE ? 0xFFB262EC : 0xFFD01A1A;
    }

    /** 0 = giz (altar comum/sangue), 1 = anel de pedra (Altar da Lua), 2 = multibloco (Abismo). */
    private int style() {
        switch (this.ritual.getCategory()) {
            case LUNAR:
            case WEREWOLF:
                return 1;
            case ABYSSAL:
            case CULTIST:
            case ECLIPSE:
            case ENDGAME:
                return 2;
            default:
                return 0;
        }
    }

    @Override
    public void render(MatrixStack m, EclipseBookScreen screen, int x, int y, int mouseX, int mouseY, float partialTicks) {
        FontRenderer font = Minecraft.getInstance().font;
        int style = style();
        if (style == 2) {
            drawAbyssStructure(m, font, x, y);
            return;
        }
        if (style == 1 && !this.ritual.isCircleExempt()) {
            drawMoonStructure(m, font, x, y);
            return;
        }
        List<RitualRing.Tone> tones = new ArrayList<>();
        int maxRadius;
        boolean exempt = false;
        if (this.ritual.isCircleExempt()) {
            exempt = true;
            maxRadius = 3;
        } else if (this.ritual.isCumulativeRings()) {
            tones.addAll(RitualRing.tonesUpTo(this.ritual.getCircleSize()));
            maxRadius = this.ritual.getCircleSize().getRadius();
        } else {
            tones.add(RitualRing.outerTone(this.ritual.getCategory()));
            maxRadius = this.ritual.getCircleSize().getRadius();
        }

        int cells = 2 * maxRadius + 1;
        int cell = Math.max(5, Math.min(15, MAX_DIAGRAM / cells));
        int size = cells * cell;
        int dx0 = x + (EclipseBookScreen.PAGE_W - size) / 2;
        int dy0 = y + 3;
        AbstractGui.fill(m, dx0 - 3, dy0 - 3, dx0 + size + 3, dy0 + size + 3, 0xFF6B5A3A);
        AbstractGui.fill(m, dx0 - 2, dy0 - 2, dx0 + size + 2, dy0 + size + 2, style == 1 ? 0xFF2A2F3F : 0xFF3F5A2A);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        if (!exempt) {
            for (RitualRing.Tone tone : tones) {
                int radius = !this.ritual.isCumulativeRings() ? maxRadius : tone.getRadius();
                for (int[] offset : RitualRing.positions(radius)) {
                    int cx = dx0 + (offset[0] + maxRadius) * cell;
                    int cy = dy0 + (offset[1] + maxRadius) * cell;
                    if (style == 1) {
                        AbstractGui.fill(m, cx, cy, cx + cell, cy + cell, 0xFF15171F);
                        AbstractGui.fill(m, cx + 1, cy + 1, cx + cell - 1, cy + cell - 1, 0xFFB9C2D6);
                        AbstractGui.fill(m, cx + 1, cy + 1, cx + cell - 1, cy + 2, 0xFFE4EAF6);
                    } else {
                        int variant = Math.floorMod(offset[0] * 31 + offset[1] * 17 + radius, 8);
                        Minecraft.getInstance().getTextureManager().bind(glyph(tone, variant));
                        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                        AbstractGui.blit(m, cx, cy, cell, cell, 0.0F, 0.0F, 16, 16, 16, 16);
                    }
                }
            }
        }
        // altar no centro
        int c = dx0 + maxRadius * cell;
        int cy = dy0 + maxRadius * cell;
        int pad = Math.max(1, cell / 4);
        AbstractGui.fill(m, c + pad, cy + pad, c + cell - pad, cy + cell - pad, 0xFFE0B030);
        AbstractGui.fill(m, c + pad + 1, cy + pad + 1, c + cell - pad - 1, cy + cell - pad - 1, 0xFF8A2A1E);

        // legenda: gizes (ou pedras) e medidas
        int ly = dy0 + size + 8;
        String head = style == 1 ? "book.eclipse.ritual.stones" : "book.eclipse.ritual.chalks";
        font.draw(m, "§l" + new TranslationTextComponent(head).getString(), x, ly, INK);
        ly += LINE;
        if (exempt) {
            for (IReorderingProcessor line : font.split(new TranslationTextComponent("book.eclipse.ritual.step.no_circle"),
                    EclipseBookScreen.PAGE_W)) {
                font.draw(m, line, x, ly, INK);
                ly += LINE;
            }
            return;
        }
        for (RitualRing.Tone tone : tones) {
            int radius = !this.ritual.isCumulativeRings() ? maxRadius : tone.getRadius();
            int side = radius * 2 + 1;
            AbstractGui.fill(m, x, ly, x + 8, ly + 8, 0xFF1A0C08);
            AbstractGui.fill(m, x + 1, ly + 1, x + 7, ly + 7, style == 1 ? 0xFFB9C2D6 : toneColor(tone));
            String name = style == 1
                    ? new TranslationTextComponent("block.eclipse.moon_altar_stone").getString() : chalkName(tone);
            font.draw(m, side + "x" + side + "  " + name, x + 12, ly, INK);
            ly += LINE;
        }
    }

    /** Altar da Lua: circulo fixo 11x11 com 16 pilares espacados de 2 blocos. */
    private void drawMoonStructure(MatrixStack m, FontRenderer font, int x, int y) {
        int cells = 11;
        int cell = Math.max(5, Math.min(15, MAX_DIAGRAM / cells));
        int size = cells * cell;
        int dx0 = x + (EclipseBookScreen.PAGE_W - size) / 2;
        int dy0 = y + 3;
        AbstractGui.fill(m, dx0 - 3, dy0 - 3, dx0 + size + 3, dy0 + size + 3, 0xFF6B5A3A);
        AbstractGui.fill(m, dx0 - 2, dy0 - 2, dx0 + size + 2, dy0 + size + 2, 0xFF2A2F3F);
        for (int[] p : com.soldierskull.eclipse.ritual.altar.MoonAltarTileEntity.PILLARS) {
            int cx = dx0 + (p[0] + 5) * cell;
            int cy = dy0 + (p[1] + 5) * cell;
            AbstractGui.fill(m, cx, cy, cx + cell, cy + cell, 0xFF15171F);
            AbstractGui.fill(m, cx + 1, cy + 1, cx + cell - 1, cy + cell - 1, 0xFFB9C2D6);
            AbstractGui.fill(m, cx + 1, cy + 1, cx + cell - 1, cy + 2, 0xFFE4EAF6);
        }
        int c = dx0 + 5 * cell;
        int cy = dy0 + 5 * cell;
        int pad = Math.max(1, cell / 4);
        AbstractGui.fill(m, c + pad, cy + pad, c + cell - pad, cy + cell - pad, 0xFFE0B030);
        AbstractGui.fill(m, c + pad + 1, cy + pad + 1, c + cell - pad - 1, cy + cell - pad - 1, 0xFF8A2A1E);
        int ly = dy0 + size + 8;
        font.draw(m, "\u00a7l" + new TranslationTextComponent("book.eclipse.ritual.stones").getString(), x, ly, INK);
        ly += LINE;
        AbstractGui.fill(m, x, ly, x + 8, ly + 8, 0xFF1A0C08);
        AbstractGui.fill(m, x + 1, ly + 1, x + 7, ly + 7, 0xFFB9C2D6);
        for (IReorderingProcessor line : font.split(new TranslationTextComponent("book.eclipse.ritual.moon_legend",
                com.soldierskull.eclipse.ritual.altar.MoonAltarTileEntity.PILLARS.length,
                new TranslationTextComponent("block.eclipse.moon_altar_stone").getString()),
                EclipseBookScreen.PAGE_W - 12)) {
            font.draw(m, line, x + 12, ly, INK);
            ly += LINE;
        }
    }

    /** Altar do Abismo: multibloco 9x9 (fundação, 4 pilares de 3 com cristal no topo, 4 cristais nos eixos, 4 runas, cruz de giz, núcleo). */
    private void drawAbyssStructure(MatrixStack m, FontRenderer font, int x, int y) {
        int cell = 7;
        int size = 9 * cell;
        int dx0 = x + (EclipseBookScreen.PAGE_W - size) / 2;
        int dy0 = y + 3;
        AbstractGui.fill(m, dx0 - 3, dy0 - 3, dx0 + size + 3, dy0 + size + 3, 0xFF6B5A3A);
        for (int gx = -4; gx <= 4; gx++) {
            for (int gz = -4; gz <= 4; gz++) {
                int cx = dx0 + (gx + 4) * cell;
                int cy = dy0 + (gz + 4) * cell;
                int color = 0xFF3A3340; // fundação
                if (Math.abs(gx) == 3 && Math.abs(gz) == 3) {
                    color = 0xFF171219; // pilar
                } else if ((gx == 0 && Math.abs(gz) == 3) || (gz == 0 && Math.abs(gx) == 3)) {
                    color = 0xFF3FC7D8; // cristal carregado
                } else if (Math.abs(gx) == 2 && Math.abs(gz) == 2) {
                    color = 0xFF9A4AD6; // runa
                } else if ((gz == 0 && gx != 0 && Math.abs(gx) <= 2) || (gx == 0 && gz != 0 && Math.abs(gz) <= 2)) {
                    color = 0xFFEDE8D8; // giz ritualístico
                } else if (gx == 0 && gz == 0) {
                    color = 0xFFE0B030; // núcleo
                }
                AbstractGui.fill(m, cx, cy, cx + cell, cy + cell, 0xFF100C14);
                AbstractGui.fill(m, cx + 1, cy + 1, cx + cell - 1, cy + cell - 1, color);
            }
        }
        int ly = dy0 + size + 5;
        font.draw(m, "§l" + new TranslationTextComponent("book.eclipse.ritual.structure").getString(), x, ly, INK);
        ly += LINE;
        int[] colors = {0xFF3A3340, 0xFF171219, 0xFF3FC7D8, 0xFF9A4AD6, 0xFFEDE8D8, 0xFFE0B030};
        String[] keys = {"block.eclipse.abyssal_ruin_foundation", "block.eclipse.abyssal_pillar",
                "block.eclipse.charged_abyss_crystal", "block.eclipse.abyssal_rune", "block.eclipse.ritual_chalk",
                "block.eclipse.abyss_altar_core"};
        String[] counts = {"81x ", "12x ", "8x ", "4x ", "8x ", "1x "};
        int avail = EclipseBookScreen.PAGE_W - 12;
        for (int i = 0; i < colors.length; i++) {
            AbstractGui.fill(m, x, ly, x + 8, ly + 8, 0xFF100C14);
            AbstractGui.fill(m, x + 1, ly + 1, x + 7, ly + 7, colors[i]);
            String label = counts[i] + new TranslationTextComponent(keys[i]).getString();
            int w = font.width(label);
            float scale = w > avail ? Math.max(0.6F, (float) avail / w) : 1.0F;
            m.pushPose();
            m.translate(x + 12, ly + (1.0F - scale) * 4.0F, 0);
            m.scale(scale, scale, 1.0F);
            font.draw(m, label, 0, 0, INK);
            m.popPose();
            ly += LINE;
        }
    }
}
