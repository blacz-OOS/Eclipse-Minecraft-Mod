package com.soldierskull.eclipse.client.gui;

import com.soldierskull.eclipse.entity.npc.dialogue.NpcScreenData;

import net.minecraft.client.Minecraft;
import net.minecraft.util.text.ChatType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Ponte cliente das telas de conversa: abre/atualiza a tela quando o servidor manda os dados e
 * redireciona para dentro da tela as falas do NPC (mensagens de sistema que o servidor envia como
 * resposta a uma ação), em vez de deixá-las cair no chat por trás da janela.
 */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = "eclipse", value = Dist.CLIENT)
public final class NpcScreenClient {

    private NpcScreenClient() {
    }

    public static void receive(NpcScreenData data, boolean refresh) {
        Minecraft mc = Minecraft.getInstance();
        if (refresh) {
            if (mc.screen instanceof NpcDialogueScreen && ((NpcDialogueScreen) mc.screen).getEntityId() == data.entityId) {
                ((NpcDialogueScreen) mc.screen).updateData(data);
            }
            return;
        }
        mc.setScreen(new NpcDialogueScreen(data));
    }

    /** Enquanto a tela espera a resposta do servidor, as mensagens de sistema viram falas na caixa de conversa. */
    @SubscribeEvent
    public static void onChat(ClientChatReceivedEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (!(mc.screen instanceof NpcDialogueScreen)) {
            return;
        }
        NpcDialogueScreen screen = (NpcDialogueScreen) mc.screen;
        if (screen.isAwaitingReply() && event.getType() == ChatType.SYSTEM) {
            event.setCanceled(true);
            screen.addReply(event.getMessage());
        }
    }
}
