package com.soldierskull.eclipse.entity.npc.dialogue;

import com.soldierskull.eclipse.player.faction.FactionType;
import com.soldierskull.eclipse.player.stats.PlayerStats;
import com.soldierskull.eclipse.quests.Quest;
import com.soldierskull.eclipse.quests.QuestManager;
import com.soldierskull.eclipse.quests.QuestObjective;
import com.soldierskull.eclipse.quests.QuestObjectiveType;
import com.soldierskull.eclipse.quests.QuestRegistry;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.text.TranslationTextComponent;

/**
 * Opção de missões para NPCs de FACÇÃO (Cultistas): entregar -> em andamento -> aceitar,
 * filtrando pela facção exigida da quest e aceitando também missões REPETÍVEIS
 * (as de progressão sempre vêm antes das repetíveis). Versão por facção do RaceQuestMenu.
 */
public final class FactionQuestMenu {

    private FactionQuestMenu() {
    }

    /**
     * @param faction   facção das missões deste NPC
     * @param keyPrefix prefixo das chaves de lang do NPC (ex.: "dialogue.eclipse.cultist")
     */
    public static DialogueOption build(ServerPlayerEntity player, PlayerStats stats, FactionType faction, String keyPrefix) {
        // 1. Entregar missão concluída
        for (Quest quest : QuestRegistry.getAll()) {
            if (quest.getFactionRequirement() != faction) {
                continue;
            }
            if (stats.hasActiveQuest(quest.getId()) && QuestManager.canComplete(player, stats, quest.getId())) {
                String label = new TranslationTextComponent("dialogue.eclipse.quest.option.deliver", quest.getDisplayName()).getString();
                return new DialogueOption(label, (p, s) -> {
                    QuestManager.CompleteResult result = QuestManager.complete(p, s, quest.getId());
                    if (result == QuestManager.CompleteResult.OK) {
                        p.displayClientMessage(new TranslationTextComponent("message.eclipse.quest.delivered", quest.getDisplayName()), false);
                    }
                });
            }
        }

        // 2. Missão ativa em andamento
        for (Quest quest : QuestRegistry.getAll()) {
            if (quest.getFactionRequirement() != faction) {
                continue;
            }
            if (stats.hasActiveQuest(quest.getId())) {
                String label = new TranslationTextComponent("dialogue.eclipse.quest.option.in_progress", quest.getDisplayName()).getString();
                return new DialogueOption(label, (p, s) -> showStatus(p, s, quest));
            }
        }

        // 3. Aceitar nova missão (progressão primeiro, repetíveis depois)
        for (int pass = 0; pass < 2; pass++) {
            boolean repeatablePass = pass == 1;
            for (Quest quest : QuestRegistry.getAll()) {
                if (quest.getFactionRequirement() != faction || quest.isRepeatable() != repeatablePass) {
                    continue;
                }
                if (stats.hasActiveQuest(quest.getId())) {
                    continue;
                }
                if (stats.hasCompletedQuest(quest.getId()) && !quest.isRepeatable()) {
                    continue;
                }
                if (!quest.meetsRequirements(stats)) {
                    continue;
                }
                String label = new TranslationTextComponent("dialogue.eclipse.quest.option.accept", quest.getDisplayName()).getString();
                return new DialogueOption(label, (p, s) -> {
                    QuestManager.AcceptResult result = QuestManager.accept(s, quest.getId());
                    if (result == QuestManager.AcceptResult.OK) {
                        p.displayClientMessage(new TranslationTextComponent("message.eclipse.quest.accepted", quest.getDisplayName(), quest.getDescription()), false);
                    }
                });
            }
        }

        // 4. Nenhuma missão disponível
        return new DialogueOption(
                new TranslationTextComponent(keyPrefix + ".no_quest").getString(),
                (p, s) -> p.displayClientMessage(new TranslationTextComponent(keyPrefix + ".no_quest_response"), false));
    }

    private static void showStatus(ServerPlayerEntity p, PlayerStats s, Quest quest) {
        p.displayClientMessage(new TranslationTextComponent("message.eclipse.quest.status_header", quest.getDisplayName()), false);
        for (int i = 0; i < quest.getObjectives().size(); i++) {
            QuestObjective obj = quest.getObjectives().get(i);
            if (obj.getType() == QuestObjectiveType.KILL_MOB) {
                int prog = s.getQuestObjectiveProgress(quest.getId(), i);
                p.displayClientMessage(new TranslationTextComponent("message.eclipse.quest.progress_kill", obj.getDescription(), prog, obj.getRequiredAmount()), false);
            } else if (obj.getType() == QuestObjectiveType.COLLECT_ITEM) {
                int count = QuestManager.countItemInInventory(p, obj.getTargetId());
                p.displayClientMessage(new TranslationTextComponent("message.eclipse.quest.progress_collect", obj.getDescription(), count, obj.getRequiredAmount()), false);
            } else if (obj.getType() == QuestObjectiveType.COMPLETE_RITUAL) {
                int prog = s.getQuestObjectiveProgress(quest.getId(), i);
                p.displayClientMessage(new TranslationTextComponent("message.eclipse.quest.progress_ritual", obj.getDescription(), prog, obj.getRequiredAmount()), false);
            }
        }
    }
}
