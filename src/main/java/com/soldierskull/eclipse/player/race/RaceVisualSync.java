package com.soldierskull.eclipse.player.race;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.soldierskull.eclipse.network.PacketHandler;
import com.soldierskull.eclipse.network.PacketSyncRaceVisual;
import com.soldierskull.eclipse.player.stats.PlayerStats;
import com.soldierskull.eclipse.player.stats.PlayerStatsProvider;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.network.PacketDistributor;

/**
 * Mantém os clientes sabendo a aparência de cada jogador (ver RaceVisual): traços de Vampiro e
 * formas de Lobisomem. É reenviada a quem o vê (e ao próprio jogador) quando muda e quando
 * alguém passa a rastrear o jogador.
 */
@Mod.EventBusSubscriber(modid = "eclipse")
public final class RaceVisualSync {

    private static final Map<UUID, Integer> LAST_SENT = new HashMap<>();

    private RaceVisualSync() {
    }

    /** Todo tick, por jogador (ver SkillTickEvents): só envia quando a aparência muda. */
    public static void tick(ServerPlayerEntity player, PlayerStats stats) {
        int visual = RaceVisual.of(player, stats).ordinal();
        Integer last = LAST_SENT.get(player.getUUID());
        if (last != null && last == visual) {
            return;
        }
        LAST_SENT.put(player.getUUID(), visual);
        int alpha = RaceVisual.ALPHA_FORM.ordinal();
        if ((last != null && last == alpha) || visual == alpha) {
            player.refreshDimensions(); // Forma Alfa começou/terminou: hitbox e olhos (ver AlphaFormSize)
        }
        PacketHandler.INSTANCE.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                new PacketSyncRaceVisual(player.getUUID(), visual));
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (!(event.getTarget() instanceof ServerPlayerEntity) || !(event.getPlayer() instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity target = (ServerPlayerEntity) event.getTarget();
        ServerPlayerEntity viewer = (ServerPlayerEntity) event.getPlayer();
        target.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP).ifPresent(stats -> {
            RaceVisual visual = RaceVisual.of(target, stats);
            if (visual != RaceVisual.NONE) {
                PacketHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> viewer),
                        new PacketSyncRaceVisual(target.getUUID(), visual.ordinal()));
            }
        });
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        LAST_SENT.remove(event.getPlayer().getUUID());
    }
}
