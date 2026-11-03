package com.soldierskull.eclipse.entity.npc.hunter;

import java.util.ArrayList;
import java.util.List;

import com.soldierskull.eclipse.entity.npc.dialogue.DialogueOption;
import com.soldierskull.eclipse.entity.npc.dialogue.FactionQuestMenu;
import com.soldierskull.eclipse.entity.npc.dialogue.NPCDialogue;
import com.soldierskull.eclipse.player.faction.FactionType;
import com.soldierskull.eclipse.player.stats.PlayerStats;
import com.soldierskull.eclipse.player.stats.ReputationFaction;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.text.TranslationTextComponent;

public final class HunterDialogue {

    public static final String NPC_ID = "hunter";

    private HunterDialogue() {
    }

    public static void register() {
        NPCDialogue.register(NPC_ID, "Guarnição de Caçadores", HunterDialogue::buildMenu);
    }

    private static List<DialogueOption> buildMenu(ServerPlayerEntity player, PlayerStats stats) {
        List<DialogueOption> options = new ArrayList<>();

        options.add(new DialogueOption(
                new TranslationTextComponent("dialogue.eclipse.hunter.who_option").getString(),
                (p, s) -> p.displayClientMessage(new TranslationTextComponent("dialogue.eclipse.hunter.who_response"), false)));

        options.add(buildQuestOption(player, stats));

        options.add(new DialogueOption(
                new TranslationTextComponent("dialogue.eclipse.hunter.reputation_option").getString(),
                (p, s) -> p.displayClientMessage(
                        new TranslationTextComponent("dialogue.eclipse.hunter.reputation_response", s.getReputation(ReputationFaction.HUNTERS)), false)));

        options.add(new DialogueOption(
                new TranslationTextComponent("dialogue.eclipse.hunter.shop_option").getString(),
                (p, s) -> p.displayClientMessage(new TranslationTextComponent("dialogue.eclipse.hunter.shop_response"), false)));

        return options;
    }

    /** Missões da facção: entregar -> em andamento -> aceitar (progressão primeiro, repetíveis depois). Ver FactionQuestMenu. */
    private static DialogueOption buildQuestOption(ServerPlayerEntity player, PlayerStats stats) {
        return FactionQuestMenu.build(player, stats, FactionType.HUNTERS, "dialogue.eclipse.hunter");
    }
}
