package com.soldierskull.eclipse.client.gui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import javax.annotation.Nonnull;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.soldierskull.eclipse.client.ClientStatsCache;
import com.soldierskull.eclipse.network.PacketHandler;
import com.soldierskull.eclipse.network.PacketRequestStats;
import com.soldierskull.eclipse.network.PacketUnlockSkill;
import com.soldierskull.eclipse.player.faction.FactionType;
import com.soldierskull.eclipse.player.race.RaceType;
import com.soldierskull.eclipse.skills.Skill;
import com.soldierskull.eclipse.skills.SkillOwnerType;
import com.soldierskull.eclipse.skills.SkillTree;
import com.soldierskull.eclipse.skills.SkillType;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.client.resources.I18n;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
/**
 * Tela da árvore de habilidades - raça e facção, uma aba de cada vez.
 *
 * Texturas:
 * assets/eclipse/textures/gui/skills/
 *     vampire_skills/
 *     werewolf_skills/
 *     hunter_skills/
 *     cultist_skills/
 *
 * O nome do arquivo vem de Skill#getTextureName().
 * Por padrão, getTextureName() retorna o próprio id da skill.
 */
public class SkillTreeScreen extends Screen {

    private enum Tab {
        RACE,
        FACTION
    }

    // =========================
    // LAYOUT
    // =========================

    private static final int NODE_SIZE = 20;
    private static final int HORIZONTAL_GAP = 50;
    private static final int VERTICAL_GAP = 35;
    private static final int SCROLL_SPEED = 20;

    private static final int TAB_BUTTON_WIDTH = 90;
    private static final int TAB_BUTTON_HEIGHT = 20;

    // =========================
    // CORES
    // =========================

    private static final int COLOR_LINE = 0xFF666666;

    private static final int COLOR_UNLOCKED = 0xFF3CB043;
    private static final int COLOR_AVAILABLE = 0xFF3B8FD6;
    private static final int COLOR_LOCKED = 0xFF555555;
    private static final int COLOR_NODE_BORDER = 0xFF000000;

    /**
     * Overlay da situação da skill.
     *
     * 0x00 = transparente
     * Quanto maior o alpha, mais a imagem será tingida/escurecida.
     */
    private static final int OVERLAY_UNLOCKED = 0x503CB043;
    private static final int OVERLAY_AVAILABLE = 0x303B8FD6;
    private static final int OVERLAY_LOCKED = 0xA0000000;

    // =========================
    // ESTADO
    // =========================

    private Tab currentTab = Tab.RACE;

    private int scrollOffset = 0;

    /**
     * Posição original de cada nó.
     * [0] = X
     * [1] = Y
     */
    private final Map<String, int[]> nodePositions = new HashMap<>();

    /** Ultima posicao do mouse (atualizada no render) - o keyPressed nao recebe o mouse. */
    private int lastMouseX;
    private int lastMouseY;

    /** skillId -> numero da tecla de habilidade (1..5) que a dispara; recalculado a cada frame. */

    // janela unificada (mesmo quadro da tela de Status)
    private final StatusFrame frame = new StatusFrame();
    private NpcTheme theme = StatusFrame.currentTheme();
    private boolean needsRebuild = false;

    /** Área visível da árvore, em coordenadas da tela (dentro do painel de conteúdo da janela). */
    private int viewLeft;
    private int viewRight;
    private int viewTop;
    private int viewBottom;
    private int treeCenterX;
    private int panelX;
    private int panelY;
    private int panelW;
    private int panelH;

    private ThemedButton raceTabButton;
    private ThemedButton factionTabButton;

    public SkillTreeScreen() {
        super(new StringTextComponent(I18n.get("gui.eclipse.skill_tree.title")));
    }

    // =========================================================
    // INIT
    // =========================================================

