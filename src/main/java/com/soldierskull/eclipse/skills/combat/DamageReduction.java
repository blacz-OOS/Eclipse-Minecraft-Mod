package com.soldierskull.eclipse.skills.combat;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import com.soldierskull.eclipse.player.stats.PlayerStats;
import net.minecraft.entity.LivingEntity;

/**
 * Habilidades de "RESISTENCIA xN" como REDUCAO DIRETA DE DANO.
 *
 * Antes, "resistencia x2" virava um multiplicador na attribute ARMOR. Isso nao
 * funcionava de verdade: multiplicar armadura 0 da 0 (sem equipamento a skill
 * nao fazia nada) e a armadura ainda e limitada pela formula do Minecraft.
 *
 * Agora "resistencia xN" significa: o jogador recebe 1/N do dano.
 *   x2 = metade do dano, x3 = um terco, x6 = um sexto...
 * Varias fontes se multiplicam (N total = N1 * N2 * ...), mas o dano final
 * nunca fica abaixo de (1 - MAX_REDUCTION) do original, pra empilhar skills
 * nao virar imortalidade (mesma ideia do teto de armadura do Minecraft).
 *
 * N menor que 1 (Furia Lunar em lua nova: 0.5) AUMENTA o dano recebido, igual
 * ao que a armadura multiplicada por 0.5 fazia antes.
 *
 * Fontes PERMANENTES (skills passivas): ver {@link #permanentResistance}.
 * Fontes TEMPORARIAS (skills ativas): {@link #applyTimed}.
 * O desconto e aplicado em CombatEvents (LivingHurtEvent), antes da armadura
 * e dos efeitos de pocao do Minecraft - os dois continuam valendo por cima.
 */
public final class DamageReduction {

    /** Teto da reducao total: o jogador sempre recebe pelo menos 15% do dano (deixa o x6 da Ascensao Vampirica valer 1/6). */
    public static final float MAX_REDUCTION = 0.85F;

    private static final class Entry {
        final double multiplier;
        final long expireAtMillis;

        Entry(double multiplier, long expireAtMillis) {
            this.multiplier = multiplier;
            this.expireAtMillis = expireAtMillis;
        }
    }

    /** jogadorId -> (chave da fonte -> resistencia temporaria). */
    private static final Map<UUID, Map<String, Entry>> TIMED = new HashMap<>();

    private DamageReduction() {
    }

    /**
     * Liga uma resistencia xN por {@code durationMillis}. Reativar a mesma
     * {@code key} substitui a anterior (nao empilha consigo mesma).
     */
    public static void applyTimed(LivingEntity entity, String key, double resistanceMultiplier, long durationMillis) {
        TIMED.computeIfAbsent(entity.getUUID(), k -> new HashMap<>())
                .put(key, new Entry(resistanceMultiplier, System.currentTimeMillis() + durationMillis));
    }

    public static void clearAll(UUID playerId) {
        TIMED.remove(playerId);
    }

    /** Resistencia total das skills PASSIVAS desbloqueadas (produto de todas). */
    public static double permanentResistance(PlayerStats stats) {
        double total = 1.0D;
        if (stats.hasUnlockedSkill("lobisomem_pele_de_ferro")) {
            total *= 2.5D;
        }
        if (stats.hasUnlockedSkill("lobisomem_predador_alfa")) {
            total *= 2.0D;
        }
        return total;
    }

    /** Resistencia total das fontes temporarias ainda ativas (limpa as vencidas). */
    private static double timedResistance(UUID playerId) {
        Map<String, Entry> map = TIMED.get(playerId);
        if (map == null) {
            return 1.0D;
        }
        long now = System.currentTimeMillis();
        double total = 1.0D;
        Iterator<Entry> it = map.values().iterator();
        while (it.hasNext()) {
            Entry e = it.next();
            if (now >= e.expireAtMillis) {
                it.remove();
            } else {
                total *= e.multiplier;
            }
        }
        if (map.isEmpty()) {
            TIMED.remove(playerId);
        }
        return total;
    }

    /** Aplica a resistencia total (permanente x temporaria) ao dano recebido. */
    public static float reduce(float amount, UUID playerId, PlayerStats stats) {
        double resistance = permanentResistance(stats) * timedResistance(playerId);
        if (Math.abs(resistance - 1.0D) < 1.0E-9D) {
            return amount;
        }
        double factor = 1.0D / resistance;
        // teto da reducao (so vale quando reduz; N < 1 aumenta o dano sem limite extra)
        factor = Math.max(factor, 1.0D - MAX_REDUCTION);
        return (float) (amount * factor);
    }
}
