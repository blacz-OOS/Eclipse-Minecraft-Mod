package com.soldierskull.eclipse.entity.npc.dialogue;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.soldierskull.eclipse.player.stats.PlayerStats;

import net.minecraft.entity.player.ServerPlayerEntity;

/**
 * Registro dos ASSUNTOS de conversa de cada NPC (Etapa 3). A interface (tela com abas
 * Conversa / Missões / Informações) é montada por {@link NpcScreens}; este registro só guarda,
 * por "npcId" (ex.: "hunter", "cultist"), o {@link MenuBuilder} que gera os assuntos.
 *
 * O builder roda de novo a cada abertura/atualização da tela - nunca há um "menu salvo": ele é
 * sempre reconstruído a partir do estado atual do jogador. Missões NÃO fazem parte dos assuntos:
 * elas têm aba própria (ver {@link NpcScreens}).
 */
public final class NPCDialogue {

    @FunctionalInterface
    public interface MenuBuilder {
        List<DialogueOption> build(ServerPlayerEntity player, PlayerStats stats);
    }

    private static final Map<String, MenuBuilder> BUILDERS = new HashMap<>();

    private NPCDialogue() {
    }

    public static void register(String npcId, MenuBuilder builder) {
        BUILDERS.put(npcId, builder);
    }

    /** Assuntos de conversa atuais do jogador com este NPC (lista vazia se o NPC não existe). */
    public static List<DialogueOption> topics(ServerPlayerEntity player, PlayerStats stats, String npcId) {
        MenuBuilder builder = BUILDERS.get(npcId);
        return builder == null ? Collections.<DialogueOption>emptyList() : builder.build(player, stats);
    }

    /** Executa o assunto de índice {@code index} (ignora índice inválido). */
    public static void runTopic(ServerPlayerEntity player, PlayerStats stats, String npcId, int index) {
        List<DialogueOption> options = topics(player, stats, npcId);
        if (index < 0 || index >= options.size()) {
            return;
        }
        options.get(index).getAction().run(player, stats);
    }
}
