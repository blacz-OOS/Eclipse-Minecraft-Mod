package com.soldierskull.eclipse.ritual.effect;

import com.soldierskull.eclipse.network.PacketHandler;
import com.soldierskull.eclipse.network.PacketSyncStats;
import com.soldierskull.eclipse.player.stats.AffinityType;
import com.soldierskull.eclipse.player.stats.PlayerStatsProvider;
import com.soldierskull.eclipse.ritual.RitualContext;
import com.soldierskull.eclipse.ritual.RitualEffect;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.fml.network.PacketDistributor;

/** Soma Afinidade (Vampírica ou Lupina) ao jogador que iniciou o ritual. */
public class AddAffinityEffect implements RitualEffect {

    private final AffinityType type;
    private final int amount;

    public AddAffinityEffect(AffinityType type, int amount) {
        this.type = type;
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
            stats.addAffinity(this.type, this.amount);
            player.displayClientMessage(new TranslationTextComponent("message.eclipse.affinity.gained",
                    this.type.getDisplayName(), this.amount), true);
            PacketHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), new PacketSyncStats(stats));
        });
    }
}
