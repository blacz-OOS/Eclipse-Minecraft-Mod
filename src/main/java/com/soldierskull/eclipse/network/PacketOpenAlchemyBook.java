package com.soldierskull.eclipse.network;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.soldierskull.eclipse.alchemy.AlchemyRecipeSummary;
import com.soldierskull.eclipse.client.book.AlchemyBookClient;

import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

/** Servidor -> cliente: abre o Livro de Alquimia com as receitas realmente carregadas no servidor. */
public class PacketOpenAlchemyBook {

    private final List<AlchemyRecipeSummary> recipes;

    public PacketOpenAlchemyBook(List<AlchemyRecipeSummary> recipes) {
        this.recipes = new ArrayList<>(recipes);
    }

    private static void writeStacks(PacketBuffer buf, List<String[]> stacks) {
        buf.writeVarInt(stacks.size());
        for (String[] s : stacks) {
            buf.writeUtf(s[0]);
            buf.writeUtf(s[1]);
        }
    }

    private static void readStacks(PacketBuffer buf, List<String[]> into) {
        int n = buf.readVarInt();
        for (int i = 0; i < n; i++) {
            into.add(new String[] {buf.readUtf(256), buf.readUtf(32)});
        }
    }

    public static void encode(PacketOpenAlchemyBook msg, PacketBuffer buf) {
        buf.writeVarInt(msg.recipes.size());
        for (AlchemyRecipeSummary r : msg.recipes) {
            buf.writeUtf(r.kind);
            buf.writeUtf(r.id);
            buf.writeVarInt(r.power);
            buf.writeVarInt(r.time);
            buf.writeVarInt(r.jars);
            buf.writeBoolean(r.night);
            writeStacks(buf, r.inputs);
            writeStacks(buf, r.outputs);
        }
    }

    public static PacketOpenAlchemyBook decode(PacketBuffer buf) {
        int n = buf.readVarInt();
        List<AlchemyRecipeSummary> list = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            String kind = buf.readUtf(32);
            String id = buf.readUtf(256);
            int power = buf.readVarInt();
            int time = buf.readVarInt();
            int jars = buf.readVarInt();
            boolean night = buf.readBoolean();
            AlchemyRecipeSummary r = new AlchemyRecipeSummary(kind, id, power, time, jars, night);
            readStacks(buf, r.inputs);
            readStacks(buf, r.outputs);
            list.add(r);
        }
        return new PacketOpenAlchemyBook(list);
    }

    public static void handle(PacketOpenAlchemyBook msg, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> AlchemyBookClient.open(msg.recipes)));
        context.get().setPacketHandled(true);
    }
}
