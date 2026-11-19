package com.soldierskull.eclipse.client.gui;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.soldierskull.eclipse.entity.npc.dialogue.NpcScreenData;
import com.soldierskull.eclipse.entity.npc.dialogue.NpcScreens;
import com.soldierskull.eclipse.network.PacketHandler;
import com.soldierskull.eclipse.network.PacketNpcAction;
import com.soldierskull.eclipse.player.stats.AffinityType;
import com.soldierskull.eclipse.player.stats.ReputationFaction;
import com.soldierskull.eclipse.quests.Quest;
import com.soldierskull.eclipse.quests.QuestObjective;
import com.soldierskull.eclipse.quests.QuestRegistry;
import com.soldierskull.eclipse.quests.QuestReward;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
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
 * Tela de conversa com um NPC (Duque Vampiro, Caçador, Cultista): retrato do NPC à esquerda e três
 * abas à direita - Conversa (assuntos + caixa de diálogo), Missões (uma missão por página, com
 * progresso, recompensas e botão de aceitar/entregar) e Informações (reputação, afinidade, facção).
 *
 * Toda a lógica fica no servidor ({@link NpcScreens}); a tela só mostra os dados recebidos e envia
 * {@link PacketNpcAction}. Não pausa o jogo: no mundo local, pausar também pararia o servidor e
 * os botões deixariam de responder.
 */
@OnlyIn(Dist.CLIENT)
public class NpcDialogueScreen extends Screen {

    private static final int TAB_TALK = 0;
    private static final int TAB_QUESTS = 1;
    private static final int TAB_INFO = 2;

    private static final int HEADER_H = 26;
    private static final int PORTRAIT_W = 84;
    private static final int PAD = 8;
    private static final int LOG_LIMIT = 40;
    private static final int AWAIT_TICKS = 200;

    private NpcScreenData data;
    private final NpcTheme theme;
    private final List<ITextComponent> log = new ArrayList<>();

    private int tab = TAB_TALK;
    private int questPage = 0;
    private int logScroll = 0;
    private int awaitTicks = 0;
    private boolean needsRebuild = false;

    // layout (calculado em computeLayout)
    private int left;
    private int top;
    private int winW;
    private int winH;
    private int rx;      // x da coluna da direita
    private int rw;      // largura da coluna da direita
    private int contentY;
    private int contentH;

    public NpcDialogueScreen(NpcScreenData data) {
        super(new TranslationTextComponent("gui.eclipse.npc." + data.npcId + ".title"));
        this.data = data;
        this.theme = NpcTheme.of(data.npcId);
        this.log.add(new TranslationTextComponent("gui.eclipse.npc." + data.npcId + ".greeting"));
    }

    public int getEntityId() {
        return this.data.entityId;
    }

    public boolean isAwaitingReply() {
        return this.awaitTicks > 0;
    }

    /** Fala do NPC (resposta do servidor) vinda do chat interceptado. */
    public void addReply(ITextComponent message) {
        this.log.add(message);
        while (this.log.size() > LOG_LIMIT) {
            this.log.remove(0);
        }
        this.logScroll = 0;
    }

