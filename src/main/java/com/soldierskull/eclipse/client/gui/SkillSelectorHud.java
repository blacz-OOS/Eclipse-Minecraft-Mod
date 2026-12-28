package com.soldierskull.eclipse.client.gui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.soldierskull.eclipse.client.ClientStatsCache;
import com.soldierskull.eclipse.client.KeyInit;
import com.soldierskull.eclipse.network.PacketActivateSkill;
import com.soldierskull.eclipse.network.PacketHandler;
import com.soldierskull.eclipse.player.faction.FactionType;
import com.soldierskull.eclipse.player.race.RaceType;
import com.soldierskull.eclipse.skills.Skill;
import com.soldierskull.eclipse.skills.SkillOwnerType;
import com.soldierskull.eclipse.skills.SkillTree;
import com.soldierskull.eclipse.skills.SkillType;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.util.InputMappings;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/**
 * Seletor de habilidades ativas no canto inferior direito da tela.
 *
 *  - mostra, em carrossel, as miniaturas de todas as habilidades ativas/transformações já
 *    desbloqueadas da raça e da facção atuais; a selecionada fica grande e destacada no centro;
 *  - segurar a tecla de troca (padrão: Ctrl esquerdo) e rolar o scroll do mouse desliza o
 *    carrossel para a habilidade anterior/seguinte (o scroll não troca o slot da hotbar enquanto
 *    a tecla está pressionada);
 *  - a tecla de ativar (padrão: Alt esquerdo) usa a habilidade selecionada, com um pulso no ícone.
 *
 * As antigas 5 teclas de habilidade (G/H/J/V/B) foram aposentadas. Quem decide se a habilidade
 * pode mesmo ser usada continua sendo o servidor (SkillManager.activate); o cliente só manda o id.
 */
@Mod.EventBusSubscriber(modid = "eclipse", value = Dist.CLIENT)
public final class SkillSelectorHud {

    // ---- layout (pixels da GUI): meio círculo no canto inferior esquerdo ----
    private static final int MARGIN_LEFT = 6;
    private static final int MARGIN_BOTTOM = 6;
    private static final int RADIUS = 30;            // raio do arco onde ficam as miniaturas
    private static final int SIZE_SELECTED = 20;
    private static final int SIZE_SIDE = 13;
    private static final float STEP_DEG = 42.0F;     // ângulo entre miniaturas vizinhas
    private static final int VISIBLE_RADIUS = 2;     // quantas miniaturas de cada lado do selecionado
    private static final int DISC_RADIUS = RADIUS + SIZE_SELECTED / 2 + 5;

    // ---- cores ----
    private static final int GOLD = 0xFFD700;
    private static final int ORANGE = 0xFF8C1A;
    private static final int RED = 0xE04040;

    private static final long PULSE_MS = 320L;

    private static final Map<String, ResourceLocation> TEXTURES = new HashMap<>();

    private static String selectedId;
    private static float animPos = Float.NaN;   // posição animada (em índices da lista)
    private static long pulseStart = -10_000L;
    private static long lastFrameNanos = 0L;

    private SkillSelectorHud() {
    }

    // =========================================================
    // LISTA DE HABILIDADES
    // =========================================================

    /** Habilidades ativas/transformações desbloqueadas da raça e facção atuais, em ordem estável. */
    public static List<Skill> usableSkills() {
        // montar + ordenar a lista a cada chamada (várias por frame) era desperdício: 1x por tick de jogo
        Minecraft mc = Minecraft.getInstance();
        long now = mc.level == null ? -1L : mc.level.getGameTime();
        RaceType r = ClientStatsCache.getRace();
        FactionType f = ClientStatsCache.getFaction();
        if (cached != null && now == cachedTick && r == cachedRace && f == cachedFaction
                && ClientStatsCache.unlockedSkills.size() == cachedCount) {
            return cached;
        }
        cached = buildUsableSkills();
        cachedTick = now;
        cachedRace = r;
        cachedFaction = f;
        cachedCount = ClientStatsCache.unlockedSkills.size();
        return cached;
    }

    private static List<Skill> cached;
    private static long cachedTick = Long.MIN_VALUE;
    private static RaceType cachedRace;
    private static FactionType cachedFaction;
    private static int cachedCount = -1;

