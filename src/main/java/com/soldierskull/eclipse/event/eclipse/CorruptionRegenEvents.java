package com.soldierskull.eclipse.event.eclipse;

import com.soldierskull.eclipse.Eclipse;
import com.soldierskull.eclipse.network.PacketHandler;
import com.soldierskull.eclipse.network.PacketSyncStats;
import com.soldierskull.eclipse.player.stats.PlayerStatsProvider;
import com.soldierskull.eclipse.world.dimension.ModDimensions;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.network.PacketDistributor;

/**
 * Regeneracao passiva de Corruption:
 * <ul>
 *   <li>Dimensao do Abismo: +1 a cada 2 segundos.</li>
 *   <li>Durante o Eclipse (fora do Abismo): +1 a cada 5 segundos.</li>
 * </ul>
 * As duas NAO se somam: dentro do Abismo vale so a taxa do Abismo (a mais rapida).
 * O teto vem do proprio PlayerStats (setCorruption faz clamp).
 */
@EventBusSubscriber(modid = Eclipse.MOD_ID)
public final class CorruptionRegenEvents {

    public static final int ABYSS_INTERVAL_TICKS = 40;   // 2 s
    public static final int ECLIPSE_INTERVAL_TICKS = 100; // 5 s
    public static final int REGEN_AMOUNT = 1;

    private CorruptionRegenEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != LogicalSide.SERVER
                || !(event.player instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.player;
        if (!player.isAlive()) {
            return;
        }
        int interval;
        if (player.level.dimension().equals(ModDimensions.ABYSS)) {
            interval = ABYSS_INTERVAL_TICKS;
        } else if (player.level instanceof ServerWorld && EclipseEventManager.isActive((ServerWorld) player.level)) {
            interval = ECLIPSE_INTERVAL_TICKS;
        } else {
            return;
        }
        if (player.tickCount % interval != 0) {
            return;
        }
        player.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP).ifPresent(stats -> {
            if (stats.getCorruption() >= stats.getCorruptionMax()) {
                return;
            }
            stats.addCorruption(REGEN_AMOUNT);
            PacketHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), new PacketSyncStats(stats));
        });
    }
}
