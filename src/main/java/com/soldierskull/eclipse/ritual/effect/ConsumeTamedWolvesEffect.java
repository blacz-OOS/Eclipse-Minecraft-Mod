package com.soldierskull.eclipse.ritual.effect;

import com.soldierskull.eclipse.ritual.RitualContext;
import com.soldierskull.eclipse.ritual.RitualEffect;
import com.soldierskull.eclipse.ritual.requirement.TamedWolvesNearbyRequirement;

import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.particles.ParticleTypes;

import java.util.List;

/**
 * "Sacrifica" N lobos domesticados dentro do círculo quando o ritual
 * completa. Re-escaneia a mesma área do {@link TamedWolvesNearbyRequirement}
 * (mesma função estática, então os dois sempre concordam sobre "dentro
 * do círculo"). Se por algum motivo houver menos lobos que o pedido na
 * hora de aplicar (o requisito já garantiu isso ao longo do ritual, então
 * só acontece em corrida muito rara), consome os que existirem.
 */
public class ConsumeTamedWolvesEffect implements RitualEffect {

    private final int count;

    public ConsumeTamedWolvesEffect(int count) {
        this.count = count;
    }

    @Override
    public void apply(RitualContext context) {
        List<WolfEntity> wolves = TamedWolvesNearbyRequirement.findTamedWolves(context);
        int consumed = 0;
        for (WolfEntity wolf : wolves) {
            if (consumed >= this.count) {
                break;
            }
            context.getWorld().sendParticles(ParticleTypes.SOUL,
                    wolf.getX(), wolf.getY() + 0.5D, wolf.getZ(), 12, 0.3D, 0.4D, 0.3D, 0.02D);
            wolf.remove();
            consumed++;
        }
    }
}
