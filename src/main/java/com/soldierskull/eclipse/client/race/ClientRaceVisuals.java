package com.soldierskull.eclipse.client.race;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.soldierskull.eclipse.player.race.RaceVisual;

import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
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
        VISUALS.put(playerId, visual);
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
