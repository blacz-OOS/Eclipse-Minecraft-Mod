package com.soldierskull.eclipse.entity.npc.werewolf;

import java.util.ArrayList;
import java.util.List;

import com.soldierskull.eclipse.entity.npc.dialogue.DialogueOption;
import com.soldierskull.eclipse.entity.npc.dialogue.NPCDialogue;
import com.soldierskull.eclipse.player.stats.AffinityType;
import com.soldierskull.eclipse.player.stats.PlayerStats;
import com.soldierskull.eclipse.player.stats.PlayerStatsProvider;
import com.soldierskull.eclipse.player.stats.ReputationFaction;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.text.TranslationTextComponent;

/**
 * Dialogo do Lobisomem humanoide. Exige Afinidade Lupina >= {@link #MIN_AFFINITY};
 * abaixo disso o menu so tem uma resposta de recusa (o NPCInteractionHandler
 * ja barra antes, mas o menu e reconstruido a cada clique do comando
 * /eclipsenpc, entao a checagem tambem vive aqui).
 */
public final class WerewolfDialogue {

    public static final String NPC_ID = "werewolf";
    public static final int MIN_AFFINITY = 15;
    /** Afinidade necessaria para o Presente da Lua. */
    public static final int GIFT_AFFINITY = 40;
    private static final long GIFT_COOLDOWN_TICKS = 24000L; // 1 dia
    private static final String GIFT_KEY = "EclipseWerewolfGift";

    private WerewolfDialogue() {
    }

    public static void register() {
        NPCDialogue.register(NPC_ID, "Matilha da Lua", WerewolfDialogue::buildMenu);
    }

    /** Afinidade vampirica atual do jogador (0 se nao houver capability). */
    public static int affinityOf(PlayerEntity player) {
        return player.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP)
                .map(s -> s.getAffinity(AffinityType.LUPINE)).orElse(0);
    }

    public static boolean canTalk(PlayerEntity player) {
        return affinityOf(player) >= MIN_AFFINITY;
    }

    private static List<DialogueOption> buildMenu(ServerPlayerEntity player, PlayerStats stats) {
        List<DialogueOption> options = new ArrayList<>();

        if (stats.getAffinity(AffinityType.LUPINE) < MIN_AFFINITY) {
            options.add(new DialogueOption(
                    new TranslationTextComponent("dialogue.eclipse.werewolf.refuse_option").getString(),
                    (p, s) -> p.displayClientMessage(new TranslationTextComponent("dialogue.eclipse.werewolf.refuse", MIN_AFFINITY), false)));
            return options;
        }

        options.add(new DialogueOption(
                new TranslationTextComponent("dialogue.eclipse.werewolf.who_option").getString(),
                (p, s) -> p.displayClientMessage(new TranslationTextComponent("dialogue.eclipse.werewolf.who_response"), false)));

        options.add(com.soldierskull.eclipse.entity.npc.dialogue.RaceQuestMenu.build(
                player, stats, com.soldierskull.eclipse.player.race.RaceType.WEREWOLF, "dialogue.eclipse.werewolf"));

        options.add(new DialogueOption(
                new TranslationTextComponent("dialogue.eclipse.werewolf.affinity_option").getString(),
                (p, s) -> p.displayClientMessage(
                        new TranslationTextComponent("dialogue.eclipse.werewolf.affinity_response", s.getAffinity(AffinityType.LUPINE)), false)));

        options.add(new DialogueOption(
                new TranslationTextComponent("dialogue.eclipse.werewolf.reputation_option").getString(),
                (p, s) -> p.displayClientMessage(
                        new TranslationTextComponent("dialogue.eclipse.werewolf.reputation_response", s.getReputation(ReputationFaction.WEREWOLFS)), false)));

        options.add(new DialogueOption(
                new TranslationTextComponent("dialogue.eclipse.werewolf.rivals_option").getString(),
                (p, s) -> p.displayClientMessage(new TranslationTextComponent("dialogue.eclipse.werewolf.rivals_response"), false)));

        if (stats.getAffinity(AffinityType.LUPINE) >= GIFT_AFFINITY) {
            options.add(new DialogueOption(
                    new TranslationTextComponent("dialogue.eclipse.werewolf.gift_option").getString(),
                    WerewolfDialogue::giveGift));
        }
        return options;
    }

    private static void giveGift(ServerPlayerEntity player, PlayerStats stats) {
        long now = player.level.getGameTime();
        long last = player.getPersistentData().contains(GIFT_KEY) ? player.getPersistentData().getLong(GIFT_KEY) : -GIFT_COOLDOWN_TICKS;
        if (now - last < GIFT_COOLDOWN_TICKS) {
            player.displayClientMessage(new TranslationTextComponent("dialogue.eclipse.werewolf.gift_wait"), false);
            return;
        }
        player.getPersistentData().putLong(GIFT_KEY, now);
        player.addEffect(new EffectInstance(Effects.DAMAGE_BOOST, 2400, 0));
        player.addEffect(new EffectInstance(Effects.JUMP, 2400, 0));
        player.addEffect(new EffectInstance(Effects.REGENERATION, 400, 0));
        player.displayClientMessage(new TranslationTextComponent("dialogue.eclipse.werewolf.gift_response"), false);
    }
}