    @Override
    protected void init() {
        super.init();

        scrollOffset = 0;
        this.theme = StatusFrame.currentTheme();

        PacketHandler.INSTANCE.sendToServer(new PacketRequestStats());

        this.frame.layout(this.width, this.height);
        final int pad = StatusFrame.PAD;
        int rx = this.frame.left + pad;
        int rw = this.frame.w - 2 * pad;

        // seletor Status | Habilidades no cabeçalho (Habilidades marcada)
        for (ThemedButton button : this.frame.toggle(this.theme, true,
                () -> Minecraft.getInstance().setScreen(new StatsScreen()), () -> { })) {
            this.addButton(button);
        }

        // abas: humanos só veem a de Facção; a de Raça aparece para Vampiros/Lobisomens
        int tabY = this.frame.bodyTop();
        this.raceTabButton = null;
        this.factionTabButton = null;
        if (showRaceTab()) {
            int half = (rw - 2) / 2;
            this.raceTabButton = this.addButton(new ThemedButton(this.theme, rx, tabY, half, 16,
                    new StringTextComponent(I18n.get("gui.eclipse.skill_tree.race")), b -> switchTab(Tab.RACE)));
            this.factionTabButton = this.addButton(new ThemedButton(this.theme, rx + half + 2, tabY, rw - half - 2, 16,
                    new StringTextComponent(I18n.get("gui.eclipse.skill_tree.faction")), b -> switchTab(Tab.FACTION)));
        } else {
            this.factionTabButton = this.addButton(new ThemedButton(this.theme, rx, tabY, rw, 16,
                    new StringTextComponent(I18n.get("gui.eclipse.skill_tree.faction")), b -> switchTab(Tab.FACTION)));
            this.currentTab = Tab.FACTION;
        }

        // painel de conteúdo e área da árvore (a linha de pontos fica no topo do painel)
        this.panelX = rx;
        this.panelY = this.frame.contentTop();
        this.panelW = rw;
        this.panelH = this.frame.contentHeight();
        this.viewLeft = this.panelX + 1;
        this.viewRight = this.panelX + this.panelW - 1;
        this.viewTop = this.panelY + 16;
        this.viewBottom = this.panelY + this.panelH - 4;
        this.treeCenterX = this.panelX + this.panelW / 2;

        if (currentTab == Tab.RACE && !showRaceTab()) {
            currentTab = Tab.FACTION;
        }
        refreshTabButtons();

        recalculateLayout();
        clampScroll();
    }

    /** Humano não tem raça para evoluir: a aba de Raça só existe para as outras raças. */
    private static boolean showRaceTab() {
        return ClientStatsCache.getRace() != RaceType.HUMAN;
    }

    /** Marca a aba atual. */
    private void refreshTabButtons() {
        if (this.raceTabButton != null) {
            this.raceTabButton.selected = currentTab == Tab.RACE;
        }
        if (this.factionTabButton != null) {
            this.factionTabButton.selected = currentTab == Tab.FACTION;
        }
    }

    // =========================================================
    // ABA
    // =========================================================

    private void switchTab(Tab tab) {
        this.currentTab = tab;
        this.scrollOffset = 0;
        refreshTabButtons();

        recalculateLayout();
        clampScroll();
    }

    // =========================================================
    // LAYOUT DA ÁRVORE
    // =========================================================

