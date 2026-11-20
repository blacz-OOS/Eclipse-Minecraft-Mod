package com.soldierskull.eclipse.ritual.effect;

import java.util.ArrayList;

import com.soldierskull.eclipse.network.PacketHandler;
import com.soldierskull.eclipse.network.PacketSyncStats;
import com.soldierskull.eclipse.player.faction.FactionType;
import com.soldierskull.eclipse.player.stats.PlayerStats;
import com.soldierskull.eclipse.player.stats.PlayerStatsProvider;
import com.soldierskull.eclipse.player.stats.ReputationFaction;
import com.soldierskull.eclipse.quests.Quest;
import com.soldierskull.eclipse.quests.QuestRegistry;
import com.soldierskull.eclipse.ritual.Ritual;
import com.soldierskull.eclipse.ritual.RitualCategory;
import com.soldierskull.eclipse.ritual.RitualContext;
import com.soldierskull.eclipse.ritual.RitualEffect;
import com.soldierskull.eclipse.ritual.RitualRegistry;
import com.soldierskull.eclipse.skills.CultistSkillEffects;
import com.soldierskull.eclipse.skills.Skill;
import com.soldierskull.eclipse.skills.SkillTree;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.fml.network.PacketDistributor;

/**
 * Renúncia ao culto: o iniciador deixa de ser Cultista e PERDE todos os ganhos ligados à
 * facção - nível/XP de facção, pontos de habilidade de facção, habilidades de Cultista
 * (inclusive o +10 de Corrupção máxima da Corrupção Controlada), reputação com os Cultistas,
 * missões do culto (ativas e concluídas - dá pra refazer a entrada depois) e rituais do
 * culto conhecidos. Itens (máscara, marca, ídolo...) NÃO são removidos do inventário.
 */
public class RenounceCultEffect implements RitualEffect {

    @Override
    public void apply(RitualContext context) {
        if (context.getInitiator() == null) {
            return;
        }
        MinecraftServer server = context.getWorld().getServer();
        if (server == null) {
            return;
        }
        ServerPlayerEntity player = server.getPlayerList().getPlayer(context.getInitiator());
        if (player == null) {
            return;
        }
        player.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP).ifPresent(stats -> {
            if (stats.getFaction() != FactionType.CULTISTS) {
                return;
            }
            renounce(stats);
            player.displayClientMessage(new TranslationTextComponent("message.eclipse.cult.renounced"), false);
            PacketHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), new PacketSyncStats(stats));
        });
    }

    /** Aplica a perda dos ganhos de Cultista em {@code stats}. */
    public static void renounce(PlayerStats stats) {
        // 1. Habilidades de facção do culto (desfaz o +10 de Corrupção máxima da Corrupção Controlada)
        for (Skill skill : new ArrayList<>(SkillTree.getAllForFaction(FactionType.CULTISTS))) {
            if (!stats.hasUnlockedSkill(skill.getId())) {
                continue;
            }
            if (skill.getEffect() == CultistSkillEffects.CORRUPCAO_CONTROLADA) {
                stats.addCorruptionMax(-10);
                stats.setCorruption(stats.getCorruption()); // reaplica o limite novo
            }
            stats.lockSkill(skill.getId());
        }

        // 2. Facção, nível e XP (clearFaction zera nível/XP) + pontos de habilidade de facção
        stats.clearFaction();
        stats.removeFactionSkillPoints(stats.getFactionSkillPoints());

        // 3. Reputação com os Cultistas
        stats.setReputation(ReputationFaction.CULTISTS, 0);

        // 4. Missões do culto (ativas, concluídas e progresso)
        for (Quest quest : QuestRegistry.getAll()) {
            if (quest.getFactionRequirement() == FactionType.CULTISTS) {
                stats.forgetQuest(quest.getId());
            }
        }

        // 5. Rituais conhecidos das escolas do culto
        for (Ritual ritual : RitualRegistry.getAll().values()) {
            RitualCategory category = ritual.getCategory();
            if (category == RitualCategory.CULTIST || category == RitualCategory.ABYSSAL
                    || category == RitualCategory.ECLIPSE || category == RitualCategory.ENDGAME) {
                stats.forgetRitual(ritual.getId().toString());
            }
        }
    }
}
