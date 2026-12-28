package com.soldierskull.eclipse.ritual.effect;

import java.util.ArrayList;
import java.util.List;

import com.soldierskull.eclipse.ritual.RitualContext;
import com.soldierskull.eclipse.ritual.RitualEffect;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.math.BlockPos;

/**
 * Concede efeitos de pocao ao iniciador e, se {@code radius > 0}, a todos os jogadores a ate {@code radius} blocos
 * do altar (bencao em grupo).
 */
public class BlessingEffect implements RitualEffect {

    /** Um efeito e seu nivel (0 = nivel I). */
    public static final class Spec {
        final Effect effect;
        final int amplifier;

        public Spec(Effect effect, int amplifier) {
            this.effect = effect;
            this.amplifier = amplifier;
        }
    }

    private final int radius;
    private final int durationTicks;
    private final Spec[] specs;

    public BlessingEffect(int radius, int durationTicks, Spec... specs) {
        this.radius = radius;
        this.durationTicks = durationTicks;
        this.specs = specs;
    }

    @Override
    public void apply(RitualContext context) {
        List<ServerPlayerEntity> targets = new ArrayList<>();
        ServerPlayerEntity initiator = RitualEffectUtil.initiator(context);
        if (initiator != null) {
            targets.add(initiator);
        }
        if (this.radius > 0) {
            BlockPos pos = context.getAltarPos();
            double limit = (double) this.radius * this.radius;
            for (ServerPlayerEntity other : context.getWorld().getPlayers(p ->
                    p.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= limit)) {
                if (!targets.contains(other)) {
                    targets.add(other);
                }
            }
        }
        for (ServerPlayerEntity player : targets) {
            for (Spec spec : this.specs) {
                player.addEffect(new EffectInstance(spec.effect, this.durationTicks, spec.amplifier));
            }
        }
    }
}
