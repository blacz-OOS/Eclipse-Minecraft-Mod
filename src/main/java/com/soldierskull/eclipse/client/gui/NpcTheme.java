package com.soldierskull.eclipse.client.gui;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.soldierskull.eclipse.entity.npc.cultist.CultistDialogue;
import com.soldierskull.eclipse.entity.npc.hunter.HunterDialogue;
import com.soldierskull.eclipse.entity.npc.vampire.VampireDukeDialogue;
import com.soldierskull.eclipse.player.faction.FactionType;
import com.soldierskull.eclipse.player.race.RaceType;

import net.minecraft.client.gui.AbstractGui;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Visual de cada tela de conversa (cores + enfeites), desenhado só com retângulos - sem texturas.
 * Vampiro: carmesim com gotas de sangue. Caçador: couro e latão com rebites. Cultista: violeta
 * do Abismo com brilho interno. Lobisomem (NPC aposentado): azul-lua.
 */
@OnlyIn(Dist.CLIENT)
public enum NpcTheme {

    VAMPIRE(Kind.VAMPIRE,
            0xF0150507, 0xF0260B10, 0xFF9B1C2E, 0xFF3A0A12, 0xFFE9C9CF, 0xFFE6E0E0, 0xFF9A8A8E,
            0xFF3A1018, 0xFF5E1A28, 0xFF1E0C10, 0xFFB3202F, 0xFF4A1018, 0xFF5A0F1C, 0xFF1D070B),
    HUNTER(Kind.HUNTER,
            0xF01A1610, 0xF02B2418, 0xFF9C8650, 0xFF3A2F1A, 0xFFE2CE9A, 0xFFE8E2D2, 0xFF9A9482,
            0xFF3E3524, 0xFF5A4C32, 0xFF221C12, 0xFF6F9450, 0xFF3A3220, 0xFF4A3D24, 0xFF1E190F),
    CULTIST(Kind.CULTIST,
            0xF0100718, 0xF01B0F2C, 0xFF8040D0, 0xFF2A1248, 0xFFC7A0FF, 0xFFE6E0F0, 0xFF9488A8,
            0xFF2B1747, 0xFF45246E, 0xFF170C28, 0xFF8E50E0, 0xFF2A1646, 0xFF341A58, 0xFF12081F),
    WEREWOLF(Kind.WEREWOLF,
            0xF0101319, 0xF01A202B, 0xFF6E86AE, 0xFF222B3C, 0xFFC4D4F0, 0xFFE2E6EE, 0xFF8E98A8,
            0xFF273245, 0xFF3A4C6B, 0xFF151A24, 0xFF6F94D0, 0xFF222C3E, 0xFF2D3A52, 0xFF0E1218),
    HUMAN(Kind.HUMAN,
            0xF0131418, 0xF01D1F26, 0xFF9A9FB0, 0xFF2E3038, 0xFFE8DDB0, 0xFFE6E6E8, 0xFF9496A0,
            0xFF2C2F3A, 0xFF454A5C, 0xFF171920, 0xFFD4B24C, 0xFF2A2C36, 0xFF2E313C, 0xFF16181E);

    /** Identifica o estilo de enfeite de cada tema. */
    private enum Kind { VAMPIRE, HUNTER, CULTIST, WEREWOLF, HUMAN }

    private final Kind key;
    public final int bg;
    public final int panel;
    public final int border;
    public final int borderDark;
    public final int accent;
    public final int text;
    public final int dim;
    public final int button;
    public final int buttonHover;
    public final int buttonDisabled;
    public final int bar;
    public final int barBg;
    public final int headerTop;
    public final int headerBottom;

    NpcTheme(Kind key, int bg, int panel, int border, int borderDark, int accent, int text, int dim,
             int button, int buttonHover, int buttonDisabled, int bar, int barBg, int headerTop, int headerBottom) {
        this.key = key;
        this.bg = bg;
        this.panel = panel;
        this.border = border;
        this.borderDark = borderDark;
        this.accent = accent;
        this.text = text;
        this.dim = dim;
        this.button = button;
        this.buttonHover = buttonHover;
        this.buttonDisabled = buttonDisabled;
        this.bar = bar;
        this.barBg = barBg;
        this.headerTop = headerTop;
        this.headerBottom = headerBottom;
    }

    public static NpcTheme of(String npcId) {
        if (VampireDukeDialogue.NPC_ID.equals(npcId)) {
            return VAMPIRE;
        }
        if (HunterDialogue.NPC_ID.equals(npcId)) {
            return HUNTER;
        }
        if (CultistDialogue.NPC_ID.equals(npcId)) {
            return CULTIST;
        }
        return WEREWOLF;
    }

