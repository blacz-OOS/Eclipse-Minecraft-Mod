package com.soldierskull.eclipse.entity.npc.vampire;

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
 * Dialogo do Duque Vampiro. Exige Afinidade Vampirica >= {@link #MIN_AFFINITY};
 * abaixo disso o menu so tem uma resposta de recusa (o NPCInteractionHandler
 * ja barra antes, mas o menu e reconstruido a cada clique do comando
 * /eclipsenpc, entao a checagem tambem vive aqui).
 */
public final class VampireDukeDialogue {

    public static final String NPC_ID = "vampire_duke";
    public static final int MIN_AFFINITY = 15;
    /** Afinidade necessaria para o Presente Noturno. */
    public static final int GIFT_AFFINITY = 40;
    private static final long GIFT_COOLDOWN_TICKS = 24000L; // 1 dia
    private static final String GIFT_KEY = "EclipseVampireDukeGift";

    private VampireDukeDialogue() {
    }

    public static void register() {
        NPCDialogue.register(NPC_ID, "Duque da Noite Eterna", VampireDukeDialogue::buildMenu);
    }

    /** Afinidade vampirica atual do jogador (0 se nao houver capability). */
    public static int affinityOf(PlayerEntity player) {
        return player.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP)
                .map(s -> s.getAffinity(AffinityType.VAMPIRIC)).orElse(0);
    }

    public static boolean canTalk(PlayerEntity player) {
        return affinityOf(player) >= MIN_AFFINITY;
    }

    private static List<DialogueOption> buildMenu(ServerPlayerEntity player, PlayerStats stats) {
        List<DialogueOption> options = new ArrayList<>();

        if (stats.getAffinity(AffinityType.VAMPIRIC) < MIN_AFFINITY) {
            options.add(new DialogueOption(
                    new TranslationTextComponent("dialogue.eclipse.vampire_duke.refuse_option").getString(),
                    (p, s) -> p.displayClientMessage(new TranslationTextComponent("dialogue.eclipse.vampire_duke.refuse", MIN_AFFINITY), false)));
            return options;
        }

        options.add(new DialogueOption(
                new TranslationTextComponent("dialogue.eclipse.vampire_duke.who_option").getString(),
                (p, s) -> p.displayClientMessage(new TranslationTextComponent("dialogue.eclipse.vampire_duke.who_response"), false)));

        options.add(com.soldierskull.eclipse.entity.npc.dialogue.RaceQuestMenu.build(
                player, stats, com.soldierskull.eclipse.player.race.RaceType.VAMPIRE, "dialogue.eclipse.vampire_duke"));

        options.add(new DialogueOption(
                new TranslationTextComponent("dialogue.eclipse.vampire_duke.affinity_option").getString(),
                (p, s) -> p.displayClientMessage(
                        new TranslationTextComponent("dialogue.eclipse.vampire_duke.affinity_response", s.getAffinity(AffinityType.VAMPIRIC)), false)));

        options.add(new DialogueOption(
                new TranslationTextComponent("dialogue.eclipse.vampire_duke.reputation_option").getString(),
                (p, s) -> p.displayClientMessage(
                        new TranslationTextComponent("dialogue.eclipse.vampire_duke.reputation_response", s.getReputation(ReputationFaction.VAMPIRES)), false)));

        options.add(new DialogueOption(
                new TranslationTextComponent("dialogue.eclipse.vampire_duke.rivals_option").getString(),
                (p, s) -> p.displayClientMessage(new TranslationTextComponent("dialogue.eclipse.vampire_duke.rivals_response"), false)));

        if (stats.getAffinity(AffinityType.VAMPIRIC) >= GIFT_AFFINITY) {
            options.add(new DialogueOption(
                    new TranslationTextComponent("dialogue.eclipse.vampire_duke.gift_option").getString(),
                    VampireDukeDialogue::giveGift));
        }
        return options;
    }

    private static void giveGift(ServerPlayerEntity player, PlayerStats stats) {
        long now = player.level.getGameTime();
        long last = player.getPersistentData().contains(GIFT_KEY) ? player.getPersistentData().getLong(GIFT_KEY) : -GIFT_COOLDOWN_TICKS;
        if (now - last < GIFT_COOLDOWN_TICKS) {
            player.displayClientMessage(new TranslationTextComponent("dialogue.eclipse.vampire_duke.gift_wait"), false);
            return;
        }
        player.getPersistentData().putLong(GIFT_KEY, now);
        player.addEffect(new EffectInstance(Effects.NIGHT_VISION, 6000, 0));
        player.addEffect(new EffectInstance(Effects.MOVEMENT_SPEED, 2400, 0));
        player.addEffect(new EffectInstance(Effects.REGENERATION, 400, 0));
        player.displayClientMessage(new TranslationTextComponent("dialogue.eclipse.vampire_duke.gift_response"), false);
    }
}
