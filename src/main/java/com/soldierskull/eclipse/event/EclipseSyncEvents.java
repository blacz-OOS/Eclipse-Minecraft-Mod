package com.soldierskull.eclipse.event;

import com.soldierskull.eclipse.network.EclipseNetwork;
import com.soldierskull.eclipse.skills.EclipseEventManager;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Manda o estado do Eclipse pro jogador quando ele entra, respawna ou troca de dimensão. */
@Mod.EventBusSubscriber(modid = "eclipse")
public final class EclipseSyncEvents {

    private EclipseSyncEvents() { }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getPlayer() instanceof ServerPlayerEntity && event.getPlayer().level instanceof ServerWorld) {
            sync((ServerPlayerEntity) event.getPlayer(), (ServerWorld) event.getPlayer().level);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getPlayer() instanceof ServerPlayerEntity && event.getPlayer().level instanceof ServerWorld) {
            sync((ServerPlayerEntity) event.getPlayer(), (ServerWorld) event.getPlayer().level);
        }
    }

    @SubscribeEvent
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
        ServerWorld destination = player.getServer() == null ? null : player.getServer().getLevel(event.getTo());
        if (destination != null) {
            sync(player, destination);
        }
    }

    private static void sync(ServerPlayerEntity player, ServerWorld world) {
        EclipseNetwork.syncPlayer(player, EclipseEventManager.getActiveEndsAt(world));
    }
}
