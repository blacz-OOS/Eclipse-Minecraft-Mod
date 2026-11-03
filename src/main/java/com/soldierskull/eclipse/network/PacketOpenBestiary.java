package com.soldierskull.eclipse.network;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Supplier;

import com.soldierskull.eclipse.client.BestiaryClient;

import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

/** Servidor -> cliente: abre o Bestiário do Caçador com as espécies já descobertas. */
public class PacketOpenBestiary {

    private final Set<String> species;

    public PacketOpenBestiary(Set<String> species) {
        this.species = new LinkedHashSet<>(species);
    }

    public static void encode(PacketOpenBestiary msg, PacketBuffer buf) {
        buf.writeVarInt(msg.species.size());
        for (String key : msg.species) {
            buf.writeUtf(key);
        }
    }

    public static PacketOpenBestiary decode(PacketBuffer buf) {
        int count = buf.readVarInt();
        Set<String> species = new LinkedHashSet<>();
        for (int i = 0; i < count; i++) {
            species.add(buf.readUtf());
        }
        return new PacketOpenBestiary(species);
    }

    public static void handle(PacketOpenBestiary msg, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> BestiaryClient.open(msg.species)));
        context.get().setPacketHandled(true);
    }
}
