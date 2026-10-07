package com.soldierskull.eclipse.client;

import org.apache.logging.log4j.LogManager;

/**
 * Estado do Eclipse no cliente. Sem nenhuma classe client-only aqui, então é
 * seguro ser referenciado pelo packet.
 */
public final class EclipseClientState {

    /** Quanto a intensidade sobe/desce por tick (0.02 = ~2,5 s pra transição completa). */
    private static final float FADE_PER_TICK = 0.02F;

    private static long endsAtGameTime = 0L;
    private static float intensity = 0.0F;

    private EclipseClientState() { }

    public static void setEndsAt(long gameTime) {
        endsAtGameTime = gameTime;
        LogManager.getLogger().info("[Eclipse] cliente recebeu sync: endsAt={}", gameTime);
    }

    public static long getEndsAt() {
        return endsAtGameTime;
    }

    public static boolean isActive(long clientGameTime) {
        return endsAtGameTime > clientGameTime;
    }

    /** 0 = céu normal, 1 = Eclipse completo. */
    public static float getIntensity() {
        return intensity;
    }

    public static void tickIntensity(boolean active) {
        if (active) {
            intensity = Math.min(1.0F, intensity + FADE_PER_TICK);
        } else {
            intensity = Math.max(0.0F, intensity - FADE_PER_TICK);
        }
    }

    public static void reset() {
        endsAtGameTime = 0L;
        intensity = 0.0F;
    }
}