    private static List<Skill> buildUsableSkills() {
        List<Skill> out = new ArrayList<>();
        RaceType race = ClientStatsCache.getRace();
        FactionType faction = ClientStatsCache.getFaction();
        for (String id : ClientStatsCache.unlockedSkills) {
            Skill skill = SkillTree.find(id);
            if (skill == null) {
                continue;
            }
            if (skill.getType() != SkillType.ACTIVE && skill.getType() != SkillType.TRANSFORMATION) {
                continue;
            }
            boolean mine = skill.getOwnerType() == SkillOwnerType.RACE
                    ? skill.getRaceOwner() == race
                    : skill.getFactionOwner() == faction;
            if (mine) {
                out.add(skill);
            }
        }
        out.sort(Comparator
                .comparingInt((Skill s) -> s.getOwnerType().ordinal())
                .thenComparingInt(Skill::getRequiredLevel)
                .thenComparing(Skill::getId));
        return out;
    }

    private static int selectedIndex(List<Skill> list) {
        if (list.isEmpty()) {
            return -1;
        }
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId().equals(selectedId)) {
                return i;
            }
        }
        selectedId = list.get(0).getId();
        return 0;
    }

    // =========================================================
    // ENTRADA
    // =========================================================

    private static boolean isDown(KeyBinding binding) {
        if (binding == null || binding.getKey().getType() != InputMappings.Type.KEYSYM) {
            return false;
        }
        return InputMappings.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), binding.getKey().getValue());
    }

    /** Ctrl (ou a tecla configurada) + scroll: troca a habilidade selecionada. */
    @SubscribeEvent
    public static void onScroll(InputEvent.MouseScrollEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null || !isDown(KeyInit.cycleSkillKey)) {
            return;
        }
        List<Skill> list = usableSkills();
        if (list.isEmpty()) {
            return; // sem habilidades: deixa o scroll da hotbar funcionar normalmente
        }
        double delta = event.getScrollDelta();
        if (delta == 0.0D) {
            return;
        }
        int dir = delta > 0 ? -1 : 1;   // scroll para cima = anterior
        int idx = selectedIndex(list);
        idx = Math.floorMod(idx + dir, list.size());
        selectedId = list.get(idx).getId();
        event.setCanceled(true);        // não troca o item da hotbar
    }

    /** Alt (ou a tecla configurada): ativa a habilidade selecionada. */
    @SubscribeEvent
    public static void onKey(InputEvent.KeyInputEvent event) {
        if (event.getAction() != GLFW.GLFW_PRESS || KeyInit.activateSkillKey == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) {
            return;
        }
        if (KeyInit.activateSkillKey.getKey().getType() != InputMappings.Type.KEYSYM
                || event.getKey() != KeyInit.activateSkillKey.getKey().getValue()) {
            return;
        }
        activateSelected();
    }

    private static void activateSelected() {
        List<Skill> list = usableSkills();
        int idx = selectedIndex(list);
        if (idx < 0) {
            message("§cNenhuma habilidade ativa desbloqueada.");
            return;
        }
        Skill skill = list.get(idx);
        long cooldown = ClientStatsCache.getSkillCooldownSecondsRemaining(skill.getId());
        if (cooldown > 0 || cooldownRemainingMs(skill) > 0) {
            message("§cEm recarga: " + Math.max(1L, cooldown) + "s");
            return;
        }
        pulseStart = System.currentTimeMillis();
        PacketHandler.INSTANCE.sendToServer(new PacketActivateSkill(skill.getId()));
    }

    private static void message(String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.displayClientMessage(new StringTextComponent(text), true);
        }
    }

    // =========================================================
    // RENDER
    // =========================================================

    @SubscribeEvent
    public static void onRender(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) {
            return;
        }
        List<Skill> list = usableSkills();
        int n = list.size();
        if (n == 0) {
            animPos = Float.NaN;
            return;
        }
        int idx = selectedIndex(list);

        // ---- animação: desliza em círculo até o índice selecionado ----
        long now = System.nanoTime();
        float dt = lastFrameNanos == 0L ? 0.016F : Math.min(0.1F, (now - lastFrameNanos) / 1.0E9F);
        lastFrameNanos = now;
        if (Float.isNaN(animPos)) {
            animPos = idx;
        }
        float diff = wrap(idx - animPos, n);
        if (Math.abs(diff) < 0.002F) {
            animPos = idx;
        } else {
            animPos += diff * Math.min(1.0F, dt * 14.0F);
            animPos = (animPos % n + n) % n;
        }

        MatrixStack ms = event.getMatrixStack();
        FontRenderer font = mc.font;
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        int cx = MARGIN_LEFT + DISC_RADIUS;
        int cy = sh - MARGIN_BOTTOM;   // centro do arco = linha de base do meio círculo

        long nowMs = System.currentTimeMillis();
        float pulse = MathHelper.clamp((nowMs - pulseStart) / (float) PULSE_MS, 0.0F, 1.0F);
        boolean pulsing = pulse < 1.0F;

        // ---- fundo: meio disco translúcido com borda dourada (1 único desenho, em vez de ~140 fills) ----
        drawDisc(ms, cx, cy);

        // ---- miniaturas: as mais distantes primeiro, a selecionada por cima ----
        List<int[]> order = new ArrayList<>();   // {índice, distância*100}
        for (int i = 0; i < n; i++) {
            float d = wrap(i - animPos, n);
            if (Math.abs(d) <= VISIBLE_RADIUS + 0.6F) {
                order.add(new int[] { i, Math.round(d * 100.0F) });
            }
        }
        order.sort((a, b) -> Integer.compare(Math.abs(b[1]), Math.abs(a[1])));
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        for (int[] o : order) {
            float d = o[1] / 100.0F;
            float near = 1.0F - MathHelper.clamp(Math.abs(d), 0.0F, 1.0F);   // 1 = selecionada
            float size = SIZE_SIDE + (SIZE_SELECTED - SIZE_SIDE) * near;
            double ang = Math.toRadians(90.0D - d * STEP_DEG);   // selecionada no topo; seguintes à direita
            float alpha = MathHelper.clamp(1.0F - 0.30F * Math.abs(d), 0.2F, 1.0F);
            if (Math.abs(d) > VISIBLE_RADIUS) {
                alpha *= MathHelper.clamp(VISIBLE_RADIUS + 0.6F - Math.abs(d), 0.0F, 1.0F) / 0.6F;
            }
            if (pulsing && near > 0.5F) {
                size += 4.0F * MathHelper.sin(pulse * (float) Math.PI);
            }
            float sx = cx + (float) (RADIUS * Math.cos(ang));
            int sy = cy - (int) Math.round(RADIUS * Math.sin(ang));
            drawSlot(ms, font, list.get(o[0]), sx, sy, size, alpha, near);
        }

        // ---- onda do pulso de ativação (no topo do arco) ----
        if (pulsing) {
            float ring = SIZE_SELECTED + 4 + 12.0F * pulse;
            int a = (int) (200 * (1.0F - pulse));
            int py = cy - RADIUS;
            outline(ms, cx - ring / 2, py - ring / 2, cx + ring / 2, py + ring / 2, (a << 24) | ORANGE);
        }

        // ---- nome da habilidade e dica ----
        Skill sel = list.get(idx);
        String name = I18n.get(sel.getDisplayName());
        int nameColor = cooldownRemainingMs(sel) > 0 ? 0xAAAAAA : 0xFFFFFF;
        drawCentered(ms, font, name, cx, cy - DISC_RADIUS - 9, nameColor, 0.7F);
        String hint = keyName(KeyInit.cycleSkillKey) + "+Scroll / " + keyName(KeyInit.activateSkillKey);
        boolean held = isDown(KeyInit.cycleSkillKey);
        drawCentered(ms, font, hint, cx, cy - 9, held ? 0xFFD700 : 0x999999, 0.5F);
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }

    private static void drawSlot(MatrixStack ms, FontRenderer font, Skill skill, float cxf, int cy, float size, float alpha, float near) {
        int s = Math.round(size);
        int x = Math.round(cxf - s / 2.0F);
        int y = Math.round(cy - s / 2.0F);
        int a = (int) (255 * alpha);

        // moldura
        int border = near > 0.5F ? GOLD : 0x808080;
        boolean noEnergy = skill.getEnergyCost() > ClientStatsCache.commonEnergy;
        if (noEnergy && near > 0.5F) {
            border = RED;
        }
        AbstractGui.fill(ms, x - 2, y - 2, x + s + 2, y + s + 2, ((int) (a * 0.85F) << 24) | 0x101010);
        outline(ms, x - 2, y - 2, x + s + 2, y + s + 2, (a << 24) | border);

        // ícone 20x20 (escalado)
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, alpha);
        Minecraft.getInstance().getTextureManager().bind(textureOf(skill));
        AbstractGui.blit(ms, x, y, s, s, 0.0F, 0.0F, 20, 20, 20, 20);
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);

        // recarga: cortina escura que sobe/desce conforme o tempo restante
        long total = Math.max(1L, skill.getCooldownMillis());
        long remaining = cooldownRemainingMs(skill);
        if (remaining > 0L) {
            float frac = MathHelper.clamp(remaining / (float) total, 0.0F, 1.0F);
            int h = Math.round(s * frac);
            AbstractGui.fill(ms, x, y + s - h, x + s, y + s, ((int) (a * 0.65F) << 24) | 0x000000);
            if (near > 0.5F && s >= 18) {
                String secs = String.valueOf((remaining + 999L) / 1000L);
                Minecraft.getInstance().font.drawShadow(ms, secs, x + (s - Minecraft.getInstance().font.width(secs)) / 2.0F,
                        y + (s - 8) / 2.0F, 0xFFFFFF);
            }
        } else if (noEnergy) {
            AbstractGui.fill(ms, x, y, x + s, y + s, ((int) (a * 0.35F) << 24) | 0x800000);
        }
    }

    private static int[] discWidths;

    /** Meio disco + borda dourada, todos os quads num só buffer (1 draw call). */
    private static void drawDisc(MatrixStack ms, int cx, int cy) {
        if (discWidths == null) {
            discWidths = new int[DISC_RADIUS];
            for (int row = 0; row < DISC_RADIUS; row++) {
                discWidths[row] = (int) Math.round(Math.sqrt((double) DISC_RADIUS * DISC_RADIUS - (double) row * row));
            }
        }
        net.minecraft.client.renderer.BufferBuilder bb = net.minecraft.client.renderer.Tessellator.getInstance().getBuilder();
        net.minecraft.util.math.vector.Matrix4f m = ms.last().pose();
        RenderSystem.disableTexture();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        bb.begin(7, net.minecraft.client.renderer.vertex.DefaultVertexFormats.POSITION_COLOR);
        for (int row = 0; row < DISC_RADIUS; row++) {
            int w = discWidths[row];
            int y = cy - row - 1;
            quad(bb, m, cx - w, y, cx + w, y + 1, 0x66000000);
            quad(bb, m, cx - w, y, cx - w + 1, y + 1, 0x99FFD700);
            quad(bb, m, cx + w - 1, y, cx + w, y + 1, 0x99FFD700);
        }
        quad(bb, m, cx - DISC_RADIUS, cy, cx + DISC_RADIUS, cy + 1, 0x99FFD700);
        bb.end();
        net.minecraft.client.renderer.WorldVertexBufferUploader.end(bb);
        RenderSystem.enableTexture();
    }

    private static void quad(net.minecraft.client.renderer.BufferBuilder bb, net.minecraft.util.math.vector.Matrix4f m,
                             float x1, float y1, float x2, float y2, int argb) {
        float a = (argb >> 24 & 255) / 255.0F, r = (argb >> 16 & 255) / 255.0F,
                g = (argb >> 8 & 255) / 255.0F, bl = (argb & 255) / 255.0F;
        bb.vertex(m, x1, y2, 0.0F).color(r, g, bl, a).endVertex();
        bb.vertex(m, x2, y2, 0.0F).color(r, g, bl, a).endVertex();
        bb.vertex(m, x2, y1, 0.0F).color(r, g, bl, a).endVertex();
        bb.vertex(m, x1, y1, 0.0F).color(r, g, bl, a).endVertex();
    }

    // =========================================================
    // UTIL
    // =========================================================

    private static long cooldownRemainingMs(Skill skill) {
        Long end = ClientStatsCache.skillCooldowns.get(skill.getId());
        if (end == null) {
            return 0L;
        }
        return Math.max(0L, end - System.currentTimeMillis());
    }

    /** Distância circular com sinal, em (-n/2, n/2]. */
    private static float wrap(float d, int n) {
        float half = n / 2.0F;
        d = ((d % n) + n) % n;
        return d > half ? d - n : d;
    }

    private static void outline(MatrixStack ms, float x1, float y1, float x2, float y2, int color) {
        int ax = Math.round(x1), ay = Math.round(y1), bx = Math.round(x2), by = Math.round(y2);
        AbstractGui.fill(ms, ax, ay, bx, ay + 1, color);
        AbstractGui.fill(ms, ax, by - 1, bx, by, color);
        AbstractGui.fill(ms, ax, ay, ax + 1, by, color);
        AbstractGui.fill(ms, bx - 1, ay, bx, by, color);
    }

    private static void drawCentered(MatrixStack ms, FontRenderer font, String text, int cx, int y, int color, float scale) {
        ms.pushPose();
        ms.translate(cx, y, 0);
        ms.scale(scale, scale, 1.0F);
        font.drawShadow(ms, text, -font.width(text) / 2.0F, 0, color);
        ms.popPose();
    }

    private static String keyName(KeyBinding binding) {
        return binding == null ? "?" : binding.getTranslatedKeyMessage().getString();
    }

    private static ResourceLocation textureOf(Skill skill) {
        return TEXTURES.computeIfAbsent(skill.getId(), id -> new ResourceLocation("eclipse",
                "textures/gui/skills/" + textureFolder(skill) + "/" + skill.getTextureName() + ".png"));
    }

    /** Mesma regra de pastas da SkillTreeScreen. */
    private static String textureFolder(Skill skill) {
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
}