    private void recalculateLayout() {
        nodePositions.clear();

        Map<Integer, List<Skill>> porNivel = new TreeMap<>();

        for (Skill skill : currentTreeSkills()) {
            porNivel
                    .computeIfAbsent(skill.getRequiredLevel(), k -> new ArrayList<>())
                    .add(skill);
        }

        int centerX = this.treeCenterX;
        int currentY = viewTop + 4;

        for (Map.Entry<Integer, List<Skill>> entry : porNivel.entrySet()) {

            List<Skill> skillsDoNivel = entry.getValue();

            // o espaçamento encolhe se a fileira não couber na janela
            int count = skillsDoNivel.size();
            int gap = HORIZONTAL_GAP;
            if (count > 1) {
                int room = (this.viewRight - this.viewLeft) - 16 - count * NODE_SIZE;
                gap = Math.max(4, Math.min(HORIZONTAL_GAP, room / (count - 1)));
            }
            int totalWidth = count * NODE_SIZE + Math.max(0, count - 1) * gap;

            int startX = centerX - totalWidth / 2;

            for (int i = 0; i < skillsDoNivel.size(); i++) {

                Skill skill = skillsDoNivel.get(i);

                int x = startX + i * (NODE_SIZE + gap);
                int y = currentY;

                nodePositions.put(
                        skill.getId(),
                        new int[]{x, y}
                );
            }

            currentY += NODE_SIZE + VERTICAL_GAP;
        }
    }

    // =========================================================
    // SKILLS ATUAIS
    // =========================================================

    private Iterable<Skill> currentTreeSkills() {

        if (currentTab == Tab.RACE) {

            RaceType race = ClientStatsCache.getRace();

            if (race == RaceType.HUMAN) {
                return java.util.Collections.emptyList();
            }

            return SkillTree.getAllForRace(race);

        } else {

            FactionType faction = ClientStatsCache.getFaction();

            if (faction == FactionType.NONE) {
                return java.util.Collections.emptyList();
            }

            return SkillTree.getAllForFaction(faction);
        }
    }

    // =========================================================
    // ALTURA TOTAL DA ÁRVORE
    // =========================================================

    private int getTreeHeight() {

        int maxY = viewTop;

        for (int[] pos : nodePositions.values()) {

            if (pos == null) {
                continue;
            }

            maxY = Math.max(
                    maxY,
                    pos[1] + NODE_SIZE
            );
        }

        return maxY;
    }

    private int getMaxScroll() {

        int treeHeight = getTreeHeight();
        int visibleBottom = viewBottom;

        return Math.max(
                0,
                treeHeight - visibleBottom
        );
    }

    private void clampScroll() {

        int maxScroll = getMaxScroll();

        if (scrollOffset < 0) {
            scrollOffset = 0;
        }

        if (scrollOffset > maxScroll) {
            scrollOffset = maxScroll;
        }
    }

    // =========================================================
    // TICK
    // =========================================================

    @Override
    public void tick() {
        super.tick();

        if (StatusFrame.currentTheme() != this.theme) {
            this.needsRebuild = true;
        }
        // os dados chegam do servidor depois de abrir a tela: mostra/esconde a aba de Raça conforme a raça
        if (showRaceTab() != (this.raceTabButton != null)) {
            this.needsRebuild = true;
        }
        refreshTabButtons();
        recalculateLayout();
        clampScroll();
    }

    // =========================================================
    // TEXTURAS DAS SKILLS
    // =========================================================

    /**
     * Escolhe a pasta da textura de acordo com o dono da skill.
     *
     * vampire_skills/
     * werewolf_skills/
     * hunter_skills/
     * cultist_skills/
     */
    private String getSkillTextureFolder(Skill skill) {

        if (skill.getOwnerType() == SkillOwnerType.RACE) {

            RaceType race = skill.getRaceOwner();

            if (race == RaceType.VAMPIRE) {
                return "vampire_skills";
            }

            if (race == RaceType.WEREWOLF) {
                return "werewolf_skills";
            }

        } else if (skill.getOwnerType() == SkillOwnerType.FACTION) {

            FactionType faction = skill.getFactionOwner();

            if (faction == FactionType.HUNTERS) {
                return "hunter_skills";
            }

            if (faction == FactionType.CULTISTS) {
                return "cultist_skills";
            }
        }

        return "generic_skills";
    }

    /**
     * Retorna o ResourceLocation final da textura.
     *
     * Exemplo:
     * eclipse:textures/gui/skills/vampire_skills/vampiric_sense.png
     */
    private ResourceLocation getSkillTexture(Skill skill) {

        return new ResourceLocation(
                "eclipse",
                "textures/gui/skills/"
                        + getSkillTextureFolder(skill)
                        + "/"
                        + skill.getTextureName()
                        + ".png"
        );
    }

