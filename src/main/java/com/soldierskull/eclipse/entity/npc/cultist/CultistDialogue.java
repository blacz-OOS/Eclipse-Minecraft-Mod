package com.soldierskull.eclipse.entity.npc.cultist;

import java.util.ArrayList;
import java.util.List;

import com.soldierskull.eclipse.entity.npc.dialogue.DialogueOption;
import com.soldierskull.eclipse.entity.npc.dialogue.NPCDialogue;
import com.soldierskull.eclipse.player.faction.FactionType;
import com.soldierskull.eclipse.quests.Quest;
import com.soldierskull.eclipse.quests.QuestManager;
import com.soldierskull.eclipse.quests.QuestObjective;
import com.soldierskull.eclipse.quests.QuestObjectiveType;
import com.soldierskull.eclipse.quests.QuestRegistry;
import com.soldierskull.eclipse.player.stats.PlayerStats;
import com.soldierskull.eclipse.player.stats.ReputationFaction;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.text.TranslationTextComponent;

public final class CultistDialogue {

    public static final String NPC_ID = "cultist";

    private CultistDialogue() {
    }

    public static void register() {
        NPCDialogue.register(NPC_ID, "Circle of the Abyss", CultistDialogue::buildMenu);
    }

    private static List<DialogueOption> buildMenu(ServerPlayerEntity player, PlayerStats stats) {
        List<DialogueOption> options = new ArrayList<>();

        options.add(new DialogueOption(
                new TranslationTextComponent("dialogue.eclipse.cultist.who_option").getString(),
                (p, s) -> p.displayClientMessage(new TranslationTextComponent("dialogue.eclipse.cultist.who_response"), false)));

        options.add(buildQuestOption(player, stats));

        options.add(new DialogueOption(
                new TranslationTextComponent("dialogue.eclipse.cultist.reputation_option").getString(),
                (p, s) -> p.displayClientMessage(
                        new TranslationTextComponent("dialogue.eclipse.cultist.reputation_response", s.getReputation(ReputationFaction.CULTISTS)), false)));

        options.add(new DialogueOption(
                new TranslationTextComponent("dialogue.eclipse.cultist.rites_option").getString(),
                (p, s) -> p.displayClientMessage(new TranslationTextComponent("dialogue.eclipse.cultist.rites_response"), false)));

        return options;
    }

    private static DialogueOption buildQuestOption(ServerPlayerEntity player, PlayerStats stats) {
        // Entregar -> em andamento -> aceitar (inclui missões repetíveis); logica compartilhada em FactionQuestMenu.
        return com.soldierskull.eclipse.entity.npc.dialogue.FactionQuestMenu.build(
                player, stats, FactionType.CULTISTS, "dialogue.eclipse.cultist");
    }
}