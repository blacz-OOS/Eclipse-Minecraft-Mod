package com.soldierskull.eclipse.event;

import com.soldierskull.eclipse.Eclipse;
import com.soldierskull.eclipse.skills.EclipseEventManager;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.server.FMLServerStoppedEvent;

@Mod.EventBusSubscriber(modid = Eclipse.MOD_ID)
public final class EclipseCleanupEvents {

    private EclipseCleanupEvents() {
    }

    @SubscribeEvent
    public static void onWorldUnload(WorldEvent.Unload event) {
        if (event.getWorld() instanceof ServerWorld) {
            EclipseEventManager.forgetWorld((ServerWorld) event.getWorld());
        }
    }

    @SubscribeEvent
    public static void onServerStopped(FMLServerStoppedEvent event) {
        EclipseEventManager.clearAll();
    }
}
