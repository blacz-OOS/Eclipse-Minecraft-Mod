package com.soldierskull.eclipse.player.race;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.soldierskull.eclipse.network.PacketHandler;
import com.soldierskull.eclipse.network.PacketSyncStats;
import com.soldierskull.eclipse.player.stats.PlayerStatsProvider;
import com.soldierskull.eclipse.quests.Quest;
import com.soldierskull.eclipse.quests.QuestManager;
import com.soldierskull.eclipse.quests.QuestRegistry;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerWakeUpEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.network.PacketDistributor;

/**
 * Missões de lobisomem chegam por MEMÓRIA, não por texto de livro: a fera age por instinto e
 * não "lê" ordens, então a missão só é revelada quando a mente humana volta. Gatilhos:
 * <ul>
 *   <li>REVERT: a Transformação Parcial / Forma Alfa acaba (a fera se acalma e o jogador lembra
 *       o que sentiu);</li>
 *   <li>WAKE: o jogador acorda de uma cama/caixão (lembranças dos sonhos - sem isso um lobisomem
 *       novo, que ainda não tem a habilidade de transformação, nunca receberia a primeira missão);</li>
 *   <li>BECAME: a transformação em lobisomem se completa (ver TransformationManager).</li>
 * </ul>
 * Cada memória entrega UMA missão de lobisomem (a primeira disponível na ordem do registro),
 * e só quando não há outra missão de lobisomem em andamento. A missão entra no Livro de Missões.
 */
@Mod.EventBusSubscriber(modid = "eclipse")
public final class WerewolfMemory {

    public enum Trigger {
        REVERT, WAKE, BECAME
    }

    private static final Map<UUID, Boolean> WAS_TRANSFORMED = new HashMap<>();

    /** Intervalo mínimo (1 dia de jogo) entre duas memórias de missões RECORRENTES, para não virar farm. */
    private static final long REPEATABLE_COOLDOWN_TICKS = 24000L;
    private static final String LAST_REPEATABLE_KEY = "EclipseWerewolfRepeatableMemory";

    private WerewolfMemory() {
    }

    /** Missões entregues por memória: todas as exigidas a lobisomens. */
    public static boolean isMemoryQuest(Quest quest) {
        return quest.getRaceRequirement() == RaceType.WEREWOLF;
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level.isClientSide
                || !(event.player instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.player;
        boolean now = WerewolfHunger.isTransformed(player);
        Boolean before = WAS_TRANSFORMED.put(player.getUUID(), now);
        if (before != null && before && !now && player.isAlive()) {
            deliver(player, Trigger.REVERT);
        }
    }

    @SubscribeEvent
    public static void onWakeUp(PlayerWakeUpEvent event) {
        // só conta acordar de manhã (noite dormida inteira); acordar no meio da noite não revela nada
        if (event.getPlayer() instanceof ServerPlayerEntity && !event.getPlayer().level.isClientSide
                && event.getPlayer().level.getDayTime() % 24000L < 12000L) {
            deliver((ServerPlayerEntity) event.getPlayer(), Trigger.WAKE);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        WAS_TRANSFORMED.remove(event.getPlayer().getUUID());
    }

    /** Revela a próxima missão de lobisomem, se o jogador for lobisomem e não tiver outra em andamento. */
    public static void deliver(ServerPlayerEntity player, Trigger trigger) {
        player.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP).ifPresent(stats -> {
            if (stats.getRace() != RaceType.WEREWOLF) {
                return;
            }
            for (String activeId : stats.getActiveQuests()) {
                Quest active = QuestRegistry.get(activeId);
                if (active != null && isMemoryQuest(active)) {
                    return; // ainda está cumprindo a memória anterior
                }
            }
            long now = player.level.getGameTime();
            long last = player.getPersistentData().contains(LAST_REPEATABLE_KEY)
                    ? player.getPersistentData().getLong(LAST_REPEATABLE_KEY) : -REPEATABLE_COOLDOWN_TICKS;
            boolean repeatableReady = now - last >= REPEATABLE_COOLDOWN_TICKS;
            Quest chosen = null;
            // 1ª passada: missões novas; 2ª: as recorrentes já feitas
            for (int pass = 0; pass < (repeatableReady ? 2 : 1) && chosen == null; pass++) {
                for (Quest quest : QuestRegistry.getAll()) {
                    if (!isMemoryQuest(quest) || (pass == 0) == stats.hasCompletedQuest(quest.getId())) {
                        continue;
                    }
                    if (QuestManager.accept(stats, quest.getId()) == QuestManager.AcceptResult.OK) {
                        chosen = quest;
                        break;
                    }
                }
            }
            if (chosen == null) {
                return;
            }
            if (stats.hasCompletedQuest(chosen.getId())) {
                player.getPersistentData().putLong(LAST_REPEATABLE_KEY, now); // era uma recorrente
            }

            player.level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.WOLF_HOWL, SoundCategory.PLAYERS, 0.6F, 0.6F);
            player.displayClientMessage(new TranslationTextComponent(
                    "message.eclipse.werewolf.memory." + trigger.name().toLowerCase()), false);
            player.displayClientMessage(new TranslationTextComponent(
                    "message.eclipse.werewolf.memory.body", chosen.getDisplayName(), chosen.getDescription()), false);
            player.displayClientMessage(new TranslationTextComponent(
                    "message.eclipse.werewolf.memory.actionbar", chosen.getDisplayName()), true);
            PacketHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), new PacketSyncStats(stats));
        });
    }
}
