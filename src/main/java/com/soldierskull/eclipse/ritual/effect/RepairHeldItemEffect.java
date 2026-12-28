package com.soldierskull.eclipse.ritual.effect;

import com.soldierskull.eclipse.ritual.RitualContext;
import com.soldierskull.eclipse.ritual.RitualEffect;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;

/** Repara por completo o item que o iniciador segura na mao principal. */
public class RepairHeldItemEffect implements RitualEffect {

    @Override
    public void apply(RitualContext context) {
        ServerPlayerEntity player = RitualEffectUtil.initiator(context);
        if (player == null) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        if (!stack.isEmpty() && stack.isDamageableItem()) {
            stack.setDamageValue(0);
        }
    }
}