    /** Tema da tela de status: a raça sobrenatural manda; se for humano, vale a facção; senão, o tema neutro. */
    public static NpcTheme ofPlayer(RaceType race, FactionType faction) {
        if (race == RaceType.VAMPIRE) {
            return VAMPIRE;
        }
        if (race == RaceType.WEREWOLF) {
            return WEREWOLF;
        }
        if (faction == FactionType.HUNTERS) {
            return HUNTER;
        }
        if (faction == FactionType.CULTISTS) {
            return CULTIST;
        }
        return HUMAN;
    }

    // ---- desenho ------------------------------------------------------------------

    /** Moldura da janela inteira + faixa do cabeçalho com o emblema do NPC. */
    public void drawWindow(MatrixStack m, int x, int y, int w, int h, int headerH) {
        AbstractGui.fill(m, x, y, x + w, y + h, this.bg);
        // brilho interno (cultista/lobisomem) ou sombra (demais): 3 faixas semitransparentes
        for (int i = 0; i < 3; i++) {
            int a = (this.key == Kind.CULTIST || this.key == Kind.WEREWOLF) ? (0x30 >> i) : (0x20 >> i);
            int c = (a << 24) | (this.border & 0x00FFFFFF);
            frame(m, x + 2 + i, y + 2 + i, w - 4 - 2 * i, h - 4 - 2 * i, c);
        }
        frame(m, x, y, w, h, this.border);
        frame(m, x + 1, y + 1, w - 2, h - 2, this.borderDark);

        verticalGradient(m, x + 2, y + 2, x + w - 2, y + headerH, this.headerTop, this.headerBottom);
        AbstractGui.fill(m, x + 2, y + headerH, x + w - 2, y + headerH + 1, this.border);

        drawCornerOrnaments(m, x, y, w, h, headerH);
        drawEmblem(m, x + 16, y + headerH / 2 + 1);
    }

    /** Painel rebaixado (caixa de conversa, retrato, cartão de missão). */
    public void drawPanel(MatrixStack m, int x, int y, int w, int h) {
        AbstractGui.fill(m, x, y, x + w, y + h, this.panel);
        frame(m, x, y, w, h, this.borderDark);
        AbstractGui.fill(m, x + 1, y + 1, x + w - 1, y + 2, 0x30000000);
    }

    public void drawBar(MatrixStack m, int x, int y, int w, int h, int value, int max) {
        AbstractGui.fill(m, x, y, x + w, y + h, this.barBg);
        int filled = max > 0 ? Math.round((w - 2) * Math.min(1F, Math.max(0, value) / (float) max)) : 0;
        if (filled > 0) {
            AbstractGui.fill(m, x + 1, y + 1, x + 1 + filled, y + h - 1, this.bar);
            AbstractGui.fill(m, x + 1, y + 1, x + 1 + filled, y + 2, 0x40FFFFFF);
        }
        frame(m, x, y, w, h, this.border);
    }

    public static void frame(MatrixStack m, int x, int y, int w, int h, int color) {
        AbstractGui.fill(m, x, y, x + w, y + 1, color);
        AbstractGui.fill(m, x, y + h - 1, x + w, y + h, color);
        AbstractGui.fill(m, x, y, x + 1, y + h, color);
        AbstractGui.fill(m, x + w - 1, y, x + w, y + h, color);
    }

    public static void verticalGradient(MatrixStack m, int x1, int y1, int x2, int y2, int top, int bottom) {
        int h = y2 - y1;
        if (h <= 0) {
            return;
        }
        int step = 2;
        for (int dy = 0; dy < h; dy += step) {
            float t = h <= 1 ? 0F : dy / (float) (h - 1);
            AbstractGui.fill(m, x1, y1 + dy, x2, Math.min(y2, y1 + dy + step), lerp(top, bottom, t));
        }
    }

    private static int lerp(int a, int b, float t) {
        int ca = 0;
        for (int shift = 24; shift >= 0; shift -= 8) {
            int va = (a >> shift) & 0xFF;
            int vb = (b >> shift) & 0xFF;
            ca |= (Math.round(va + (vb - va) * t) & 0xFF) << shift;
        }
        return ca;
    }

