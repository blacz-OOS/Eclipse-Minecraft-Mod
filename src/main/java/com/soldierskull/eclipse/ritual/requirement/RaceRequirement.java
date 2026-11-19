package com.soldierskull.eclipse.ritual.requirement;

import com.soldierskull.eclipse.player.race.RaceType;
import com.soldierskull.eclipse.player.stats.PlayerStatsProvider;
import com.soldierskull.eclipse.ritual.RitualContext;
import com.soldierskull.eclipse.ritual.RitualRequirement;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;

/** Exige que o iniciador seja de uma raça específica ({@link RaceType}). */
public class RaceRequirement implements RitualRequirement {

    private final RaceType required;

    public RaceRequirement(RaceType required) {
        this.required = required;
    }

    public RaceType getRequired() {
        return this.required;
    }

    @Override
    public boolean test(RitualContext context) {
        if (context.getInitiator() == null) {
            return false; // sondagem sem jogador definido - nao avaliavel ainda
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
                .map(stats -> stats.getRace() == this.required)
                .orElse(false);
    }

    @Override
    public boolean requiresInitiator() {
        return true;
    }

    @Override
    public String describe() {
        return "Precisa ser da raça: " + this.required.getDisplayName().getString();
    }
}
