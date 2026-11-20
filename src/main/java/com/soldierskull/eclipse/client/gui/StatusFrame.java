package com.soldierskull.eclipse.client.gui;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.soldierskull.eclipse.client.ClientStatsCache;
import com.soldierskull.eclipse.player.faction.FactionProgression;
import com.soldierskull.eclipse.player.faction.FactionType;
import com.soldierskull.eclipse.player.race.RaceProgression;
import com.soldierskull.eclipse.player.race.RaceType;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Janela compartilhada pela tela de status e pela árvore de habilidades: mesmo tamanho, mesmo
 * cabeçalho (título + resumo do personagem) e o seletor "Status | Habilidades" no canto, para
 * alternar entre as duas telas sem mudar de lugar. O tema (cor) segue a raça/facção do jogador.
 */
@OnlyIn(Dist.CLIENT)
final class StatusFrame {

    static final int HEADER_H = 36;
    static final int PAD = 6;
    private static final int MAX_W = 340;
    private static final int MAX_H = 210;
    private static final int TOGGLE_W = 66;
    private static final int TOGGLE_H = 16;

    int left;
    int top;
    int w;
    int h;

    void layout(int screenW, int screenH) {
        this.w = Math.min(MAX_W, screenW - 10);
        this.h = Math.min(MAX_H, screenH - 10);
        this.left = (screenW - this.w) / 2;
        this.top = (screenH - this.h) / 2;
    }

    /** Y onde começa a linha de abas/controles, logo abaixo do cabeçalho. */
    int bodyTop() {
        return this.top + HEADER_H + PAD;
    }

    /** Y onde começa a área de conteúdo, abaixo da linha de abas (altura 16 + folga). */
    int contentTop() {
        return bodyTop() + 16 + 5;
    }

    int contentHeight() {
        return this.top + this.h - PAD - contentTop();
    }

    void drawWindow(MatrixStack m, NpcTheme theme, FontRenderer font, String title) {
        theme.drawWindow(m, this.left, this.top, this.w, this.h, HEADER_H);
        font.draw(m, "§l" + title, this.left + 30, this.top + 8, theme.accent);
        String subtitle = subtitle();
        int max = this.w - 36;
        if (font.width(subtitle) > max) {
            subtitle = font.plainSubstrByWidth(subtitle, max - font.width("…")) + "…";
        }
        font.draw(m, subtitle, this.left + 30, this.top + 22, theme.dim);
    }

    /** Os dois botões do seletor (Status à esquerda, Habilidades à direita), alinhados ao canto do cabeçalho. */
    ThemedButton[] toggle(NpcTheme theme, boolean skillsOpen, Runnable openStatus, Runnable openSkills) {
        int right = this.left + this.w - PAD;
        int y = this.top + 7;
        ThemedButton status = new ThemedButton(theme, right - 2 * TOGGLE_W - 2, y, TOGGLE_W, TOGGLE_H,
                new TranslationTextComponent("gui.eclipse.stats.toggle.status"), b -> openStatus.run());
        ThemedButton skills = new ThemedButton(theme, right - TOGGLE_W, y, TOGGLE_W, TOGGLE_H,
                new TranslationTextComponent("gui.eclipse.stats.tab.skills"), b -> openSkills.run());
        status.selected = !skillsOpen;
        skills.selected = skillsOpen;
        status.active = skillsOpen;
        skills.active = !skillsOpen;
        return new ThemedButton[] {status, skills};
    }

    static NpcTheme currentTheme() {
        return NpcTheme.ofPlayer(ClientStatsCache.getRace(), ClientStatsCache.getFaction());
    }

    static ITextComponent rankOf(boolean race) {
        return race ? RaceProgression.getRank(ClientStatsCache.getRace(), ClientStatsCache.racialLevel)
                : FactionProgression.getRank(ClientStatsCache.getFaction(), ClientStatsCache.factionLevel);
    }

    /** "Nível: 8 · Vampiro (Duque) · Caçadores (Mestre)". */
    static String subtitle() {
        StringBuilder sb = new StringBuilder();
        sb.append(new TranslationTextComponent("gui.eclipse.stat.level", ClientStatsCache.level).getString()).append("  ·  ");
        sb.append(ClientStatsCache.getRace().getDisplayName().getString());
        ITextComponent raceRank = rankOf(true);
        if (raceRank != null && ClientStatsCache.getRace() != RaceType.HUMAN) {
            sb.append(" (").append(raceRank.getString()).append(")");
        }
        sb.append("  ·  ").append(ClientStatsCache.getFaction().getDisplayName().getString());
        ITextComponent factionRank = rankOf(false);
        if (factionRank != null && ClientStatsCache.getFaction() != FactionType.NONE) {
            sb.append(" (").append(factionRank.getString()).append(")");
        }
        return sb.toString();
    }

    static Minecraft mc() {
        return Minecraft.getInstance();
    }
}
