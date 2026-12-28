package com.soldierskull.eclipse.player.race;

import com.soldierskull.eclipse.client.race.ClientRaceVisuals;
import com.soldierskull.eclipse.skills.WerewolfSkillEffects;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.Pose;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Hitbox e altura dos olhos (campo de visão) do jogador na Forma Alfa, equivalentes ao modelo
 * Crinos (~2,9 blocos com as orelhas). Roda nos dois lados: o servidor decide pela habilidade ativa, o cliente
 * pela aparência sincronizada (ClientRaceVisuals). Quem liga/desliga a forma chama
 * refreshDimensions (ver RaceVisualSync e ClientRaceVisuals).
 */
@Mod.EventBusSubscriber(modid = "eclipse")
public final class AlphaFormSize {

    public static final float WIDTH = 0.9F;
    public static final float HEIGHT = 2.9F;
    public static final float EYE_HEIGHT = 2.4F;
    public static final float CROUCH_HEIGHT = 2.4F;
    public static final float CROUCH_EYE_HEIGHT = 1.95F;

    private AlphaFormSize() {
    }

    @SubscribeEvent
    public static void onSize(EntityEvent.Size event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof PlayerEntity) || entity.level == null || !isAlpha((PlayerEntity) entity)) {
            return;
        }
        Pose pose = event.getPose();
        if (pose == Pose.STANDING) {
            event.setNewSize(EntitySize.scalable(WIDTH, HEIGHT));
            event.setNewEyeHeight(EYE_HEIGHT);
        } else if (pose == Pose.CROUCHING) {
            event.setNewSize(EntitySize.scalable(WIDTH, CROUCH_HEIGHT));
            event.setNewEyeHeight(CROUCH_EYE_HEIGHT);
        }
    }

    public static boolean isAlpha(PlayerEntity player) {
        if (player.level.isClientSide) {
            return ClientRaceVisuals.isAlpha(player.getUUID());
        }
        return WerewolfSkillEffects.isAlphaForm(player.getUUID());
    }
}
