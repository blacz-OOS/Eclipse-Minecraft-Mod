package com.soldierskull.eclipse.client.gui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import javax.annotation.Nonnull;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.soldierskull.eclipse.client.ClientStatsCache;
import com.soldierskull.eclipse.client.SkillHotkeys;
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
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.StringTextComponent;
import org.lwjgl.glfw.GLFW;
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
    private static final int HORIZONTAL_GAP = 44;
    private static final int VERTICAL_GAP = 30;
    private static final int VIEW_MARGIN = 8;
    private static final int SCROLL_SPEED = 20;

    private static final int TAB_BUTTON_WIDTH = 64;
    private static final int TAB_BUTTON_HEIGHT = 16;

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
    private Map<String, Integer> hotkeyBindings = new HashMap<>();

    private final StatusFrame frame = new StatusFrame();
    private NpcTheme theme = StatusFrame.currentTheme();
    private boolean needsRebuild = false;

    /** Área visível da árvore (dentro da janela). */
    private int viewX;
    private int viewY;
    private int viewW;
    private int viewH;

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

        PacketHandler.INSTANCE.sendToServer(new PacketRequestStats());

        this.frame.layout(this.width, this.height);
        this.viewX = this.frame.left + StatusFrame.PAD;
        this.viewY = this.frame.contentTop();
        this.viewW = this.frame.w - 2 * StatusFrame.PAD;
        this.viewH = this.frame.contentHeight();

        // seletor Status | Habilidades no cabeçalho
        for (ThemedButton button : this.frame.toggle(this.theme, true,
                () -> Minecraft.getInstance().setScreen(new StatsScreen()), () -> { })) {
            this.addButton(button);
        }

        // abas Raça | Facção
        int tabY = this.frame.bodyTop();
        ThemedButton race = new ThemedButton(this.theme, this.viewX, tabY, TAB_BUTTON_WIDTH, TAB_BUTTON_HEIGHT,
                new StringTextComponent(I18n.get("gui.eclipse.skill_tree.race")), button -> switchTab(Tab.RACE));
        ThemedButton faction = new ThemedButton(this.theme, this.viewX + TAB_BUTTON_WIDTH + 2, tabY, TAB_BUTTON_WIDTH,
                TAB_BUTTON_HEIGHT, new StringTextComponent(I18n.get("gui.eclipse.skill_tree.faction")),
                button -> switchTab(Tab.FACTION));
        race.selected = this.currentTab == Tab.RACE;
        faction.selected = this.currentTab == Tab.FACTION;
        this.addButton(race);
        this.addButton(faction);

        recalculateLayout();
        clampScroll();
    }

    // =========================================================
    // ABA
    // =========================================================

    private void switchTab(Tab tab) {
        this.currentTab = tab;
        this.scrollOffset = 0;
        this.needsRebuild = true;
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

        int centerX = this.viewX + this.viewW / 2;
        int currentY = this.viewY + VIEW_MARGIN;

        for (Map.Entry<Integer, List<Skill>> entry : porNivel.entrySet()) {

            List<Skill> skillsDoNivel = entry.getValue();

            // se a linha for larga demais para a janela, aperta o espaço entre os nós
            int n = skillsDoNivel.size();
            int gap = n > 1
                    ? Math.min(HORIZONTAL_GAP, (this.viewW - 2 * VIEW_MARGIN - n * NODE_SIZE) / (n - 1))
                    : HORIZONTAL_GAP;
            int totalWidth = n * NODE_SIZE + Math.max(0, n - 1) * gap;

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

    /** Y (sem rolagem) do fim da árvore, já com a margem de baixo. */
    private int getTreeBottom() {

        int maxY = this.viewY;

        for (int[] pos : nodePositions.values()) {

            if (pos == null) {
                continue;
            }

            maxY = Math.max(maxY, pos[1] + NODE_SIZE);
        }

        return maxY + VIEW_MARGIN;
    }

    private int getMaxScroll() {
        return Math.max(0, getTreeBottom() - (this.viewY + this.viewH));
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

    private boolean inView(double mouseX, double mouseY) {
        return mouseX >= this.viewX && mouseX < this.viewX + this.viewW
                && mouseY >= this.viewY && mouseY < this.viewY + this.viewH;
    }

    private boolean nodeVisible(int drawY) {
        return drawY + NODE_SIZE > this.viewY && drawY < this.viewY + this.viewH;
    }

    // =========================================================
    // TICK
    // =========================================================

    @Override
    public void tick() {
        super.tick();

        if (StatusFrame.currentTheme() != this.theme) {
            this.theme = StatusFrame.currentTheme();
            this.needsRebuild = true;
        }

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

        this.lastMouseX = mouseX;
        this.lastMouseY = mouseY;
        this.hotkeyBindings = SkillHotkeys.currentBindings();

        int pontosDisponiveis = currentTab == Tab.RACE
                ? ClientStatsCache.skillPoints
                : ClientStatsCache.factionSkillPoints;

        String points = I18n.get("gui.eclipse.skill_tree.available_points", pontosDisponiveis);
        this.font.draw(matrixStack, points,
                this.viewX + this.viewW - this.font.width(points),
                this.frame.bodyTop() + 4,
                0xFFFFD34D);

        // área da árvore
        this.theme.drawPanel(matrixStack, this.viewX, this.viewY, this.viewW, this.viewH);

        boolean empty = !currentTreeSkills().iterator().hasNext();
        if (empty) {
            String key = currentTab == Tab.RACE ? "gui.eclipse.skill_tree.empty_race" : "gui.eclipse.skill_tree.empty_faction";
            int y = this.viewY + 10;
            for (net.minecraft.util.IReorderingProcessor line : this.font.split(new TranslationTextComponent(key), this.viewW - 20)) {
                this.font.draw(matrixStack, line, this.viewX + 10, y, this.theme.dim);
                y += 10;
            }
        }

        // tudo da árvore é cortado pela área visível
        double scale = this.minecraft.getWindow().getGuiScale();
        RenderSystem.enableScissor((int) ((this.viewX + 1) * scale),
                (int) (this.minecraft.getWindow().getHeight() - (this.viewY + this.viewH - 1) * scale),
                (int) ((this.viewW - 2) * scale), (int) ((this.viewH - 2) * scale));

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

            if (!nodeVisible(drawY)) {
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

            // Selo com o numero da tecla de habilidade (1..5) que dispara esta skill.
            Integer boundSlot = hotkeyBindings.get(skill.getId());
            if (boundSlot != null) {
                fill(matrixStack,
                        pos[0] + NODE_SIZE - 9,
                        drawY + NODE_SIZE - 10,
                        pos[0] + NODE_SIZE + 1,
                        drawY + NODE_SIZE + 1,
                        0xD0000000);
                this.font.drawShadow(matrixStack, String.valueOf(boundSlot),
                        pos[0] + NODE_SIZE - 6, drawY + NODE_SIZE - 9, 0xFFFFD700);
            }
        }

        RenderSystem.disableScissor();

        // barra de rolagem
        int maxScroll = getMaxScroll();
        if (maxScroll > 0) {
            int trackX = this.viewX + this.viewW - 5;
            int trackH = this.viewH - 8;
            fill(matrixStack, trackX, this.viewY + 4, trackX + 2, this.viewY + 4 + trackH, this.theme.barBg);
            int thumbH = Math.max(10, trackH * trackH / (trackH + maxScroll));
            int thumbY = this.viewY + 4 + (trackH - thumbH) * scrollOffset / maxScroll;
            fill(matrixStack, trackX, thumbY, trackX + 2, thumbY + thumbH, this.theme.accent);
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

        Skill hovered = skillAt(mouseX, mouseY);
        if (hovered != null) {
            renderComponentTooltip(
                    matrixStack,
                    buildTooltip(hovered),
                    mouseX,
                    mouseY
            );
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

        // Tecla de habilidade (so pra habilidades ativas ja desbloqueadas)
        if ((skill.getType() == SkillType.ACTIVE || skill.getType() == SkillType.TRANSFORMATION)
                && ClientStatsCache.unlockedSkills.contains(skill.getId())) {
            Integer boundSlot = hotkeyBindings.get(skill.getId());
            if (boundSlot != null) {
                lines.add(new StringTextComponent("\u00a76" + I18n.get("skill.eclipse.hotkey_bound") + " " + boundSlot
                        + (boundSlot == 1 ? " (" + I18n.get("skill.eclipse.hotkey_fixed") + ")" : "")));
            }
            if (!skill.getId().equals(SkillHotkeys.signatureId())) {
                lines.add(new StringTextComponent("\u00a77" + I18n.get("skill.eclipse.hotkey_hint")));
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
        if (!inView(mouseX, mouseY)) {
            return null;
        }
        for (Skill skill : currentTreeSkills()) {
            int[] pos = nodePositions.get(skill.getId());
            if (pos == null) {
                continue;
            }
            int drawY = pos[1] - scrollOffset;
            if (mouseX >= pos[0] && mouseX <= pos[0] + NODE_SIZE
                    && mouseY >= drawY && mouseY <= drawY + NODE_SIZE) {
                return skill;
            }
        }
        return null;
    }

    /** Teclas 2..5 (linha de numeros ou teclado numerico) -> slot 2..5; qualquer outra -> 0. */
    private static int slotForKey(int keyCode) {
        if (keyCode >= GLFW.GLFW_KEY_1 && keyCode <= GLFW.GLFW_KEY_5) {
            return keyCode - GLFW.GLFW_KEY_1 + 1;
        }
        if (keyCode >= GLFW.GLFW_KEY_KP_1 && keyCode <= GLFW.GLFW_KEY_KP_5) {
            return keyCode - GLFW.GLFW_KEY_KP_1 + 1;
        }
        return 0;
    }

    private void say(String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.displayClientMessage(new StringTextComponent(text), true);
        }
    }

    /**
     * Com o mouse sobre uma habilidade: 2..5 atribui a habilidade a essa tecla de habilidade;
     * Delete/Backspace remove a atribuicao (a tecla volta ao padrao). A tecla 1 e fixa.
     */
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        Skill hovered = skillAt(lastMouseX, lastMouseY);
        if (hovered != null) {
            int slot = slotForKey(keyCode);
            if (slot != 0) {
                say(SkillHotkeys.assign(slot, hovered.getId()));
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_DELETE || keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                say(SkillHotkeys.clear(hovered.getId()));
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    // =========================================================
    // CLIQUE
    // =========================================================

    @Override
    public boolean mouseClicked(
            double mouseX,
            double mouseY,
            int button) {

        Skill clicked = skillAt(mouseX, mouseY);

        if (clicked != null) {
            PacketHandler.INSTANCE.sendToServer(
                    new PacketUnlockSkill(clicked.getId())
            );
            return true;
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

        if (getMaxScroll() > 0) {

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