package com.soldierskull.eclipse.entity.supernatural.ghost.ai;

import com.soldierskull.eclipse.entity.supernatural.ghost.GhostEntity;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.Hand;

import java.util.EnumSet;

public class GhostAttackGoal extends Goal {
    private final GhostEntity ghost;
    private int attackTimer;

    public GhostAttackGoal(GhostEntity ghost) {
        this.ghost = ghost;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.ghost.getTarget();
        if (target != null && target.isAlive()) {
            // persegue de longe (antes só agia a menos de 4 blocos e nunca se aproximava)
            return this.ghost.distanceToSqr(target) <= 24.0D * 24.0D;
        }
        return false;
    }

    @Override
    public void start() {
        this.attackTimer = 0;
        this.ghost.setChasing(true);
    }

    @Override
    public void stop() {
        this.ghost.setChasing(false);
    }

    @Override
    public void tick() {
        LivingEntity target = this.ghost.getTarget();
        if (target != null) {
            this.ghost.getLookControl().setLookAt(target, 30.0F, 30.0F);
            double distanceSqr = this.ghost.distanceToSqr(target);
            this.attackTimer = Math.max(this.attackTimer - 1, 0);
            if (distanceSqr > 3.0D) {
                // desliza até o alvo (atravessa paredes) mais devagar que um jogador correndo
                net.minecraft.util.math.vector.Vector3d dir = new net.minecraft.util.math.vector.Vector3d(
                        target.getX() - this.ghost.getX(),
                        target.getY(0.6D) - this.ghost.getY(),
                        target.getZ() - this.ghost.getZ()).normalize().scale(0.16D);
                net.minecraft.util.math.vector.Vector3d v = this.ghost.getDeltaMovement();
                this.ghost.setDeltaMovement(v.scale(0.8D).add(dir.scale(0.2D)));
            }
            if (distanceSqr <= 6.25D && this.attackTimer <= 0) {
                this.attackTimer = 20; // Ataca a cada 1 segundo (20 ticks)
                this.ghost.setGhostInvisible(false); // revela-se ao atacar
                this.ghost.swing(Hand.MAIN_HAND);
                this.ghost.doHurtTarget(target);
            }
        }
    }
}