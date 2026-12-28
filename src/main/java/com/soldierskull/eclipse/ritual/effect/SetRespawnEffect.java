package com.soldierskull.eclipse.ritual.effect;

import com.soldierskull.eclipse.ritual.RitualContext;
import com.soldierskull.eclipse.ritual.RitualEffect;

import net.minecraft.entity.player.ServerPlayerEntity;

/** Define o ponto de renascimento do iniciador no altar (vale mesmo sem cama). */
public class SetRespawnEffect implements RitualEffect {

    @Override
    public void apply(RitualContext context) {
        ServerPlayerEntity player = RitualEffectUtil.initiator(context);
        if (player == null) {
            return;
        }
        player.setRespawnPosition(context.getWorld().dimension(), context.getAltarPos().above(), 0.0F, true, true);
    }
}
