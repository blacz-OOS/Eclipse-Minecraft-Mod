package com.soldierskull.eclipse.entity.supernatural.voidobserver;

import com.soldierskull.eclipse.entity.supernatural.ISupernaturalMob;
import com.soldierskull.eclipse.entity.supernatural.SupernaturalOrigin;
import com.soldierskull.eclipse.entity.supernatural.SupernaturalRank;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.controller.FlyingMovementController;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import com.soldierskull.eclipse.particle.ModParticleTypes;

import java.util.EnumSet;

/**
 * Vazio Observador (item 13.5). Voa, mantem distancia 8-12 blocos do
 * jogador (recua se < 8, aproxima se > 12), precisa de linha de visao
 * pra atacar, dispara um laser a cada ~3s.
 *
 *
 * Animacao: windup, pulso de "travou no alvo" e relaxamento pos-tiro
 * sincronizados via SynchedEntityData pro VoidObserverModel.
 */
public class VoidObserverEntity extends MonsterEntity implements ISupernaturalMob {

    private static final int WINDUP_DURATION = 6;   // ~0.3s de preparacao antes do tiro
    private static final int POST_FIRE_DURATION = 6; // ~0.3s de relaxamento apos o tiro
    private static final int LOCK_PULSE_DURATION = 6;

    private static final float LASER_DAMAGE = 4.0F;
    private static final float LASER_KNOCKBACK = 1.4F;

