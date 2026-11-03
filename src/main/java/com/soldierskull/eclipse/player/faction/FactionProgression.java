package com.soldierskull.eclipse.player.faction;

import java.util.EnumMap;
import java.util.NavigableMap;
import java.util.TreeMap;

import com.soldierskull.eclipse.player.race.RaceProgression;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

/**
 * Lógica PURA de progressão de facção - mesmo papel que
 * {@link RaceProgression} tem para raça, mesmo padrão de implementação.
 * Quem guarda o nível/XP de facção de cada jogador é PlayerStats.
 */
public final class FactionProgression {

    /** Nível de facção máximo (regra 7 do doc: 1-12, igual à raça). */
    public static final int MAX_FACTION_LEVEL = 12;

    private static final EnumMap<FactionType, NavigableMap<Integer, String>> RANKS = new EnumMap<>(FactionType.class);

    static {
        NavigableMap<Integer, String> hunters = new TreeMap<>();
        hunters.put(1, "recruit");
        hunters.put(3, "soldier");
        hunters.put(5, "exorcist");
        hunters.put(7, "master");
        hunters.put(12, "grandmaster");
        RANKS.put(FactionType.HUNTERS, hunters);

        NavigableMap<Integer, String> cultists = new TreeMap<>();
        cultists.put(1, "initiate");
        cultists.put(3, "cultist");
        cultists.put(5, "bishop");
        cultists.put(7, "archbishop");
        cultists.put(12, "leader");
        RANKS.put(FactionType.CULTISTS, cultists);

        // NENHUMA intencionalmente sem tabela: getRank() retorna null.
    }

    private FactionProgression() {
    }

    /** Nome do rank de facção, traduzível (chave rank.eclipse.&lt;facção&gt;.&lt;id&gt; no lang), ou null se NENHUMA. */
    public static ITextComponent getRank(FactionType faction, int factionLevel) {
        NavigableMap<Integer, String> table = RANKS.get(faction);
        if (table == null) {
            return null;
        }
        int clamped = Math.max(1, Math.min(MAX_FACTION_LEVEL, factionLevel));
        return new TranslationTextComponent("rank.eclipse." + faction.name().toLowerCase() + "." + table.floorEntry(clamped).getValue());
    }

    /**
     * Curva de XP de facção: reaproveita a mesma curva exponencial da raça,
     * mantendo os dois sistemas consistentes.
     */
    public static int getMaxXpFor(int factionLevel) {
        return RaceProgression.getMaxXpFor(factionLevel);
    }
}
