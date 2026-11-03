package com.soldierskull.eclipse.skills;

import java.util.Comparator;
import java.util.List;

import com.soldierskull.eclipse.entity.supernatural.ISupernaturalMob;
import com.soldierskull.eclipse.entity.supernatural.SupernaturalEntities;
import com.soldierskull.eclipse.player.stats.PlayerStats;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.server.ServerWorld;

/**
 * Passivas que estavam registradas na arvore SEM nenhuma logica em lugar
 * nenhum do projeto (nem SkillEffect, nem evento): Instinto Bestial,
 * Conhecimento Proibido, Olho do Abismo - mais a reaplicacao da Visao
 * Noturna (o efeito de pocao some ao morrer ou beber leite).
 *
 * As Regeneracoes Sanguinea/Superior NAO ficam aqui: pela descricao elas
 * dobram a cura da Garrafa de Sangue Vampirico (ver SkillTickEvents).
 *
 * Chamado 1x por segundo por jogador (ver SkillTickEvents).
 *
 * Os alcances oficiais estao nas constantes abaixo.
 */
public final class SkillPassiveEvents {

    /** Instinto Bestial: raio em que as criaturas proximas sao percebidas. */
    private static final double INSTINTO_RAIO = 16.0D;
    /** Instinto Bestial: maximo de criaturas marcadas por segundo (as mais proximas), pra nao poluir a tela perto de fazendas. */
    private static final int INSTINTO_MAX_CRIATURAS = 24;
    /** Olho do Abismo: raio de deteccao de sobrenaturais (atravessa paredes). */
    private static final double OLHO_RAIO = 32.0D;
    /** Conhecimento Proibido: alcance da identificacao ao mirar. */
    private static final double CONHECIMENTO_ALCANCE = 16.0D;

    private SkillPassiveEvents() {
    }

    public static void tickSecond(ServerPlayerEntity player, PlayerStats stats) {
        if (!SkillUtil.throttle("passives:" + player.getUUID(), player.level.getGameTime(), 19)) {
            return;
        }

        // Visao Noturna (Vampiro) e Olho do Abismo (Cultista): efeito permanente, reaplicado se sumir
        if (stats.hasUnlockedSkill("vampiro_visao_noturna") || stats.hasUnlockedSkill("cultistas_olho_do_abismo")) {
            keepNightVision(player);
        }

        // ---- Lobisomem ----
        if (stats.hasUnlockedSkill("lobisomem_instinto_bestial")) {
            instintoBestial(player);
        }

        // ---- Cultista ----
        if (stats.hasUnlockedSkill("cultistas_conhecimento_proibido")) {
            conhecimentoProibido(player);
        }
        if (stats.hasUnlockedSkill("cultistas_olho_do_abismo")) {
            olhoDoAbismo(player);
        }
    }

    private static void keepNightVision(ServerPlayerEntity player) {
        EffectInstance current = player.getEffect(Effects.NIGHT_VISION);
        // abaixo de ~10s a visao noturna comeca a piscar; repoe antes disso
        if (current == null || current.getDuration() < 400) {
            player.addEffect(new EffectInstance(Effects.NIGHT_VISION, 999_999, 0, false, false));
        }
    }

    /**
     * Instinto Bestial: "permite perceber criaturas proximas". Mostra uma marca sobre cada criatura
     * (ate INSTINTO_MAX_CRIATURAS, as mais proximas) num raio de 16 blocos, atravessando paredes
     * e visivel so para o jogador: vermelha para hostis, verde para as demais.
     */
    private static void instintoBestial(ServerPlayerEntity player) {
        ServerWorld world = (ServerWorld) player.level;
        List<LivingEntity> near = world.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(INSTINTO_RAIO),
                e -> e != player && e.isAlive() && !(e instanceof PlayerEntity) && !e.isInvisible());
        near.sort(Comparator.comparingDouble(player::distanceToSqr));

        int shown = 0;
        for (LivingEntity e : near) {
            if (shown++ >= INSTINTO_MAX_CRIATURAS) {
                break;
            }
            world.sendParticles(player,
                    e instanceof IMob ? ParticleTypes.ANGRY_VILLAGER : ParticleTypes.HAPPY_VILLAGER, true,
                    e.getX(), e.getY() + e.getBbHeight() + 0.4D, e.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    /** Conhecimento Proibido: ao mirar numa criatura sobrenatural do Eclipse, mostra nome, rank e origem. */
    private static void conhecimentoProibido(ServerPlayerEntity player) {
        LivingEntity looked = VampireSkillEffects.raytraceEntity(player, CONHECIMENTO_ALCANCE);
        if (looked instanceof ISupernaturalMob) {
            ISupernaturalMob mob = (ISupernaturalMob) looked;
            String text = looked.getType().getDescription().getString()
                    + " \u00b7 " + mob.getSupernaturalRank().name()
                    + " \u00b7 " + mob.getSupernaturalOrigin().name();
            player.displayClientMessage(new StringTextComponent("\u00a75" + text), true);
        }
    }

    /** Olho do Abismo: marca (atravessando paredes) toda criatura sobrenatural num raio de 32 blocos. */
    private static void olhoDoAbismo(ServerPlayerEntity player) {
        ServerWorld world = (ServerWorld) player.level;
        List<LivingEntity> nearby = world.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(OLHO_RAIO),
                e -> e != player && e.isAlive() && SupernaturalEntities.isSupernatural(e));
        for (LivingEntity e : nearby) {
            world.sendParticles(player, ParticleTypes.END_ROD, true,
                    e.getX(), e.getY() + e.getBbHeight() + 0.6D, e.getZ(), 2, 0.05D, 0.2D, 0.05D, 0.0D);
        }
    }
}