    /**
     * Desenha a textura 20x20 da skill.
     */
    private void drawSkillTexture(
            MatrixStack matrixStack,
            Skill skill,
            int x,
            int y) {

        ResourceLocation texture = getSkillTexture(skill);

        Minecraft.getInstance()
                .getTextureManager()
                .bind(texture);

        blit(
                matrixStack,
                x,
                y,
                0,
                0,
                NODE_SIZE,
                NODE_SIZE,
                NODE_SIZE,
                NODE_SIZE
        );
    }

    /**
     * Overlay visual para manter a distinção entre:
     * verde = desbloqueada
     * azul = disponível
     * cinza/escura = bloqueada
     */
    private void drawSkillStateOverlay(
            MatrixStack matrixStack,
            Skill skill,
            int x,
            int y) {

        int overlayColor;

        if (ClientStatsCache.unlockedSkills.contains(skill.getId())) {
            overlayColor = OVERLAY_UNLOCKED;

        } else {
            boolean prereqsOk = skill.getPrerequisiteSkillIds()
                    .stream()
                    .allMatch(ClientStatsCache.unlockedSkills::contains);

            int nivelAtual = currentTab == Tab.RACE
                    ? ClientStatsCache.racialLevel
                    : ClientStatsCache.factionLevel;

            int pontosAtuais = currentTab == Tab.RACE
                    ? ClientStatsCache.skillPoints
                    : ClientStatsCache.factionSkillPoints;

            boolean levelOk = nivelAtual >= skill.getRequiredLevel();
            boolean hasPoints = pontosAtuais >= skill.getPointCost();

            overlayColor = prereqsOk && levelOk && hasPoints
                    ? OVERLAY_AVAILABLE
                    : OVERLAY_LOCKED;
        }

        fill(
                matrixStack,
                x,
                y,
                x + NODE_SIZE,
                y + NODE_SIZE,
                overlayColor
        );
    }

    // =========================================================
    // RENDER
    // =========================================================

