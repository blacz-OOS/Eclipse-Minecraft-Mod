package com.soldierskull.eclipse.client.gui;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nonnull;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.soldierskull.eclipse.client.ClientStatsCache;
import com.soldierskull.eclipse.network.PacketAddStat;
import com.soldierskull.eclipse.network.PacketConvertEnergy;
import com.soldierskull.eclipse.network.PacketHandler;
import com.soldierskull.eclipse.network.PacketRequestStats;
import com.soldierskull.eclipse.player.faction.FactionProgression;
import com.soldierskull.eclipse.player.faction.FactionType;
import com.soldierskull.eclipse.player.race.RaceProgression;
import com.soldierskull.eclipse.player.race.RaceType;
import com.soldierskull.eclipse.player.stats.AffinityType;
import com.soldierskull.eclipse.player.stats.AttributeType;
import com.soldierskull.eclipse.player.stats.ReputationFaction;
import com.soldierskull.eclipse.player.stats.StatBalance;
import com.soldierskull.eclipse.quests.Quest;
import com.soldierskull.eclipse.quests.QuestObjective;
import com.soldierskull.eclipse.quests.QuestObjectiveType;
import com.soldierskull.eclipse.quests.QuestRegistry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IReorderingProcessor;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Tela de status do jogador, no mesmo modelo das telas de NPC: retrato do personagem à esquerda e
 * abas à direita - Atributos (nível, vida, energia, pontos), Linhagem (raça e facção, com patente e
 * nível), Missões (em andamento, com progresso) e Afinidades (afinidades e reputações). O botão
 * Habilidades abre a árvore de habilidades. O tema visual segue a raça (ou a facção, se humano).
 *
 * Tudo vem do {@link ClientStatsCache}, que o servidor atualiza por PacketSyncStats.
 */
@OnlyIn(Dist.CLIENT)
public class StatsScreen extends Screen {

    private static final int TAB_ATTRIBUTES = 0;
    private static final int TAB_LINEAGE = 1;
    private static final int TAB_QUESTS = 2;
    private static final int TAB_AFFINITIES = 3;

    private static final int PORTRAIT_W = 70;
    private static final int PAD = StatusFrame.PAD;
    private static final int ROW = 15;
    private static final int REFRESH_TICKS = 40;
    private static final int SCROLL_STEP = 12;

    private NpcTheme theme;
    private int tab = TAB_ATTRIBUTES;
    private int questPage = 0;
    private boolean needsRebuild = false;
    private boolean requested = false;
    private int refreshTimer = 0;

    private final StatusFrame frame = new StatusFrame();
    private int questScroll = 0;
    private int questContentH = 0;

    private int rx;
    private int rw;
    private int contentY;
    private int contentH;

    private final List<ThemedButton> plusButtons = new ArrayList<>();
    private ThemedButton convertButton;

    public StatsScreen() {
        super(new TranslationTextComponent("gui.eclipse.statstitle"));
        this.theme = currentTheme();
    }

