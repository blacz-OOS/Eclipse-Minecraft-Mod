package com.soldierskull.eclipse.ritual.effect;

import java.util.ArrayList;
import java.util.List;

import com.soldierskull.eclipse.ritual.RitualContext;
import com.soldierskull.eclipse.ritual.RitualEffect;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;

/** Cura toda a vida do iniciador, apaga o fogo e remove os efeitos nocivos. */
public class HealInitiatorEffect implements RitualEffect {

    @Override
    public void apply(RitualContext context) {
        ServerPlayerEntity player = RitualEffectUtil.initiator(context);
        if (player == null) {
            return;
        }
        player.setHealth(player.getMaxHealth());
        player.clearFire();
        List<Effect> harmful = new ArrayList<>();
        for (EffectInstance instance : player.getActiveEffects()) {
            if (!instance.getEffect().isBeneficial()) {
                harmful.add(instance.getEffect());
            }
        }
        for (Effect effect : harmful) {
            player.removeEffect(effect);
        }
    }
}