    @Override
    public void render(
            @Nonnull MatrixStack matrixStack,
            int mouseX,
            int mouseY,
            float partialTicks) {

        if (this.needsRebuild) {
            this.needsRebuild = false;
            this.init(Minecraft.getInstance(), this.width, this.height);
        }

        this.renderBackground(matrixStack);
        this.frame.drawWindow(matrixStack, this.theme, this.font, this.title.getString());
        this.theme.drawPanel(matrixStack, this.panelX, this.panelY, this.panelW, this.panelH);

        this.lastMouseX = mouseX;
        this.lastMouseY = mouseY;

        int pontosDisponiveis = currentTab == Tab.RACE
                ? ClientStatsCache.skillPoints
                : ClientStatsCache.factionSkillPoints;

        this.font.draw(
                matrixStack,
                I18n.get("gui.eclipse.skill_tree.available_points", pontosDisponiveis),
                this.panelX + 6,
                this.panelY + 5,
                this.theme.accent
        );

        // a árvore é cortada pela caixa do painel (rola com a roda do mouse)
        double gs = this.minecraft.getWindow().getGuiScale();
        com.mojang.blaze3d.systems.RenderSystem.enableScissor(
                (int) (this.viewLeft * gs),
                (int) (this.minecraft.getWindow().getHeight() - this.viewBottom * gs),
                (int) ((this.viewRight - this.viewLeft) * gs),
                (int) ((this.viewBottom - this.viewTop) * gs));

        // =====================================================
        // LINHAS DE PRÉ-REQUISITO
        // =====================================================

        for (Skill skill : currentTreeSkills()) {

            int[] to = nodePositions.get(skill.getId());

            if (to == null) {
                continue;
            }

            int toY = to[1] - scrollOffset;

            for (String preId : skill.getPrerequisiteSkillIds()) {

                int[] from = nodePositions.get(preId);

                if (from == null) {
                    continue;
                }

                int fromY = from[1] - scrollOffset;

                boolean lineAbove =
                        fromY + NODE_SIZE < viewTop
                                && toY + NODE_SIZE < viewTop;

                boolean lineBelow =
                        fromY > viewBottom
                                && toY > viewBottom;

                if (lineAbove || lineBelow) {
                    continue;
                }

                drawLine(
                        matrixStack,
                        from[0] + NODE_SIZE / 2,
                        fromY + NODE_SIZE / 2,
                        to[0] + NODE_SIZE / 2,
                        toY + NODE_SIZE / 2,
                        COLOR_LINE
                );
            }
        }

        // =====================================================
        // NÓS
        // =====================================================

        for (Skill skill : currentTreeSkills()) {

            int[] pos = nodePositions.get(skill.getId());

            if (pos == null) {
                continue;
            }

            int drawY = pos[1] - scrollOffset;

            if (drawY + NODE_SIZE < viewTop
                    || drawY > viewBottom) {
                continue;
            }

            // Borda preta 22x22 ao redor do ícone 20x20.
            fill(
                    matrixStack,
                    pos[0] - 1,
                    drawY - 1,
                    pos[0] + NODE_SIZE + 1,
                    drawY + NODE_SIZE + 1,
                    COLOR_NODE_BORDER
            );

            // Ícone personalizado 20x20.
            drawSkillTexture(
                    matrixStack,
                    skill,
                    pos[0],
                    drawY
            );

            // Mantém a informação visual do estado da skill.
            drawSkillStateOverlay(
                    matrixStack,
                    skill,
                    pos[0],
                    drawY
            );
        }

        com.mojang.blaze3d.systems.RenderSystem.disableScissor();

        // =====================================================
        // ESTADO VAZIO (humano / sem facção): explica em vez de mostrar tela em branco
        // =====================================================

        if (nodePositions.isEmpty()) {
            String key = currentTab == Tab.RACE
                    ? "gui.eclipse.skill_tree.empty_race"
                    : "gui.eclipse.skill_tree.empty_faction";
            int maxW = this.panelW - 24;
            List<net.minecraft.util.IReorderingProcessor> lines =
                    this.font.split(new StringTextComponent(I18n.get(key)), maxW);
            int y = this.panelY + (this.panelH - lines.size() * 11) / 2;
            for (net.minecraft.util.IReorderingProcessor line : lines) {
                this.font.draw(matrixStack, line,
                        this.panelX + (this.panelW - this.font.width(line)) / 2.0F, y, this.theme.dim);
                y += 11;
            }
        }

        // =====================================================
        // BOTÕES
        // =====================================================

        super.render(
                matrixStack,
                mouseX,
                mouseY,
                partialTicks
        );

        // =====================================================
        // TOOLTIP
        // =====================================================

        for (Skill skill : currentTreeSkills()) {

            int[] pos = nodePositions.get(skill.getId());

            if (pos == null) {
                continue;
            }

            int drawY = pos[1] - scrollOffset;

            if (mouseX >= pos[0]
                    && mouseX <= pos[0] + NODE_SIZE
                    && mouseY >= drawY
                    && mouseY <= drawY + NODE_SIZE) {

                if (drawY + NODE_SIZE >= viewTop
                        && drawY <= viewBottom) {

                    renderComponentTooltip(
                            matrixStack,
                            buildTooltip(skill),
                            mouseX,
                            mouseY
                    );
                }
            }
        }
    }

    // =========================================================
    // TOOLTIP
    // =========================================================

