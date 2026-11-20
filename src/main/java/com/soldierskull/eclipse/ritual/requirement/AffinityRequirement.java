package com.soldierskull.eclipse.ritual.requirement;

import com.soldierskull.eclipse.player.stats.AffinityType;
import com.soldierskull.eclipse.player.stats.PlayerStatsProvider;
import com.soldierskull.eclipse.ritual.RitualContext;
import com.soldierskull.eclipse.ritual.RitualRequirement;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;

/** Exige que o iniciador tenha pelo menos {@code minimum} de uma Afinidade (marcos de afinidade). */
public class AffinityRequirement implements RitualRequirement {

    private final AffinityType type;
    private final int minimum;

    public AffinityRequirement(AffinityType type, int minimum) {
        this.type = type;
        this.minimum = minimum;
    }

    public AffinityType getType() {
        return this.type;
    }

    public int getMinimum() {
        return this.minimum;
    }

    @Override
    public boolean test(RitualContext context) {
        if (context.getInitiator() == null) {
            return false;
        }
        MinecraftServer server = context.getWorld().getServer();
        if (server == null) {
            return false;
        }
        ServerPlayerEntity player = server.getPlayerList().getPlayer(context.getInitiator());
        if (player == null) {
            return false;
        }
        return player.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP)
                .map(stats -> stats.getAffinity(this.type) >= this.minimum)
                .orElse(false);
    }

    @Override
    public boolean requiresInitiator() {
        return true;
    }

    @Override
    public String describe() {
        return "Precisa de Afinidade " + this.type.getDisplayName().getString() + " " + this.minimum + "+";
    }
}
