package com.soldierskull.eclipse.entity.npc.cultist;

import java.util.ArrayList;
import java.util.List;

import com.soldierskull.eclipse.entity.npc.dialogue.DialogueOption;
import com.soldierskull.eclipse.entity.npc.dialogue.NPCDialogue;
import com.soldierskull.eclipse.entity.npc.dialogue.NpcScreens;
import com.soldierskull.eclipse.player.stats.PlayerStats;
import com.soldierskull.eclipse.player.stats.ReputationFaction;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.text.TranslationTextComponent;

public final class CultistDialogue {

    public static final String NPC_ID = "cultist";

    private CultistDialogue() {
    }

    public static void register() {
        NPCDialogue.register(NPC_ID, CultistDialogue::buildMenu);
    }

    private static List<DialogueOption> buildMenu(ServerPlayerEntity player, PlayerStats stats) {
        List<DialogueOption> options = new ArrayList<>();

        options.add(new DialogueOption(
                new TranslationTextComponent("dialogue.eclipse.cultist.who_option"),
                (p, s) -> NpcScreens.say(p, new TranslationTextComponent("dialogue.eclipse.cultist.who_response"))));

        options.add(new DialogueOption(
                new TranslationTextComponent("dialogue.eclipse.cultist.reputation_option"),
                (p, s) -> NpcScreens.say(p, new TranslationTextComponent("dialogue.eclipse.cultist.reputation_response", s.getReputation(ReputationFaction.CULTISTS)))));

        options.add(new DialogueOption(
                new TranslationTextComponent("dialogue.eclipse.cultist.rites_option"),
                (p, s) -> NpcScreens.say(p, new TranslationTextComponent("dialogue.eclipse.cultist.rites_response"))));

        return options;
    }
}