    private List<net.minecraft.util.text.ITextComponent> buildTooltip(Skill skill) {

        List<net.minecraft.util.text.ITextComponent> lines =
                new ArrayList<>();

        // =====================================================
        // NOME
        // =====================================================

        lines.add(
                new StringTextComponent(
                        I18n.get(skill.getDisplayName())
                )
        );

        // =====================================================
        // DESCRIÇÃO
        // =====================================================

        lines.add(
                new StringTextComponent(
                        I18n.get(skill.getDescription())
                )
        );

        // =====================================================
        // NÍVEL NECESSÁRIO
        // =====================================================

        lines.add(
                new StringTextComponent(
                        I18n.get("skill.eclipse.required_level")
                                + ": "
                                + skill.getRequiredLevel()
                )
        );

        // =====================================================
        // CUSTO
        // =====================================================

        lines.add(
                new StringTextComponent(
                        I18n.get("skill.eclipse.cost")
                                + ": "
                                + skill.getPointCost()
                )
        );

        // =====================================================
        // PRÉ-REQUISITOS
        // =====================================================

        if (!skill.getPrerequisiteSkillIds().isEmpty()) {

            lines.add(
                    new StringTextComponent(
                            I18n.get("skill.eclipse.requires")
                                    + ":"
                    )
            );

            for (String preId : skill.getPrerequisiteSkillIds()) {

                Skill preSkill = SkillTree.find(preId);

                if (preSkill != null) {

                    boolean unlocked =
                            ClientStatsCache.unlockedSkills.contains(preId);

                    String prerequisiteName =
                            I18n.get(preSkill.getDisplayName());

                    String status =
                            unlocked
                                    ? I18n.get(
                                    "skill.eclipse.prerequisite_unlocked"
                            )
                                    : I18n.get(
                                    "skill.eclipse.prerequisite_locked"
                            );

                    lines.add(
                            new StringTextComponent(
                                    "  "
                                            + prerequisiteName
                                            + " "
                                            + status
                            )
                    );

                } else {

                    lines.add(
                            new StringTextComponent(
                                    "  "
                                            + I18n.get(
                                            "skill.eclipse.unknown_prerequisite",
                                            preId
                                    )
                            )
                    );
                }
            }
        }

        // =====================================================
        // COOLDOWN
        // =====================================================

        if (skill.getType()
                != com.soldierskull.eclipse.skills.SkillType.PASSIVE) {

            if (skill.getCooldownMillis() > 0) {

                lines.add(
                        new StringTextComponent(
                                I18n.get("skill.eclipse.cooldown")
                                        + ": "
                                        + (skill.getCooldownMillis() / 1000L)
                                        + "s"
                        )
                );
            }

            // =================================================
            // ENERGIA
            // =================================================

            if (skill.getEnergyCost() > 0) {

                lines.add(
                        new StringTextComponent(
                                I18n.get("skill.eclipse.energy")
                                        + ": "
                                        + skill.getEnergyCost()
                        )
                );
            }
        }

        // =====================================================
        // STATUS
        // =====================================================

        if (ClientStatsCache.unlockedSkills.contains(skill.getId())) {

            long cooldown =
                    ClientStatsCache.getSkillCooldownSecondsRemaining(
                            skill.getId()
                    );

            if (cooldown > 0) {

                lines.add(
                        new StringTextComponent(
                                I18n.get("skill.eclipse.on_cooldown")
                                        + ": "
                                        + cooldown
                                        + "s"
                        )
                );

            } else {

                lines.add(
                        new StringTextComponent(
                                I18n.get(
                                        "skill.eclipse.unlocked"
                                )
                        )
                );
            }
        }

        return lines;
    }


    // =========================================================
    // COR DOS NÓS
    // =========================================================