    private void drawCornerOrnaments(MatrixStack m, int x, int y, int w, int h, int headerH) {
        switch (this.key) {
            case VAMPIRE: {
                // gotas de sangue pingando da faixa do cabeçalho
                int[] offsets = {38, 71, 96, 140, 177, 214, 251, 288, 331};
                int[] lengths = {5, 9, 4, 7, 12, 5, 8, 4, 10};
                for (int i = 0; i < offsets.length; i++) {
                    int dx = x + 12 + offsets[i] * (w - 24) / 340;
                    AbstractGui.fill(m, dx, y + headerH + 1, dx + 2, y + headerH + 1 + lengths[i], 0xFFB3202F);
                    AbstractGui.fill(m, dx - 1, y + headerH + lengths[i], dx + 3, y + headerH + 2 + lengths[i], 0xFFB3202F);
                }
                break;
            }
            case HUNTER: {
                // rebites de latão nos cantos
                int[][] corners = {{x + 4, y + 4}, {x + w - 7, y + 4}, {x + 4, y + h - 7}, {x + w - 7, y + h - 7}};
                for (int[] c : corners) {
                    AbstractGui.fill(m, c[0], c[1], c[0] + 3, c[1] + 3, 0xFFC9B27C);
                    AbstractGui.fill(m, c[0] + 1, c[1] + 1, c[0] + 2, c[1] + 2, 0xFF5A4C32);
                }
                break;
            }
            case CULTIST: {
                // runas: pequenos losangos acesos nos cantos de baixo e no meio da base
                int[] xs = {x + 10, x + w / 2, x + w - 11};
                for (int cx : xs) {
                    AbstractGui.fill(m, cx, y + h - 10, cx + 1, y + h - 9, 0xFFB07CFF);
                    AbstractGui.fill(m, cx - 1, y + h - 9, cx + 2, y + h - 8, 0xFFB07CFF);
                    AbstractGui.fill(m, cx, y + h - 8, cx + 1, y + h - 7, 0xFFB07CFF);
                }
                break;
            }
            default: {
                int[][] corners = {{x + 4, y + 4}, {x + w - 8, y + 4}, {x + 4, y + h - 8}, {x + w - 8, y + h - 8}};
                for (int[] c : corners) {
                    AbstractGui.fill(m, c[0], c[1], c[0] + 4, c[1] + 1, 0xFF8EA6CE);
                    AbstractGui.fill(m, c[0], c[1], c[0] + 1, c[1] + 4, 0xFF8EA6CE);
                }
            }
        }
    }

    /** Emblema pixelado do NPC (gota, cruz, olho em triângulo, lua), centrado em (cx, cy). */
    private void drawEmblem(MatrixStack m, int cx, int cy) {
        switch (this.key) {
            case VAMPIRE: {
                int[] widths = {1, 3, 5, 7, 5, 3, 1};
                for (int i = 0; i < widths.length; i++) {
                    int half = widths[i] / 2;
                    AbstractGui.fill(m, cx - half, cy - 3 + i, cx + half + 1, cy - 2 + i, 0xFFD02A3C);
                }
                AbstractGui.fill(m, cx - 1, cy - 1, cx, cy, 0x80FFFFFF);
                break;
            }
            case HUNTER: {
                AbstractGui.fill(m, cx - 1, cy - 6, cx + 2, cy + 7, 0xFFC9B27C);
                AbstractGui.fill(m, cx - 5, cy - 2, cx + 6, cy + 1, 0xFFC9B27C);
                AbstractGui.fill(m, cx, cy - 5, cx + 1, cy + 6, 0xFF5A4C32);
                break;
            }
            case CULTIST: {
                for (int i = 0; i < 7; i++) {
                    int half = i;
                    AbstractGui.fill(m, cx - half, cy - 4 + i, cx + half + 1, cy - 3 + i, 0xFF9A5CF0);
                }
                AbstractGui.fill(m, cx - 1, cy, cx + 2, cy + 2, 0xFF12081F);
                AbstractGui.fill(m, cx, cy, cx + 1, cy + 1, 0xFFE0C8FF);
                break;
            }
            case HUMAN: {
                AbstractGui.fill(m, cx - 3, cy - 3, cx + 4, cy + 4, 0xFFE8C860);
                AbstractGui.fill(m, cx - 1, cy - 6, cx + 2, cy - 4, 0xFFE8C860);
                AbstractGui.fill(m, cx - 1, cy + 5, cx + 2, cy + 7, 0xFFE8C860);
                AbstractGui.fill(m, cx - 6, cy - 1, cx - 4, cy + 2, 0xFFE8C860);
                AbstractGui.fill(m, cx + 5, cy - 1, cx + 7, cy + 2, 0xFFE8C860);
                AbstractGui.fill(m, cx - 1, cy - 1, cx + 2, cy + 2, 0xFF7A5C10);
                break;
            }
            default: {
                for (int dy = -6; dy <= 6; dy++) {
                    for (int dx = -6; dx <= 6; dx++) {
                        boolean inMoon = dx * dx + dy * dy <= 36;
                        boolean inCut = (dx - 3) * (dx - 3) + (dy + 0) * (dy + 0) <= 30;
                        if (inMoon && !inCut) {
                            AbstractGui.fill(m, cx + dx, cy + dy, cx + dx + 1, cy + dy + 1, 0xFFD8E4FA);
                        }
                    }
                }
            }
        }
    }
}
