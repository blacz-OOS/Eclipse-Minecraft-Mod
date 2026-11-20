package com.soldierskull.eclipse.entity.npc.hunter;

import java.util.ArrayList;
import java.util.List;

import com.soldierskull.eclipse.entity.npc.dialogue.DialogueOption;
import com.soldierskull.eclipse.entity.npc.dialogue.NPCDialogue;
import com.soldierskull.eclipse.entity.npc.dialogue.NpcScreens;
import com.soldierskull.eclipse.player.stats.PlayerStats;
import com.soldierskull.eclipse.player.stats.ReputationFaction;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.text.TranslationTextComponent;

public final class HunterDialogue {

    public static final String NPC_ID = "hunter";

    private HunterDialogue() {
    }

    public static void register() {
        NPCDialogue.register(NPC_ID, HunterDialogue::buildMenu);
    }

    private static List<DialogueOption> buildMenu(ServerPlayerEntity player, PlayerStats stats) {
        List<DialogueOption> options = new ArrayList<>();

        options.add(new DialogueOption(
                new TranslationTextComponent("dialogue.eclipse.hunter.who_option"),
                (p, s) -> NpcScreens.say(p, new TranslationTextComponent("dialogue.eclipse.hunter.who_response"))));

        options.add(new DialogueOption(
                new TranslationTextComponent("dialogue.eclipse.hunter.reputation_option"),
                (p, s) -> NpcScreens.say(p, new TranslationTextComponent("dialogue.eclipse.hunter.reputation_response", s.getReputation(ReputationFaction.HUNTERS)))));

        options.add(new DialogueOption(
                new TranslationTextComponent("dialogue.eclipse.hunter.shop_option"),
                (p, s) -> NpcScreens.say(p, new TranslationTextComponent("dialogue.eclipse.hunter.shop_response"))));

        return options;
    }
}
