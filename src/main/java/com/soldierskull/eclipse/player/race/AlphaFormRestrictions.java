package com.soldierskull.eclipse.player.race;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Restrições da Forma Alfa: não dorme e não nada. Na água o jogador afunda devagar (não consegue
 * subir nem entrar na pose de nado) e anda pelo fundo. A checagem roda nos dois lados.
 */
@Mod.EventBusSubscriber(modid = "eclipse")
public final class AlphaFormRestrictions {

    private static final double SINK_SPEED = -0.06D;

    private AlphaFormRestrictions() {
    }

    @SubscribeEvent
    public static void onSleep(PlayerSleepInBedEvent event) {
        PlayerEntity player = event.getPlayer();
        if (AlphaFormSize.isAlpha(player)) {
            event.setResult(PlayerEntity.SleepResult.OTHER_PROBLEM);
            if (!player.level.isClientSide) {
                player.displayClientMessage(new TranslationTextComponent("message.eclipse.alpha_form.no_sleep"), true);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        PlayerEntity player = event.player;
        if (event.phase != TickEvent.Phase.START || player.abilities.flying || player.isSpectator()
                || !player.isInWater() || !AlphaFormSize.isAlpha(player)) {
            return;
        }
        player.setSprinting(false); // sem sprint na água não há pose de nado
        player.setSwimming(false);
        Vector3d motion = player.getDeltaMovement();
        if (motion.y > SINK_SPEED) {
            player.setDeltaMovement(motion.x, SINK_SPEED, motion.z);
        }
    }
}
