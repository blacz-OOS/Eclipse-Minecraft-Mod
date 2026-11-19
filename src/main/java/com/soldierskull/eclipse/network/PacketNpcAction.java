package com.soldierskull.eclipse.network;

import java.util.function.Supplier;

import com.soldierskull.eclipse.entity.npc.dialogue.NpcScreens;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

/**
 * Cliente -> servidor: ação feita na tela de conversa (escolher assunto, aceitar ou entregar
 * missão). O servidor revalida tudo (NPC, distância, missão) em {@link NpcScreens#handleAction}.
 */
public class PacketNpcAction {

    private final int entityId;
    private final int type;
    private final String arg;

    public PacketNpcAction(int entityId, int type, String arg) {
        this.entityId = entityId;
        this.type = type;
        this.arg = arg;
    }

    public static void encode(PacketNpcAction msg, PacketBuffer buf) {
        buf.writeVarInt(msg.entityId);
        buf.writeVarInt(msg.type);
        buf.writeUtf(msg.arg);
    }

    public static PacketNpcAction decode(PacketBuffer buf) {
        return new PacketNpcAction(buf.readVarInt(), buf.readVarInt(), buf.readUtf(256));
    }

    public static void handle(PacketNpcAction msg, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayerEntity player = context.get().getSender();
            if (player != null) {
                NpcScreens.handleAction(player, msg.entityId, msg.type, msg.arg);
            }
        });
        context.get().setPacketHandled(true);
    }
}
