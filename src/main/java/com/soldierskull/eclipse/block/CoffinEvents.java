package com.soldierskull.eclipse.block;

import java.util.Optional;

import com.soldierskull.eclipse.player.race.VampireBlood;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.entity.player.SleepingTimeCheckEvent;
import net.minecraftforge.event.world.SleepFinishedTimeEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Regras de sono do Caixão: o vampiro só dorme nele de DIA (à noite não deita, e se anoitecer
 * enquanto dorme, acorda). Dormindo num caixão em pleno dia, a noite chega: o tempo avança para o
 * anoitecer (13000) e não para o amanhecer seguinte como numa cama comum.
 */
@Mod.EventBusSubscriber(modid = "eclipse")
public final class CoffinEvents {

    private static final long DUSK = 13000L;

    private CoffinEvents() {
    }

    private static boolean isCoffin(ServerWorld world, BlockPos pos) {
        return world.getBlockState(pos).getBlock() instanceof CoffinBlock;
    }

    @SubscribeEvent
    public static void onSleepingTimeCheck(SleepingTimeCheckEvent event) {
        PlayerEntity player = event.getPlayer();
        Optional<BlockPos> location = event.getSleepingLocation();
        if (player.level instanceof ServerWorld && location.isPresent()
                && isCoffin((ServerWorld) player.level, location.get()) && VampireBlood.isVampire(player)) {
            // o caixão só serve de dia: à noite não deita (e quem dorme acorda quando anoitece)
            event.setResult(player.level.isDay() ? Event.Result.ALLOW : Event.Result.DENY);
        }
    }

    @SubscribeEvent
    public static void onSleepFinished(SleepFinishedTimeEvent event) {
        if (!(event.getWorld() instanceof ServerWorld)) {
            return;
        }
        ServerWorld world = (ServerWorld) event.getWorld();
        long now = world.getDayTime();
        long timeOfDay = now % 24000L;
        if (timeOfDay >= DUSK) {
            return;
        }
        boolean inCoffin = world.players().stream().anyMatch(p -> p.isSleeping()
                && p.getSleepingPos().map(pos -> isCoffin(world, pos)).orElse(false));
        if (inCoffin) {
            event.setTimeAddition(now - timeOfDay + DUSK);
        }
    }

    /** True se o jogador está dormindo dentro de um caixão (tampa fechada: protege do sol). */
    public static boolean isSleepingInCoffin(PlayerEntity player) {
        return player.isSleeping() && player.level instanceof ServerWorld
                && player.getSleepingPos().map(pos -> isCoffin((ServerWorld) player.level, pos)).orElse(false);
    }
}
