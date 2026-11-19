package com.soldierskull.eclipse.player.affinity;

import com.soldierskull.eclipse.network.PacketHandler;
import com.soldierskull.eclipse.network.PacketSyncStats;
import com.soldierskull.eclipse.player.stats.AffinityType;
import com.soldierskull.eclipse.player.stats.PlayerStatsProvider;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.network.PacketDistributor;

/**
 * Marcos de Afinidade. Ao alcançar cada marco pela primeira vez o jogador recebe um aviso do que se abriu:
 * <ul>
 *   <li>25 - investigação racial (missão de afinidade);</li>
 *   <li>35 - ritual avançado (Banquete Ancestral / Caçada da Lua Cheia);</li>
 *   <li>50 - transformação (Abismo);</li>
 *   <li>60 - missão racial especial;</li>
 *   <li>75 - desafio de domínio racial;</li>
 *   <li>100 - conquista exclusiva e 2 pontos de habilidade.</li>
 * </ul>
 * Os desbloqueios em si são exigências das missões/rituais (Quest#requireAffinity, AffinityRequirement);
 * aqui fica só o anúncio e a recompensa do 100. Cada marco é avisado uma vez, mesmo que a afinidade
 * volte a cair (a oposta cai quando a outra sobe). Recompensas priorizam conteúdo, não atributos.
 */
@Mod.EventBusSubscriber(modid = "eclipse")
public final class AffinityMilestones {

    private static final int[] MILESTONES = {25, 35, 50, 60, 75, 100};
    private static final String ROOT_KEY = "EclipseAffinityMilestones";

    private AffinityMilestones() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level.isClientSide
                || !(event.player instanceof ServerPlayerEntity) || event.player.tickCount % 20 != 0) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.player;
        player.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP).ifPresent(stats -> {
            boolean changed = false;
            for (AffinityType type : AffinityType.values()) {
                if (!AffinityDiscoveries.eligible(stats, type)) {
                    continue;
                }
                int affinity = stats.getAffinity(type);
                for (int milestone : MILESTONES) {
                    if (affinity < milestone || !claim(player, type, milestone)) {
                        continue;
                    }
                    String key = type.name().toLowerCase() + "." + milestone;
                    player.displayClientMessage(new TranslationTextComponent("message.eclipse.affinity.milestone." + key), false);
                    if (milestone == 100) {
                        stats.addSkillPoints(2);
                        grantApex(player, type);
                        changed = true;
                    }
                }
            }
            if (changed) {
                PacketHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), new PacketSyncStats(stats));
            }
        });
    }

    private static boolean claim(ServerPlayerEntity player, AffinityType type, int milestone) {
        CompoundNBT root = player.getPersistentData();
        CompoundNBT claimed = root.getCompound(ROOT_KEY);
        String id = type.name() + "_" + milestone;
        if (claimed.getBoolean(id)) {
            return false;
        }
        claimed.putBoolean(id, true);
        root.put(ROOT_KEY, claimed);
        return true;
    }

    /** Conquista exclusiva do marco 100 (data/eclipse/advancements/vampiric_apex.json e lupine_apex.json; concedida só por código). */
    private static void grantApex(ServerPlayerEntity player, AffinityType type) {
        if (player.getServer() == null) {
            return;
        }
        Advancement advancement = player.getServer().getAdvancements()
                .getAdvancement(new ResourceLocation("eclipse", type == AffinityType.VAMPIRIC ? "vampiric_apex" : "lupine_apex"));
        if (advancement == null) {
            return; // datapack não carregado - falha silenciosa
        }
        AdvancementProgress progress = player.getAdvancements().getOrStartProgress(advancement);
        if (!progress.isDone()) {
            for (String criterion : progress.getRemainingCriteria()) {
                player.getAdvancements().award(advancement, criterion);
            }
        }
    }
}
