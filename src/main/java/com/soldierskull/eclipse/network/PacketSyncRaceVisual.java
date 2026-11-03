package com.soldierskull.eclipse.network;

import java.util.UUID;
import java.util.function.Supplier;

import com.soldierskull.eclipse.client.race.ClientRaceVisuals;

import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

/** Servidor -> clientes: aparência (RaceVisual) de um jogador, para o cliente desenhar o modelo certo. */
public class PacketSyncRaceVisual {

    private final UUID playerId;
    private final int visual;

    public PacketSyncRaceVisual(UUID playerId, int visual) {
        this.playerId = playerId;
        this.visual = visual;
    }

    public static void encode(PacketSyncRaceVisual msg, PacketBuffer buf) {
        buf.writeUUID(msg.playerId);
        buf.writeVarInt(msg.visual);
    }

    public static PacketSyncRaceVisual decode(PacketBuffer buf) {
        return new PacketSyncRaceVisual(buf.readUUID(), buf.readVarInt());
    }

    public static void handle(PacketSyncRaceVisual msg, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientRaceVisuals.set(msg.playerId, msg.visual)));
        context.get().setPacketHandled(true);
    }
}
