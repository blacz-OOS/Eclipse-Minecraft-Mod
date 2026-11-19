package com.soldierskull.eclipse.network;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.soldierskull.eclipse.client.book.QuestBookClient;

import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

/**
 * Servidor -> cliente: abre o Livro de Missões. Leva só os ids das missões concluídas; as em
 * andamento ficam na aba Missões da tela de status.
 */
public class PacketOpenQuestBook {

    private final List<String> completed;

    public PacketOpenQuestBook(List<String> completed) {
        this.completed = new ArrayList<>(completed);
    }

    public static void encode(PacketOpenQuestBook msg, PacketBuffer buf) {
        buf.writeVarInt(msg.completed.size());
        for (String id : msg.completed) {
            buf.writeUtf(id);
        }
    }

    public static PacketOpenQuestBook decode(PacketBuffer buf) {
        int completedCount = buf.readVarInt();
        List<String> completed = new ArrayList<>();
        for (int i = 0; i < completedCount; i++) {
            completed.add(buf.readUtf(256));
        }
        return new PacketOpenQuestBook(completed);
    }

    public static void handle(PacketOpenQuestBook msg, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> QuestBookClient.open(msg.completed)));
        context.get().setPacketHandled(true);
    }
}
