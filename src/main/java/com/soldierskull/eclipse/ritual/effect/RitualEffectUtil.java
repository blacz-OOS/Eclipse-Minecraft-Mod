package com.soldierskull.eclipse.ritual.effect;

import javax.annotation.Nullable;

import com.soldierskull.eclipse.ritual.RitualContext;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;

/** Utilitarios dos efeitos de ritual. */
final class RitualEffectUtil {

    private RitualEffectUtil() {
    }

    /** Jogador (online) que iniciou o ritual, ou null. */
    @Nullable
    static ServerPlayerEntity initiator(RitualContext context) {
        if (context.getInitiator() == null) {
            return null;
        }
        MinecraftServer server = context.getWorld().getServer();
        return server == null ? null : server.getPlayerList().getPlayer(context.getInitiator());
    }
}
