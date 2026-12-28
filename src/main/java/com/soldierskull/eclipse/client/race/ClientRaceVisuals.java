package com.soldierskull.eclipse.client.race;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.soldierskull.eclipse.player.race.RaceVisual;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Aparência de cada jogador visível, como o servidor informou (ver PacketSyncRaceVisual). */
@Mod.EventBusSubscriber(modid = "eclipse", value = Dist.CLIENT)
public final class ClientRaceVisuals {

    private static final Map<UUID, Integer> VISUALS = new HashMap<>();

    private ClientRaceVisuals() {
    }

    public static void set(UUID playerId, int visual) {
        boolean wasAlpha = isAlpha(playerId);
        VISUALS.put(playerId, visual);
        if (wasAlpha != isAlpha(playerId)) {
            // a Forma Alfa muda hitbox e altura dos olhos: recalcula no cliente
            Minecraft mc = Minecraft.getInstance();
            PlayerEntity player = mc.level == null ? null : mc.level.getPlayerByUUID(playerId);
            if (player != null) {
                player.refreshDimensions();
            }
        }
    }

    /** True se o jogador está na Forma Alfa (segundo o servidor). Sem tipos de cliente na assinatura: pode ser chamado de código comum. */
    public static boolean isAlpha(UUID playerId) {
        Integer visual = VISUALS.get(playerId);
        return visual != null && visual == RaceVisual.ALPHA_FORM.ordinal();
    }

    public static RaceVisual get(AbstractClientPlayerEntity player) {
        Integer visual = VISUALS.get(player.getUUID());
        return visual == null ? RaceVisual.NONE : RaceVisual.fromOrdinal(visual);
    }

    @SubscribeEvent
    public static void onLoggedOut(ClientPlayerNetworkEvent.LoggedOutEvent event) {
        VISUALS.clear();
    }
}