    /** Dados novos do servidor (depois de uma ação): reconstrói os botões, mantendo aba e histórico. */
    public void updateData(NpcScreenData newData) {
        this.data = newData;
        for (ITextComponent reply : newData.replies) {
            this.addReply(reply);
        }
        this.awaitTicks = 0;
        this.needsRebuild = true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ---- layout e widgets -----------------------------------------------------------

    private int pageCount() {
        return (this.data.questNoticeKey.isEmpty() ? 0 : 1) + this.data.quests.size();
    }

    private void computeLayout() {
        this.winW = Math.min(392, this.width - 10);
        this.winH = Math.min(236, this.height - 10);
        this.left = (this.width - this.winW) / 2;
        this.top = (this.height - this.winH) / 2;
        this.rx = this.left + PAD + PORTRAIT_W + PAD;
        this.rw = this.left + this.winW - PAD - this.rx;
        this.contentY = this.top + HEADER_H + PAD + 18 + 4;
        this.contentH = this.top + this.winH - PAD - this.contentY;
    }

    @Override
    protected void init() {
        super.init();
        computeLayout();

        // abas
        String[] tabKeys = {"gui.eclipse.npc.tab.talk", "gui.eclipse.npc.tab.quests", "gui.eclipse.npc.tab.info"};
        int tabW = (this.rw - 4) / 3;
        int tabY = this.top + HEADER_H + PAD;
        for (int i = 0; i < 3; i++) {
            final int index = i;
            ThemedButton tabButton = new ThemedButton(this.theme, this.rx + i * (tabW + 2), tabY, tabW, 16,
                    new TranslationTextComponent(tabKeys[i]), b -> {
                        this.tab = index;
                        this.needsRebuild = true;
                    });
            tabButton.selected = this.tab == i;
            this.addButton(tabButton);
        }

        if (this.tab == TAB_TALK) {
            initTalk();
        } else if (this.tab == TAB_QUESTS) {
            initQuests();
        }
    }

    private int topicCount() {
        return Math.min(this.data.topics.size(), 6);
    }

    private void initTalk() {
        int n = topicCount();
        int btnH = 16;
        int y = this.top + this.winH - PAD - n * (btnH + 2) + 2;
        for (int i = 0; i < n; i++) {
            final int index = i;
            ITextComponent label = this.data.topics.get(i);
            this.addButton(new ThemedButton(this.theme, this.rx, y + i * (btnH + 2), this.rw, btnH, label, b -> {
                this.log.add(new StringTextComponent("§b» ").append(label));
                this.logScroll = 0;
                sendAction(NpcScreens.ACTION_TOPIC, String.valueOf(index));
            }));
        }
    }

    private void initQuests() {
        int pages = pageCount();
        this.questPage = Math.max(0, Math.min(this.questPage, Math.max(0, pages - 1)));

        int pagerY = this.contentY;
        ThemedButton prev = new ThemedButton(this.theme, this.rx, pagerY, 20, 14, new StringTextComponent("<"),
                b -> {
                    this.questPage = Math.max(0, this.questPage - 1);
                    this.needsRebuild = true;
                });
        ThemedButton next = new ThemedButton(this.theme, this.rx + this.rw - 20, pagerY, 20, 14, new StringTextComponent(">"),
                b -> {
                    this.questPage = Math.min(pageCount() - 1, this.questPage + 1);
                    this.needsRebuild = true;
                });
        prev.active = this.questPage > 0;
        next.active = this.questPage < pages - 1;
        this.addButton(prev);
        this.addButton(next);

        NpcScreenData.QuestEntry entry = currentEntry();
        if (entry != null) {
            String labelKey;
            boolean enabled = false;
            switch (entry.state) {
                case NpcScreenData.Q_READY:
                    labelKey = "gui.eclipse.npc.quest.deliver";
                    enabled = true;
                    break;
                case NpcScreenData.Q_ACTIVE:
                    labelKey = "gui.eclipse.npc.quest.in_progress";
                    break;
                case NpcScreenData.Q_AVAILABLE:
                    labelKey = "gui.eclipse.npc.quest.accept";
                    enabled = !hasOpenQuest();
                    break;
                default:
                    labelKey = "gui.eclipse.npc.quest.done";
            }
            final int action = entry.state == NpcScreenData.Q_READY ? NpcScreens.ACTION_DELIVER : NpcScreens.ACTION_ACCEPT;
            final String questId = entry.questId;
            ThemedButton act = new ThemedButton(this.theme, this.rx, this.top + this.winH - PAD - 18, this.rw, 18,
                    new TranslationTextComponent(labelKey), b -> sendAction(action, questId));
            act.active = enabled;
            this.addButton(act);
        }
    }

    /** True se há missão deste NPC pronta ou em andamento (só uma por vez). */
    private boolean hasOpenQuest() {
        for (NpcScreenData.QuestEntry e : this.data.quests) {
            if (e.state == NpcScreenData.Q_READY || e.state == NpcScreenData.Q_ACTIVE) {
                return true;
            }
        }
        return false;
    }

    /** Missão da página atual, ou null na página do aviso do NPC / sem missões. */
    private NpcScreenData.QuestEntry currentEntry() {
        int index = this.questPage - (this.data.questNoticeKey.isEmpty() ? 0 : 1);
        if (index < 0 || index >= this.data.quests.size()) {
            return null;
        }
        return this.data.quests.get(index);
    }

    private void sendAction(int type, String arg) {
        this.awaitTicks = AWAIT_TICKS;
        PacketHandler.INSTANCE.sendToServer(new PacketNpcAction(this.data.entityId, type, arg));
    }

    // ---- ciclo de vida --------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (this.awaitTicks > 0) {
            this.awaitTicks--;
        }
        Minecraft mc = Minecraft.getInstance();
        Entity npc = mc.level == null ? null : mc.level.getEntity(this.data.entityId);
        if (npc == null || !npc.isAlive() || mc.player == null || mc.player.distanceToSqr(npc) > 100.0D) {
            this.onClose();
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (this.tab == TAB_TALK) {
            this.logScroll = Math.max(0, this.logScroll + (delta > 0 ? 1 : -1));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    // ---- desenho --------------------------------------------------------------------

    @Override
    public void render(MatrixStack m, int mouseX, int mouseY, float partialTicks) {
        if (this.needsRebuild) {
            this.needsRebuild = false;
            this.init(Minecraft.getInstance(), this.width, this.height);
        }
        this.renderBackground(m);
        this.theme.drawWindow(m, this.left, this.top, this.winW, this.winH, HEADER_H);

        // cabeçalho
        this.font.draw(m, "§l" + this.title.getString(), this.left + 30, this.top + 6, this.theme.accent);
        this.font.draw(m, new TranslationTextComponent("gui.eclipse.npc." + this.data.npcId + ".subtitle"),
                this.left + 30, this.top + 16, this.theme.dim);

        renderPortrait(m, mouseX, mouseY);

        if (this.tab == TAB_TALK) {
            renderTalk(m);
        } else if (this.tab == TAB_QUESTS) {
            renderQuests(m);
        } else {
            renderInfo(m);
        }

        super.render(m, mouseX, mouseY, partialTicks);
    }

    private void renderPortrait(MatrixStack m, int mouseX, int mouseY) {
        Minecraft mc = Minecraft.getInstance();
        Entity npc = mc.level == null ? null : mc.level.getEntity(this.data.entityId);
        PortraitPanel.draw(m, this.font, this.theme, this.left + PAD, this.top + HEADER_H + PAD, PORTRAIT_W,
                this.winH - HEADER_H - 2 * PAD, npc instanceof LivingEntity ? (LivingEntity) npc : null,
                this.title, mouseX, mouseY);
    }

    private void renderTalk(MatrixStack m) {
        int n = topicCount();
        int logTop = this.contentY;
        int logBottom = this.top + this.winH - PAD - n * 18 - 2;
        int logH = Math.max(40, logBottom - logTop);
        this.theme.drawPanel(m, this.rx, logTop, this.rw, logH);

        int textW = this.rw - 14;
        List<IReorderingProcessor> lines = new ArrayList<>();
        for (ITextComponent entry : this.log) {
            lines.addAll(this.font.split(entry, textW));
            lines.add(IReorderingProcessor.EMPTY);
        }
        int visible = Math.max(1, (logH - 8) / 10);
        int maxScroll = Math.max(0, lines.size() - visible);
        this.logScroll = Math.min(this.logScroll, maxScroll);
        int start = Math.max(0, lines.size() - visible - this.logScroll);
        int y = logTop + 5;
        for (int i = start; i < Math.min(lines.size(), start + visible); i++) {
            this.font.draw(m, lines.get(i), this.rx + 5, y, this.theme.text);
            y += 10;
        }
        if (maxScroll > 0) {
            int trackH = logH - 6;
            int thumbH = Math.max(8, trackH * visible / lines.size());
            int thumbY = logTop + 3 + (trackH - thumbH) * (maxScroll - this.logScroll) / maxScroll;
            net.minecraft.client.gui.AbstractGui.fill(m, this.rx + this.rw - 4, thumbY, this.rx + this.rw - 2, thumbY + thumbH, this.theme.border);
        }
        if (this.awaitTicks > 0) {
            this.font.draw(m, "…", this.rx + this.rw - 14, logTop + logH - 11, this.theme.dim);
        }
    }

    private void renderQuests(MatrixStack m) {
        int pages = pageCount();
        // pager
        String counter = pages == 0 ? "-" : (this.questPage + 1) + " / " + pages;
        this.font.draw(m, counter, this.rx + (this.rw - this.font.width(counter)) / 2F, this.contentY + 3, this.theme.dim);

        int cardTop = this.contentY + 18;
        int cardBottom = this.top + this.winH - PAD - 18 - 4;
        int cardH = cardBottom - cardTop;
        this.theme.drawPanel(m, this.rx, cardTop, this.rw, cardH);
        int x = this.rx + 6;
        int w = this.rw - 12;
        int y = cardTop + 6;
        boolean blocked = this.questEntryBlocked();
        int maxY = cardBottom - 4 - (blocked ? 12 : 0);

        boolean noticePage = !this.data.questNoticeKey.isEmpty() && this.questPage == 0;
        if (noticePage || pages == 0) {
            if (!this.data.questNoticeKey.isEmpty()) {
                drawWrapped(m, new TranslationTextComponent(this.data.questNoticeKey).getString(), x, y, w, this.theme.text, maxY);
            }
            return;
        }
        NpcScreenData.QuestEntry entry = currentEntry();
        if (entry == null) {
            return;
        }
        Quest quest = QuestRegistry.get(entry.questId);
        if (quest == null) {
            this.font.draw(m, entry.questId, x, y, this.theme.dim);
            return;
        }

        this.font.draw(m, "§l" + new TranslationTextComponent(quest.getDisplayNameKey()).getString(), x, y, this.theme.accent);
        y += 11;
        String stateKey;
        int stateColor;
        switch (entry.state) {
            case NpcScreenData.Q_READY:
                stateKey = "gui.eclipse.npc.quest.state.ready";
                stateColor = 0xFF6EE06E;
                break;
            case NpcScreenData.Q_ACTIVE:
                stateKey = "gui.eclipse.npc.quest.state.active";
                stateColor = 0xFFE8B040;
                break;
            case NpcScreenData.Q_AVAILABLE:
                stateKey = "gui.eclipse.npc.quest.state.available";
                stateColor = this.theme.accent;
                break;
            default:
                stateKey = "gui.eclipse.npc.quest.state.done";
                stateColor = this.theme.dim;
        }
        String state = new TranslationTextComponent(stateKey).getString();
        if (quest.isRepeatable()) {
            state += " · " + new TranslationTextComponent("gui.eclipse.npc.quest.repeatable").getString();
        }
        this.font.draw(m, state, x, y, stateColor);
        y += 13;

        y = drawWrapped(m, new TranslationTextComponent(quest.getDescriptionKey()).getString(), x, y, w, this.theme.text, maxY);
        y += 4;

        if (y + 10 <= maxY) {
            this.font.draw(m, "§n" + new TranslationTextComponent("gui.eclipse.npc.quest.objectives").getString(), x, y, this.theme.accent);
            y += 11;
        }
        List<QuestObjective> objectives = quest.getObjectives();
        for (int i = 0; i < objectives.size() && y + 10 <= maxY; i++) {
            QuestObjective objective = objectives.get(i);
            int required = Math.max(1, objective.getRequiredAmount());
            String line;
            int color = this.theme.text;
            if (entry.state == NpcScreenData.Q_READY || entry.state == NpcScreenData.Q_ACTIVE) {
                int done = Math.min(i < entry.progress.length ? entry.progress[i] : 0, required);
                line = "- " + new TranslationTextComponent(objective.getDescriptionKey()).getString() + " (" + done + "/" + required + ")";
                if (done >= required) {
                    color = 0xFF6EE06E;
                }
            } else {
                line = "- " + new TranslationTextComponent(objective.getDescriptionKey()).getString() + " (" + required + ")";
            }
            y = drawWrapped(m, line, x, y, w, color, maxY);
        }
        y += 4;

        String reward = rewardText(quest.getReward());
        if (!reward.isEmpty() && y + 10 <= maxY) {
            this.font.draw(m, "§n" + new TranslationTextComponent("gui.eclipse.npc.quest.rewards").getString(), x, y, this.theme.accent);
            y += 11;
            drawWrapped(m, reward, x, y, w, this.theme.text, maxY);
        }
        if (blocked) {
            this.font.draw(m, new TranslationTextComponent("gui.eclipse.npc.finish_current"),
                    x, cardBottom - 13, 0xFFE8B040);
        }
    }

    /** Missão disponível na página atual, mas outra deste NPC ainda está aberta. */
    private boolean questEntryBlocked() {
        NpcScreenData.QuestEntry entry = currentEntry();
        return entry != null && entry.state == NpcScreenData.Q_AVAILABLE && hasOpenQuest();
    }

    private void renderInfo(MatrixStack m) {
        int cardTop = this.contentY;
        int cardH = this.top + this.winH - PAD - cardTop;
        this.theme.drawPanel(m, this.rx, cardTop, this.rw, cardH);
        int x = this.rx + 6;
        int w = this.rw - 12;
        int y = cardTop + 6;
        int maxY = cardTop + cardH - 4;

        int labelW = 96;
        for (NpcScreenData.InfoRow row : this.data.info) {
            if (y + 12 > maxY) {
                break;
            }
            this.font.draw(m, new TranslationTextComponent(row.labelKey), x, y, this.theme.dim);
            if (row.max > 0) {
                int barW = w - labelW - 40;
                this.theme.drawBar(m, x + labelW, y, barW, 9, row.value, row.max);
                this.font.draw(m, row.value + "/" + row.max, x + labelW + barW + 5, y, this.theme.text);
            } else {
                this.font.draw(m, row.text, x + labelW, y, this.theme.text);
            }
            y += 14;
        }
        y += 4;
        if (y + 10 <= maxY) {
            net.minecraft.client.gui.AbstractGui.fill(m, x, y, x + w, y + 1, this.theme.borderDark);
            y += 5;
            drawWrapped(m, new TranslationTextComponent("gui.eclipse.npc." + this.data.npcId + ".lore").getString(),
                    x, y, w, this.theme.text, maxY);
        }
    }

    /** Escreve texto quebrado em linhas; para antes de passar de {@code maxY}. Devolve o próximo y livre. */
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

    private static String t(String key, Object... args) {
        return new TranslationTextComponent(key, args).getString();
    }

    public static String rewardText(QuestReward reward) {
        StringBuilder sb = new StringBuilder();
        append(sb, reward.getGeneralXp() > 0, t("book.eclipse.quest.reward.xp", reward.getGeneralXp()));
        append(sb, reward.getRacialXp() > 0, t("book.eclipse.quest.reward.racial_xp", reward.getRacialXp()));
        append(sb, reward.getFactionXp() > 0, t("book.eclipse.quest.reward.faction_xp", reward.getFactionXp()));
        append(sb, reward.getSkillPoints() > 0, t("book.eclipse.quest.reward.skill_points", reward.getSkillPoints()));
        append(sb, reward.getFactionSkillPoints() > 0,
                t("book.eclipse.quest.reward.faction_skill_points", reward.getFactionSkillPoints()));
        for (java.util.Map.Entry<AffinityType, Integer> e : reward.getAffinityChanges().entrySet()) {
            append(sb, e.getValue() != 0, t("gui.eclipse.npc.reward.affinity", e.getKey().getDisplayName().getString(), signed(e.getValue())));
        }
        for (java.util.Map.Entry<ReputationFaction, Integer> e : reward.getReputationChanges().entrySet()) {
            append(sb, e.getValue() != 0, t("gui.eclipse.npc.reward.reputation", e.getKey().getDisplayName().getString(), signed(e.getValue())));
        }
        for (QuestReward.ItemReward item : reward.getItems()) {
            Item registered = ForgeRegistries.ITEMS.getValue(new ResourceLocation(item.itemId));
            String name = registered == null ? item.itemId : new ItemStack(registered).getHoverName().getString();
            append(sb, true, item.count + "x " + name);
        }
        if (!reward.getRitualsUnlocked().isEmpty()) {
            append(sb, true, t("book.eclipse.quest.reward.ritual", reward.getRitualsUnlocked().size()));
        }
        return sb.toString();
    }

    private static String signed(int value) {
        return value > 0 ? "+" + value : String.valueOf(value);
    }

    private static void append(StringBuilder sb, boolean condition, String text) {
        if (!condition) {
            return;
        }
        if (sb.length() > 0) {
            sb.append(", ");
        }
        sb.append(text);
    }
}