    private static NpcTheme currentTheme() {
        return StatusFrame.currentTheme();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ---- layout e widgets --------------------------------------------------------

    private void computeLayout() {
        this.frame.layout(this.width, this.height);
        this.rx = this.frame.left + PAD + PORTRAIT_W + PAD;
        this.rw = this.frame.left + this.frame.w - PAD - this.rx;
        this.contentY = this.frame.contentTop();
        this.contentH = this.frame.contentHeight();
    }

    @Override
    protected void init() {
        super.init();
        if (!this.requested) {
            this.requested = true;
            PacketHandler.INSTANCE.sendToServer(new PacketRequestStats());
        }
        computeLayout();
        this.plusButtons.clear();
        this.convertButton = null;

        // seletor Status | Habilidades no cabeçalho
        for (ThemedButton button : this.frame.toggle(this.theme, false, () -> { }, () -> Minecraft.getInstance().setScreen(new SkillTreeScreen()))) {
            this.addButton(button);
        }

        // abas
        String[] keys = {"gui.eclipse.stats.tab.attributes", "gui.eclipse.stats.tab.lineage",
                "gui.eclipse.stats.tab.quests", "gui.eclipse.stats.tab.affinities"};
        int count = keys.length;
        int tabW = (this.rw - (count - 1) * 2) / count;
        int tabY = this.frame.bodyTop();
        for (int i = 0; i < keys.length; i++) {
            final int index = i;
            int bw = i == count - 1 ? this.rw - i * (tabW + 2) : tabW;
            ThemedButton button = new ThemedButton(this.theme, this.rx + i * (tabW + 2), tabY, bw, 16,
                    new TranslationTextComponent(keys[i]), b -> {
                        this.tab = index;
                        this.questScroll = 0;
                        this.needsRebuild = true;
                    });
            button.selected = this.tab == i;
            this.addButton(button);
        }

        if (this.tab == TAB_ATTRIBUTES) {
            initAttributes();
        } else if (this.tab == TAB_QUESTS) {
            initQuests();
        }
    }

    private int leftPanelW() {
        return (this.rw - 6) * 52 / 100;
    }

    private void initAttributes() {
        int pw = leftPanelW();
        // coluna de atributos (painel direito)
        int bx = this.rx + pw + 6;
        int bw = this.rw - pw - 6;
        AttributeType[] types = AttributeType.values();
        for (int i = 0; i < types.length; i++) {
            final AttributeType type = types[i];
            int y = this.contentY + 6 + (i + 1) * ROW - 2;
            ThemedButton plus = new ThemedButton(this.theme, bx + bw - 6 - 14, y, 14, 12, new StringTextComponent("+"),
                    b -> PacketHandler.INSTANCE.sendToServer(new PacketAddStat(type)));
            this.plusButtons.add(plus);
            this.addButton(plus);
        }
        // converter corrupção em energia (painel esquerdo); a nota explicativa fica logo abaixo
        this.convertButton = new ThemedButton(this.theme, this.rx + 6, this.contentY + 6 + 4 * ROW + 2, pw - 12, 14,
                new TranslationTextComponent("gui.eclipse.stats.convert"),
                b -> PacketHandler.INSTANCE.sendToServer(new PacketConvertEnergy()));
        this.addButton(this.convertButton);
    }

    private void initQuests() {
        int pages = questIds().size();
        this.questPage = Math.max(0, Math.min(this.questPage, Math.max(0, pages - 1)));
        ThemedButton prev = new ThemedButton(this.theme, this.rx, this.contentY, 20, 14, new StringTextComponent("<"), b -> {
            this.questPage = Math.max(0, this.questPage - 1);
            this.questScroll = 0;
            this.needsRebuild = true;
        });
        ThemedButton next = new ThemedButton(this.theme, this.rx + this.rw - 20, this.contentY, 20, 14, new StringTextComponent(">"), b -> {
            this.questPage = Math.min(questIds().size() - 1, this.questPage + 1);
            this.questScroll = 0;
            this.needsRebuild = true;
        });
        prev.active = this.questPage > 0;
        next.active = this.questPage < pages - 1;
        this.addButton(prev);
        this.addButton(next);
    }

    /** Missões em andamento que o cliente conhece (só as registradas), na ordem do registro. */
    private static List<String> questIds() {
        List<String> ids = new ArrayList<>();
        for (Quest quest : QuestRegistry.getAll()) {
            if (ClientStatsCache.activeQuests.containsKey(quest.getId())) {
                ids.add(quest.getId());
            }
        }
        return ids;
    }

    @Override
    public void tick() {
        super.tick();
        boolean hasPoints = ClientStatsCache.points > 0;
        for (ThemedButton plus : this.plusButtons) {
            plus.active = hasPoints;
        }
        if (this.convertButton != null) {
            this.convertButton.active = ClientStatsCache.corruption >= StatBalance.CORRUPTION_TO_COMMON_COST;
        }
        if (this.tab == TAB_QUESTS && ++this.refreshTimer >= REFRESH_TICKS) {
            this.refreshTimer = 0;
            PacketHandler.INSTANCE.sendToServer(new PacketRequestStats());
        }
        if (currentTheme() != this.theme) {
            this.theme = currentTheme();
            this.needsRebuild = true;
        }
    }

    // ---- desenho -----------------------------------------------------------------

    @Override
    public void render(@Nonnull MatrixStack m, int mouseX, int mouseY, float partialTicks) {
        if (this.needsRebuild) {
            this.needsRebuild = false;
            this.init(Minecraft.getInstance(), this.width, this.height);
        }
        this.renderBackground(m);
        this.frame.drawWindow(m, this.theme, this.font, this.title.getString());

        PlayerEntity player = this.minecraft.player;
        PortraitPanel.draw(m, this.font, this.theme, this.frame.left + PAD, this.frame.top + StatusFrame.HEADER_H + PAD, PORTRAIT_W,
                this.frame.h - StatusFrame.HEADER_H - 2 * PAD, player,
                player == null ? StringTextComponent.EMPTY : player.getName(), mouseX, mouseY);

        switch (this.tab) {
            case TAB_ATTRIBUTES:
                renderAttributes(m);
                break;
            case TAB_LINEAGE:
                renderLineage(m);
                break;
            case TAB_QUESTS:
                renderQuests(m);
                break;
            default:
                renderAffinities(m);
        }

        super.render(m, mouseX, mouseY, partialTicks);
    }

    private static ITextComponent rankOf(boolean race) {
        return StatusFrame.rankOf(race);
    }

    private void renderAttributes(MatrixStack m) {
        int pw = leftPanelW();
        this.theme.drawPanel(m, this.rx, this.contentY, pw, this.contentH);
        int bx = this.rx + pw + 6;
        int bw = this.rw - pw - 6;
        this.theme.drawPanel(m, bx, this.contentY, bw, this.contentH);

        int x = this.rx + 6;
        int w = pw - 12;
        int y = this.contentY + 6;
        String[] labels = {t("gui.eclipse.stats.xp"), t("gui.eclipse.stat.hp"), t("gui.eclipse.stat.common_energy"),
                t("gui.eclipse.stat.corruption")};
        int lw = 0;
        for (String label : labels) {
            lw = Math.max(lw, this.font.width(label));
        }
        lw += 5;
        int xpPercent = ClientStatsCache.maxXp > 0 ? (ClientStatsCache.currentXp * 100 / ClientStatsCache.maxXp) : 0;
        barRow(m, x, y, w, lw, t("gui.eclipse.stats.xp"), ClientStatsCache.currentXp, ClientStatsCache.maxXp, xpPercent + "%");
        y += ROW;
        PlayerEntity player = this.minecraft.player;
        int hp = player != null ? Math.round(player.getHealth()) : 0;
        int maxHp = player != null ? Math.round(player.getMaxHealth()) : 0;
        barRow(m, x, y, w, lw, t("gui.eclipse.stat.hp"), hp, maxHp, hp + "/" + maxHp);
        y += ROW;
        barRow(m, x, y, w, lw, t("gui.eclipse.stat.common_energy"), ClientStatsCache.commonEnergy, ClientStatsCache.commonEnergyMax,
                ClientStatsCache.commonEnergy + "/" + ClientStatsCache.commonEnergyMax);
        y += ROW;
        barRow(m, x, y, w, lw, t("gui.eclipse.stat.corruption"), ClientStatsCache.corruption, ClientStatsCache.corruptionMax,
                ClientStatsCache.corruption + "/" + ClientStatsCache.corruptionMax);
        y += ROW;

        // nota da conversão, logo abaixo do botão (que fica em y + 2 .. y + 16)
        drawWrapped(m, t("gui.eclipse.stats.convert_note", StatBalance.CORRUPTION_TO_COMMON_COST,
                StatBalance.CORRUPTION_TO_COMMON_MAX_GAIN), x, y + 20, w, this.theme.dim, this.contentY + this.contentH - 3);

        // coluna de atributos
        int ax = bx + 6;
        int ay = this.contentY + 6;
        this.font.draw(m, t("gui.eclipse.stats.attributes"), ax, ay + 1, this.theme.dim);
        AttributeType[] types = AttributeType.values();
        for (int i = 0; i < types.length; i++) {
            int rowY = ay + (i + 1) * ROW;
            this.font.draw(m, t("gui.eclipse.stat." + types[i].name().toLowerCase()), ax, rowY + 1, this.theme.text);
            String value = String.valueOf(ClientStatsCache.getAttribute(types[i]));
            this.font.draw(m, value, bx + bw - 6 - 14 - 6 - this.font.width(value), rowY + 1, this.theme.accent);
        }
        int pointsY = ay + (types.length + 1) * ROW + 4;
        this.font.draw(m, t("gui.eclipse.stat.points", ClientStatsCache.points), ax, pointsY, 0xFFFFD34D);
    }

    private void renderLineage(MatrixStack m) {
        int half = (this.contentH - 6) / 2;
        // Raça
        RaceType race = ClientStatsCache.getRace();
        this.theme.drawPanel(m, this.rx, this.contentY, this.rw, half);
        int x = this.rx + 8;
        int w = this.rw - 16;
        int y = this.contentY + 5;
        this.font.draw(m, "§l" + t("gui.eclipse.stat.race", race.getDisplayName().getString()), x, y, this.theme.accent);
        y += 12;
        if (race == RaceType.HUMAN) {
            drawWrapped(m, t("gui.eclipse.stats.human_hint"), x, y, w, this.theme.dim, this.contentY + half - 4);
        } else {
            ITextComponent rank = rankOf(true);
            lineRow(m, x, y, t("gui.eclipse.stats.rank"), rank == null ? "-" : rank.getString());
            y += 11;
            lineRow(m, x, y, t("gui.eclipse.stats.racial_level"), ClientStatsCache.racialLevel + " / " + RaceProgression.MAX_RACIAL_LEVEL);
            y += 11;
            xpRow(m, x, y, w, ClientStatsCache.racialLevel >= RaceProgression.MAX_RACIAL_LEVEL,
                    ClientStatsCache.racialXp, ClientStatsCache.racialMaxXp);
            y += 11;
            lineRow(m, x, y, t("gui.eclipse.stats.skill_points"), String.valueOf(ClientStatsCache.skillPoints));
        }

        // Facção
        FactionType faction = ClientStatsCache.getFaction();
        int fy0 = this.contentY + half + 6;
        int fh = this.contentH - half - 6;
        this.theme.drawPanel(m, this.rx, fy0, this.rw, fh);
        y = fy0 + 5;
        this.font.draw(m, "§l" + t("gui.eclipse.stat.faction", faction.getDisplayName().getString()), x, y, this.theme.accent);
        y += 12;
        if (faction == FactionType.NONE) {
            drawWrapped(m, t("gui.eclipse.stats.no_faction_hint"), x, y, w, this.theme.dim, fy0 + fh - 4);
        } else {
            ITextComponent rank = rankOf(false);
            lineRow(m, x, y, t("gui.eclipse.stats.rank"), rank == null ? "-" : rank.getString());
            y += 11;
            lineRow(m, x, y, t("gui.eclipse.stats.faction_level"), ClientStatsCache.factionLevel + " / " + FactionProgression.MAX_FACTION_LEVEL);
            y += 11;
            xpRow(m, x, y, w, ClientStatsCache.factionLevel >= FactionProgression.MAX_FACTION_LEVEL,
                    ClientStatsCache.factionXp, ClientStatsCache.factionMaxXp);
            y += 11;
            lineRow(m, x, y, t("gui.eclipse.stats.faction_skill_points"), String.valueOf(ClientStatsCache.factionSkillPoints));
        }
    }

    private void renderQuests(MatrixStack m) {
        List<String> ids = questIds();
        String counter = ids.isEmpty() ? t("gui.eclipse.stats.quests_none_short") : t("gui.eclipse.stats.quests_counter", this.questPage + 1, ids.size());
        this.font.draw(m, counter, this.rx + (this.rw - this.font.width(counter)) / 2F, this.contentY + 3, this.theme.dim);

        int cardTop = this.contentY + 18;
        int cardH = this.contentH - 18;
        this.theme.drawPanel(m, this.rx, cardTop, this.rw, cardH);
        int x = this.rx + 8;
        int w = this.rw - 20;

        int maxScroll = Math.max(0, this.questContentH - (cardH - 8));
        this.questScroll = Math.max(0, Math.min(this.questScroll, maxScroll));

        // o conteúdo é cortado pela caixa do cartão e rola com a roda do mouse
        beginClip(this.rx + 1, cardTop + 1, this.rw - 2, cardH - 2);
        int y0 = cardTop + 5 - this.questScroll;
        int end = drawQuestCard(m, ids, x, y0, w);
        endClip();
        this.questContentH = end - y0;

        if (maxScroll > 0) {
            int trackX = this.rx + this.rw - 6;
            int trackH = cardH - 8;
            net.minecraft.client.gui.AbstractGui.fill(m, trackX, cardTop + 4, trackX + 2, cardTop + 4 + trackH, this.theme.barBg);
            int thumbH = Math.max(10, trackH * trackH / (trackH + maxScroll));
            int thumbY = cardTop + 4 + (trackH - thumbH) * this.questScroll / maxScroll;
            net.minecraft.client.gui.AbstractGui.fill(m, trackX, thumbY, trackX + 2, thumbY + thumbH, this.theme.accent);
        }
    }

    /** Desenha o conteúdo do cartão da missão a partir de y e devolve o y final (sem cortar nada). */
    private int drawQuestCard(MatrixStack m, List<String> ids, int x, int y, int w) {
        int noLimit = Integer.MAX_VALUE;
        if (ids.isEmpty()) {
            y = drawWrapped(m, t("book.eclipse.quest.none_active"), x, y, w, this.theme.text, noLimit);
            if (ClientStatsCache.getRace() == RaceType.WEREWOLF) {
                return drawWrapped(m, t("book.eclipse.quest.hint_werewolf"), x, y + 4, w, this.theme.dim, noLimit);
            }
            return drawWrapped(m, t("gui.eclipse.stats.quests_hint"), x, y + 4, w, this.theme.dim, noLimit);
        }
        Quest quest = QuestRegistry.get(ids.get(this.questPage));
        int[] progress = ClientStatsCache.activeQuests.get(ids.get(this.questPage));
        if (quest == null || progress == null) {
            return y;
        }

        List<QuestObjective> objectives = quest.getObjectives();
        boolean allDone = true;
        int[] shown = new int[objectives.size()];
        for (int i = 0; i < shown.length; i++) {
            QuestObjective objective = objectives.get(i);
            int required = Math.max(1, objective.getRequiredAmount());
            int value = objective.getType() == QuestObjectiveType.COLLECT_ITEM
                    ? countInInventory(objective.getTargetId())
                    : (i < progress.length ? progress[i] : 0);
            shown[i] = Math.min(value, required);
            allDone &= shown[i] >= required;
        }

        this.font.draw(m, "§l" + t(quest.getDisplayNameKey()), x, y, this.theme.accent);
        y += 11;
        String state = allDone ? t("gui.eclipse.stats.quest_ready") : t("gui.eclipse.stats.quest_active");
        if (quest.isRepeatable()) {
            state += " · " + t("gui.eclipse.npc.quest.repeatable");
        }
        y = drawWrapped(m, state, x, y, w, allDone ? 0xFF6EE06E : 0xFFE8B040, noLimit) + 3;
        y = drawWrapped(m, t(quest.getDescriptionKey()), x, y, w, this.theme.text, noLimit) + 4;

        this.font.draw(m, "§n" + t("gui.eclipse.npc.quest.objectives"), x, y, this.theme.accent);
        y += 11;
        for (int i = 0; i < objectives.size(); i++) {
            QuestObjective objective = objectives.get(i);
            int required = Math.max(1, objective.getRequiredAmount());
            String line = "- " + t(objective.getDescriptionKey()) + " (" + shown[i] + "/" + required + ")";
            y = drawWrapped(m, line, x, y, w, shown[i] >= required ? 0xFF6EE06E : this.theme.text, noLimit);
        }
        y += 4;
        String reward = NpcDialogueScreen.rewardText(quest.getReward());
        if (!reward.isEmpty()) {
            this.font.draw(m, "§n" + t("gui.eclipse.npc.quest.rewards"), x, y, this.theme.accent);
            y += 11;
            y = drawWrapped(m, reward, x, y, w, this.theme.text, noLimit);
        }
        return y;
    }

    /** Liga o corte (scissor) da região, em coordenadas da tela do jogo. */
    private void beginClip(int x, int y, int w, int h) {
        double scale = this.minecraft.getWindow().getGuiScale();
        RenderSystem.enableScissor((int) (x * scale), (int) (this.minecraft.getWindow().getHeight() - (y + h) * scale),
                (int) (w * scale), (int) (h * scale));
    }

    private void endClip() {
        RenderSystem.disableScissor();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (this.tab == TAB_QUESTS) {
            this.questScroll -= (int) (delta * SCROLL_STEP);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    private void renderAffinities(MatrixStack m) {
        int pw = (this.rw - 6) / 2;
        // Afinidades
        this.theme.drawPanel(m, this.rx, this.contentY, pw, this.contentH);
        int x = this.rx + 6;
        int w = pw - 12;
        int y = this.contentY + 6;
        this.font.draw(m, t("gui.eclipse.header.affinities"), x, y + 1, this.theme.dim);
        y += ROW;
        for (AffinityType type : AffinityType.values()) {
            barRow(m, x, y, w, 60, type.getDisplayName().getString(), ClientStatsCache.getAffinity(type), 100,
                    ClientStatsCache.getAffinity(type) + "%");
            y += ROW;
        }
        y += 4;
        drawWrapped(m, t("gui.eclipse.stats.affinity_hint"), x, y, w, this.theme.dim, this.contentY + this.contentH - 4);

        // Reputações
        int bx = this.rx + pw + 6;
        int bw = this.rw - pw - 6;
        this.theme.drawPanel(m, bx, this.contentY, bw, this.contentH);
        x = bx + 6;
        w = bw - 12;
        y = this.contentY + 6;
        this.font.draw(m, t("gui.eclipse.header.reputations"), x, y + 1, this.theme.dim);
        y += ROW;
        for (ReputationFaction faction : ReputationFaction.values()) {
            barRow(m, x, y, w, 60, faction.getDisplayName().getString(), ClientStatsCache.getReputation(faction), 100,
                    ClientStatsCache.getReputation(faction) + "%");
            y += ROW;
        }
    }

    // ---- helpers de desenho --------------------------------------------------------

    private void barRow(MatrixStack m, int x, int y, int w, int labelW, String label, int value, int max, String valueText) {
        this.font.draw(m, label, x, y + 1, this.theme.text);
        int valueW = this.font.width(valueText);
        int barW = Math.max(20, w - labelW - valueW - 8);
        this.theme.drawBar(m, x + labelW, y, barW, 9, value, max);
        this.font.draw(m, valueText, x + labelW + barW + 4, y + 1, this.theme.dim);
    }

    private void lineRow(MatrixStack m, int x, int y, String label, String value) {
        this.font.draw(m, label, x, y, this.theme.dim);
        this.font.draw(m, value, x + 140, y, this.theme.text);
    }

    private void xpRow(MatrixStack m, int x, int y, int w, boolean maxed, int xp, int maxXp) {
        this.font.draw(m, t("gui.eclipse.stats.xp"), x, y, this.theme.dim);
        String text = maxed ? t("gui.eclipse.stats.max_level") : xp + "/" + maxXp;
        int textW = this.font.width(text);
        int barX = x + 140;
        int barW = Math.max(20, w - 140 - textW - 8);
        this.theme.drawBar(m, barX, y - 1, barW, 9, maxed ? 1 : xp, maxed ? 1 : maxXp);
        this.font.draw(m, text, barX + barW + 4, y, this.theme.text);
    }

    private int drawWrapped(MatrixStack m, String text, int x, int y, int width, int color, int maxY) {
        for (IReorderingProcessor line : this.font.split(new StringTextComponent(text), width)) {
            if (y + 9 > maxY) {
                break;
            }
            this.font.draw(m, line, x, y, color);
            y += 10;
        }
        return y;
    }

    private int countInInventory(String itemId) {
        PlayerEntity player = this.minecraft.player;
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(itemId));
        if (player == null || item == null) {
            return 0;
        }
        int total = 0;
        for (ItemStack stack : player.inventory.items) {
            if (stack.getItem() == item) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private static String t(String key, Object... args) {
        return new TranslationTextComponent(key, args).getString();
    }
}
