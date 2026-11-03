package com.soldierskull.eclipse.ritual.effect;

import com.soldierskull.eclipse.network.PacketHandler;
import com.soldierskull.eclipse.network.PacketSyncStats;
import com.soldierskull.eclipse.player.stats.PlayerStatsProvider;
import com.soldierskull.eclipse.ritual.RitualContext;
import com.soldierskull.eclipse.ritual.RitualEffect;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.fml.network.PacketDistributor;

/** Dá XP racial ao iniciador (rituais de Vampiro/Lobisomem). */
public class AddRacialXpEffect implements RitualEffect {

    private final int amount;

    public AddRacialXpEffect(int amount) {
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
        player.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP).ifPresent(stats -> {
            stats.addRacialXp(this.amount);
            PacketHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), new PacketSyncStats(stats));
        });
    }
}
