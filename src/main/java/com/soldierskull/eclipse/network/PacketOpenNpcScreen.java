package com.soldierskull.eclipse.network;

import java.util.function.Supplier;

import com.soldierskull.eclipse.client.gui.NpcScreenClient;
import com.soldierskull.eclipse.entity.npc.dialogue.NpcScreenData;

import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

/**
 * Servidor -> cliente: abre a tela de conversa com um NPC ({@code refresh=false}) ou atualiza a
 * tela já aberta depois de uma ação ({@code refresh=true}).
 */
public class PacketOpenNpcScreen {

    private final NpcScreenData data;
    private final boolean refresh;

    public PacketOpenNpcScreen(NpcScreenData data, boolean refresh) {
        this.data = data;
        this.refresh = refresh;
    }

    public static void encode(PacketOpenNpcScreen msg, PacketBuffer buf) {
        buf.writeBoolean(msg.refresh);
        msg.data.write(buf);
    }

    public static PacketOpenNpcScreen decode(PacketBuffer buf) {
        boolean refresh = buf.readBoolean();
        return new PacketOpenNpcScreen(NpcScreenData.read(buf), refresh);
    }

    public static void handle(PacketOpenNpcScreen msg, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> NpcScreenClient.receive(msg.data, msg.refresh)));
        context.get().setPacketHandled(true);
    }
}