    private static final DataParameter<Boolean> TARGET_LOCKED =
            EntityDataManager.defineId(VoidObserverEntity.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Integer> LOCK_PULSE_TICKS =
            EntityDataManager.defineId(VoidObserverEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> WINDUP_TICKS =
            EntityDataManager.defineId(VoidObserverEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> POST_FIRE_TICKS =
            EntityDataManager.defineId(VoidObserverEntity.class, DataSerializers.INT);

    public VoidObserverEntity(EntityType<? extends MonsterEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.moveControl = new FlyingMovementController(this, 10, true);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(TARGET_LOCKED, false);
        this.entityData.define(LOCK_PULSE_TICKS, 0);
        this.entityData.define(WINDUP_TICKS, 0);
        this.entityData.define(POST_FIRE_TICKS, 0);
    }

    @Override
    public void setTarget(LivingEntity target) {
        boolean acquiring = target != null && this.getTarget() == null;
        super.setTarget(target);
        if (!this.level.isClientSide) {
            this.entityData.set(TARGET_LOCKED, target != null);
            if (acquiring) {
                this.entityData.set(LOCK_PULSE_TICKS, LOCK_PULSE_DURATION);
            }
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level.isClientSide) return;
        if (this.entityData.get(LOCK_PULSE_TICKS) > 0) {
            this.entityData.set(LOCK_PULSE_TICKS, this.entityData.get(LOCK_PULSE_TICKS) - 1);
        }
        if (this.entityData.get(POST_FIRE_TICKS) > 0) {
            this.entityData.set(POST_FIRE_TICKS, this.entityData.get(POST_FIRE_TICKS) - 1);
        }
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 18.0D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.FLYING_SPEED, 0.22D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new KeepDistanceAndShootGoal(this));
        this.targetSelector.addGoal(1, new net.minecraft.entity.ai.goal.NearestAttackableTargetGoal<>(
                this, PlayerEntity.class, true));
    }

    @Override
    public SupernaturalOrigin getSupernaturalOrigin() {
        return SupernaturalOrigin.ABYSSAL;
    }

    @Override
    public SupernaturalRank getSupernaturalRank() {
        return SupernaturalRank.COMMON;
    }

    // ---------- Consultado pelo VoidObserverModel (cliente) ----------

    public boolean isTargetLocked() {
        return this.entityData.get(TARGET_LOCKED);
    }

    public boolean isLockPulseActive() {
        return this.entityData.get(LOCK_PULSE_TICKS) > 0;
    }

    public boolean isWindingUp() {
        return this.entityData.get(WINDUP_TICKS) > 0;
    }

    public float getWindupProgress() {
        return this.entityData.get(WINDUP_TICKS) / (float) WINDUP_DURATION;
    }

    public boolean isPostFire() {
        return this.entityData.get(POST_FIRE_TICKS) > 0;
    }

    public int getDeathTime() {
        return this.deathTime;
    }

    static class KeepDistanceAndShootGoal extends Goal {
        private final VoidObserverEntity mob;
        private int shootCooldown = 0;
        private int windup = 0;

        KeepDistanceAndShootGoal(VoidObserverEntity mob) {
            this.mob = mob;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return mob.getTarget() != null && mob.getTarget().isAlive();
        }

        @Override
        public void tick() {
            LivingEntity target = mob.getTarget();
            if (target == null) return;

            mob.getLookControl().setLookAt(target, 30F, 30F);
            double dist = mob.distanceTo(target);

            // durante a preparacao do tiro, para de se mover (spec: "pequena pausa")
            if (windup <= 0) {
                // altura sempre relativa ao alvo (baixa e estavel) - nunca deriva pra cima
                double hoverY = target.getY() + 1.0D;

                if (dist < 8.0D) {
                    // vetor de afastamento so no plano horizontal, pra nao empurrar o mob pra cima ao recuar
                    Vector3d away = new Vector3d(
                            mob.getX() - target.getX(),
                            0.0D,
                            mob.getZ() - target.getZ()
                    ).normalize();
                    Vector3d dest = mob.position().add(away.scale(3));
                    mob.getMoveControl().setWantedPosition(dest.x, hoverY, dest.z, 1.0D);
                } else if (dist > 12.0D) {
                    mob.getMoveControl().setWantedPosition(target.getX(), hoverY, target.getZ(), 1.0D);
                } else {
                    mob.getMoveControl().setWantedPosition(mob.getX(), hoverY, mob.getZ(), 0.0D);
                }
            }

            if (shootCooldown > 0) shootCooldown--;
            boolean hasLineOfSight = mob.getSensing().canSee(target);

            if (windup > 0) {
                windup--;
                mob.entityData.set(WINDUP_TICKS, windup);
                if (windup <= 0) {
                    shoot(target);
                    shootCooldown = 3 * 20;
                    mob.entityData.set(POST_FIRE_TICKS, POST_FIRE_DURATION);
                }
            } else if (hasLineOfSight && shootCooldown <= 0 && dist <= 16.0D) {
                windup = WINDUP_DURATION;
                mob.entityData.set(WINDUP_TICKS, windup);
                mob.playSound(com.soldierskull.eclipse.entity.supernatural.ModMobSounds.VOID_OBSERVER_CHARGE.get(), 0.6F, 1.0F); // aviso sonoro do tiro
            }
        }

        /**
         * O laser E o dano: instantaneo (hitscan), sem projetil fisico.
         * O feixe termina no primeiro bloco no caminho; se algo bloquear,
         * nao ha dano.
         */
        private void shoot(LivingEntity target) {
            Vector3d from = mob.getEyePosition(1.0F);
            Vector3d to = new Vector3d(target.getX(), target.getY(0.5D), target.getZ());

            RayTraceResult blockHit = mob.level.clip(new RayTraceContext(
                    from, to,
                    RayTraceContext.BlockMode.COLLIDER,
                    RayTraceContext.FluidMode.NONE,
                    mob));
            boolean blocked = blockHit.getType() != RayTraceResult.Type.MISS;
            Vector3d end = blocked ? blockHit.getLocation() : to;

            if (!blocked) {
                target.hurt(DamageSource.mobAttack(mob), LASER_DAMAGE);
                // empurra o alvo para LONGE do observador
                target.knockback(LASER_KNOCKBACK,
                        mob.getX() - target.getX(),
                        mob.getZ() - target.getZ());
            }

            mob.playSound(com.soldierskull.eclipse.entity.supernatural.ModMobSounds.VOID_OBSERVER_SHOOT.get(), 1.0F, 1.0F);

            // feixe de particulas ate o ponto final, gerado so neste instante
            spawnLaserBeam(mob.level, from, end);
        }

        /**
         * Gera uma sequencia de particulas de laser em linha reta entre "from"
         * e "to", com pequeno espacamento entre elas, formando visualmente um
         * feixe continuo. So e chamada no instante do tiro (dentro de shoot()),
         * entao nao tem custo nenhum enquanto o Void Observer nao esta atacando.
         */
        private static void spawnLaserBeam(World world, Vector3d from, Vector3d to) {
            if (!(world instanceof ServerWorld)) return;
            ServerWorld serverWorld = (ServerWorld) world;

            double dx = to.x - from.x;
            double dy = to.y - from.y;
            double dz = to.z - from.z;
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (distance < 0.0001D) return;

            double spacing = 0.35D; // espacamento entre particulas do feixe
            int steps = Math.max(1, (int) Math.ceil(distance / spacing));

            for (int i = 0; i <= steps; i++) {
                double t = (double) i / steps;
                double px = from.x + dx * t;
                double py = from.y + dy * t;
                double pz = from.z + dz * t;

                // count = 0 manda exatamente 1 particula parada (sem espalhamento
                // aleatorio) na posicao exata
                serverWorld.sendParticles(ModParticleTypes.LASER.get(), px, py, pz, 0, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    @Override
    protected net.minecraft.util.SoundEvent getAmbientSound() {
        return com.soldierskull.eclipse.entity.supernatural.ModMobSounds.VOID_OBSERVER_AMBIENT.get();
    }

    @Override
    protected net.minecraft.util.SoundEvent getHurtSound(net.minecraft.util.DamageSource source) {
        return com.soldierskull.eclipse.entity.supernatural.ModMobSounds.VOID_OBSERVER_HURT.get();
    }

    @Override
    protected net.minecraft.util.SoundEvent getDeathSound() {
        return com.soldierskull.eclipse.entity.supernatural.ModMobSounds.VOID_OBSERVER_DEATH.get();
    }
}
