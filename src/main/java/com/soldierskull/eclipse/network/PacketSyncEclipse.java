package com.soldierskull.eclipse.network;

import java.util.function.Supplier;

import com.soldierskull.eclipse.client.EclipseClientState;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

/** Servidor -> cliente: game time em que o Eclipse acaba (0 = sem Eclipse nesta dimensão). */
public final class PacketSyncEclipse {

    private final long endsAtGameTime;

    public PacketSyncEclipse(long endsAtGameTime) {
        this.endsAtGameTime = endsAtGameTime;
    }

    public static void encode(PacketSyncEclipse message, PacketBuffer buffer) {
        buffer.writeLong(message.endsAtGameTime);
    }

    public static PacketSyncEclipse decode(PacketBuffer buffer) {
        return new PacketSyncEclipse(buffer.readLong());
    }

    public static void handle(PacketSyncEclipse message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> EclipseClientState.setEndsAt(message.endsAtGameTime)));
        context.get().setPacketHandled(true);
    }
}
