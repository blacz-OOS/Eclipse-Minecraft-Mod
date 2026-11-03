package com.soldierskull.eclipse.ritual.effect;

import com.soldierskull.eclipse.player.stats.PlayerStatsProvider;
import com.soldierskull.eclipse.ritual.RitualContext;
import com.soldierskull.eclipse.ritual.RitualEffect;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;

/**
 * Soma Corruption ao jogador que iniciou o ritual - o inverso do
 * {@link ConsumeCorruptionEffect}. Corruption é o recurso do jogador
 * (o antigo "Abyssal Energy"), então rituais de oferenda ao Abismo
 * podem recarregá-lo. O teto vem do próprio PlayerStats.
 */
public class AddCorruptionEffect implements RitualEffect {

    private final int amount;

    public AddCorruptionEffect(int amount) {
        this.amount = amount;
    }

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
        player.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP).ifPresent(stats ->
                stats.addCorruption(this.amount));
    }
}