    /**
     * Mantido para compatibilidade com o sistema anterior.
     */
    private int colorFor(Skill skill) {

        if (ClientStatsCache.unlockedSkills.contains(
                skill.getId())) {

            return COLOR_UNLOCKED;
        }

        boolean prereqsOk =
                skill.getPrerequisiteSkillIds()
                        .stream()
                        .allMatch(
                                ClientStatsCache.unlockedSkills::contains
                        );

        int nivelAtual =
                currentTab == Tab.RACE
                        ? ClientStatsCache.racialLevel
                        : ClientStatsCache.factionLevel;

        int pontosAtuais =
                currentTab == Tab.RACE
                        ? ClientStatsCache.skillPoints
                        : ClientStatsCache.factionSkillPoints;

        boolean levelOk =
                nivelAtual >= skill.getRequiredLevel();

        boolean hasPoints =
                pontosAtuais >= skill.getPointCost();

        return prereqsOk && levelOk && hasPoints
                ? COLOR_AVAILABLE
                : COLOR_LOCKED;
    }

    // =========================================================
    // TECLAS DE HABILIDADE (atribuir na arvore)
    // =========================================================

    /** Habilidade sob o mouse (respeitando a area visivel da arvore), ou null. */
    private Skill skillAt(double mouseX, double mouseY) {
        for (Skill skill : currentTreeSkills()) {
            int[] pos = nodePositions.get(skill.getId());
            if (pos == null) {
                continue;
            }
            int drawY = pos[1] - scrollOffset;
            if (drawY + NODE_SIZE < viewTop || drawY > viewBottom) {
                continue;
            }
            if (mouseX >= pos[0] && mouseX <= pos[0] + NODE_SIZE
                    && mouseY >= drawY && mouseY <= drawY + NODE_SIZE) {
                return skill;
            }
        }
        return null;
    }

    // =========================================================
    // CLIQUE
    // =========================================================

    @Override
    public boolean mouseClicked(
            double mouseX,
            double mouseY,
            int button) {

        for (Map.Entry<String, int[]> entry :
                nodePositions.entrySet()) {

            int[] pos = entry.getValue();

            if (pos == null) {
                continue;
            }

            int drawY = pos[1] - scrollOffset;

            if (drawY + NODE_SIZE < viewTop
                    || drawY > viewBottom) {

                continue;
            }

            if (mouseX >= pos[0]
                    && mouseX <= pos[0] + NODE_SIZE
                    && mouseY >= drawY
                    && mouseY <= drawY + NODE_SIZE) {

                PacketHandler.INSTANCE.sendToServer(
                        new PacketUnlockSkill(entry.getKey())
                );

                return true;
            }
        }

        return super.mouseClicked(
                mouseX,
                mouseY,
                button
        );
    }

    // =========================================================
    // RODA DO MOUSE
    // =========================================================

    @Override
    public boolean mouseScrolled(
            double mouseX,
            double mouseY,
            double delta) {

        if (getTreeHeight()
                > viewBottom) {

            scrollOffset -=
                    (int) (delta * SCROLL_SPEED);

            clampScroll();

            return true;
        }

        return super.mouseScrolled(
                mouseX,
                mouseY,
                delta
        );
    }

    // =========================================================
    // PAUSA
    // =========================================================

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // =========================================================
    // LINHA ENTRE NÓS
    // =========================================================

    private void drawLine(
            MatrixStack matrixStack,
            int x1,
            int y1,
            int x2,
            int y2,
            int color) {

        int dx = x2 - x1;
        int dy = y2 - y1;

        int steps =
                Math.max(
                        Math.abs(dx),
                        Math.abs(dy)
                );

        if (steps == 0) {

            fill(
                    matrixStack,
                    x1,
                    y1,
                    x1 + 2,
                    y1 + 2,
                    color
            );

            return;
        }

        float stepX =
                dx / (float) steps;

        float stepY =
                dy / (float) steps;

        for (int i = 0; i <= steps; i += 2) {

            int x =
                    Math.round(
                            x1 + stepX * i
                    );

            int y =
                    Math.round(
                            y1 + stepY * i
                    );

            fill(
                    matrixStack,
                    x,
                    y,
                    x + 2,
                    y + 2,
                    color
            );
        }
    }
}