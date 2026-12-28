package com.soldierskull.eclipse.entity.supernatural.hispowerewolf;

import java.util.EnumSet;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;

/**
 * Investida do Lobisomem Hispo: com a presa entre 4 e 9 blocos, em linha de visão, ele AGACHA rosnando
 * (~0,6s, parado: o aviso para o jogador esquivar ou se preparar) e só então salta sobre ela.
 * Se encosta no alvo durante o salto, ataca com Sangramento garantido. Ao pousar fica ofegante e imóvel
 * (HispoWerewolfEntity.startRecovery) - a janela para esquivar e contra-atacar.
 */
public class HispoPounceGoal extends Goal {

    private static final double MIN_DIST_SQR = 16.0D;
    private static final double MAX_DIST_SQR = 81.0D;
    private static final int COOLDOWN_BASE = 100;
    private static final int COOLDOWN_RANDOM = 60;
    private static final int MAX_AIR_TICKS = 40;
    private static final int CROUCH_TICKS = 12;

    private final HispoWerewolfEntity mob;
    private LivingEntity target;
    private int nextAllowedTick;
    private int airTicks;
    private int crouch;
    private boolean hit;

    public HispoPounceGoal(HispoWerewolfEntity mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Goal.Flag.JUMP, Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.mob.tickCount < this.nextAllowedTick) {
            return false;
        }
        LivingEntity t = this.mob.getTarget();
        if (t == null || !t.isAlive() || !this.mob.isOnGround() || !this.mob.canSee(t)) {
            return false;
        }
        double d = this.mob.distanceToSqr(t);
        if (d < MIN_DIST_SQR || d > MAX_DIST_SQR) {
            return false;
        }
        return this.mob.getRandom().nextInt(5) == 0;
    }

    @Override
    public boolean canContinueToUse() {
        if (this.target == null || !this.target.isAlive()) {
            return false;
        }
        if (this.crouch > 0) {
            return this.mob.canSee(this.target);   // perdeu a presa de vista: desiste do salto
        }
        return this.airTicks < MAX_AIR_TICKS && (this.airTicks < 4 || !this.mob.isOnGround());
    }

    @Override
    public void start() {
        this.target = this.mob.getTarget();
        this.airTicks = 0;
        this.hit = false;
        this.crouch = CROUCH_TICKS;
        this.mob.getNavigation().stop();
        this.mob.setHispoState(HispoWerewolfEntity.STATE_CROUCHING);
        this.mob.playSound(HispoSounds.HISPO_AMBIENT.get(), 1.2F, 0.6F);   // rosnado grave de aviso
    }

    /** Salta na direção de ONDE A PRESA ESTÁ agora (quem se moveu durante o aviso esquiva). */
    private void leap() {
        double dx = this.target.getX() - this.mob.getX();
        double dz = this.target.getZ() - this.mob.getZ();
        double len = Math.max(Math.sqrt(dx * dx + dz * dz), 0.001D);
        this.mob.setDeltaMovement(dx / len * 1.15D, 0.45D, dz / len * 1.15D);
        this.mob.setHispoState(HispoWerewolfEntity.STATE_LEAPING);
        this.mob.playSound(HispoSounds.HISPO_POUNCE.get(), 1.0F, 1.0F);
    }

    @Override
    public void tick() {
        if (this.crouch > 0) {
            this.mob.getNavigation().stop();
            this.mob.getLookControl().setLookAt(this.target, 60.0F, 60.0F);
            if (--this.crouch == 0) {
                leap();
            }
            return;
        }
        this.airTicks++;
        this.mob.getLookControl().setLookAt(this.target, 30.0F, 30.0F);
        if (!this.hit && this.mob.getBoundingBox().inflate(0.5D).intersects(this.target.getBoundingBox())) {
            this.hit = true;
            this.mob.pounceHit(this.target);
        }
    }

    @Override
    public void stop() {
        boolean jumped = this.airTicks >= 4;
        this.crouch = 0;
        this.target = null;
        this.nextAllowedTick = this.mob.tickCount + COOLDOWN_BASE + this.mob.getRandom().nextInt(COOLDOWN_RANDOM);
        if (jumped) {
            this.mob.startRecovery(this.hit ? 25 : 40);
        } else {
            this.mob.setHispoState(HispoWerewolfEntity.STATE_NORMAL);
        }
    }
}
