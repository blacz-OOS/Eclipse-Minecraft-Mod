package com.soldierskull.eclipse.client.event;

import com.soldierskull.eclipse.client.EclipseClientState;
import com.soldierskull.eclipse.client.EclipseSkyRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.world.DimensionRenderInfo;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Visual do Eclipse no cliente: céu, névoa e contagem regressiva. */
@Mod.EventBusSubscriber(modid = "eclipse", value = Dist.CLIENT)
public final class EclipseClientEvents {

    private static final float FOG_RED = 0.20F;
    private static final float FOG_GREEN = 0.01F;
    private static final float FOG_BLUE = 0.03F;

    /** DimensionRenderInfo onde o céu do Eclipse está instalado (null = nenhum). */
    private static DimensionRenderInfo installedOn = null;

    private EclipseClientEvents() { }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        ClientWorld world = Minecraft.getInstance().level;
        if (world == null) {
            uninstallSky();
            EclipseClientState.reset();
            return;
        }

        boolean active = world.dimension().equals(World.OVERWORLD)
                && EclipseClientState.isActive(world.getGameTime());
        EclipseClientState.tickIntensity(active);

        if (EclipseClientState.getIntensity() > 0.0F) {
            installSky(world.effects());
        } else {
            uninstallSky();
        }
    }

    @SubscribeEvent
    public static void onLoggedOut(ClientPlayerNetworkEvent.LoggedOutEvent event) {
        uninstallSky();
        EclipseClientState.reset();
    }

    /** Escurece/avermelha a cor de fundo e do horizonte. */
    @SubscribeEvent
    public static void onFogColors(EntityViewRenderEvent.FogColors event) {
        float t = EclipseClientState.getIntensity();
        if (t <= 0.0F) return;
        event.setRed(lerp(event.getRed(), FOG_RED, t));
        event.setGreen(lerp(event.getGreen(), FOG_GREEN, t));
        event.setBlue(lerp(event.getBlue(), FOG_BLUE, t));
    }

    /** Contagem regressiva no topo da tela. */
    @SubscribeEvent
    public static void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.options.hideGui) return;
        if (!mc.level.dimension().equals(World.OVERWORLD)) return;

        long remainingTicks = EclipseClientState.getEndsAt() - mc.level.getGameTime();
        if (remainingTicks <= 0L) return;

        long seconds = remainingTicks / 20L;
        String text = String.format("ECLIPSE  %d:%02d", seconds / 60L, seconds % 60L);
        int x = (mc.getWindow().getGuiScaledWidth() - mc.font.width(text)) / 2;
        mc.font.drawShadow(event.getMatrixStack(), text, x, 6.0F, 0xB070FF);
    }

    // ---- Céu ------------------------------------------------------------------------

    private static void installSky(DimensionRenderInfo effects) {
        if (installedOn == effects) return;
        uninstallSky();
        effects.setSkyRenderHandler(EclipseSkyRenderer.INSTANCE);
        installedOn = effects;
        org.apache.logging.log4j.LogManager.getLogger().info("[Eclipse] ceu do Eclipse instalado");
    }

    private static void uninstallSky() {
        if (installedOn == null) return;
        if (installedOn.getSkyRenderHandler() == EclipseSkyRenderer.INSTANCE) {
            installedOn.setSkyRenderHandler(null);
        }
        installedOn = null;
    }

    private static float lerp(float from, float to, float t) {
        return from + (to - from) * t;
    }
}
