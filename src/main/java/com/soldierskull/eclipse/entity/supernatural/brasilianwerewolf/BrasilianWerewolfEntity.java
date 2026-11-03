package com.soldierskull.eclipse.entity.supernatural.brasilianwerewolf;

import com.soldierskull.eclipse.entity.supernatural.ISupernaturalMob;
import com.soldierskull.eclipse.entity.supernatural.SupernaturalOrigin;
import com.soldierskull.eclipse.entity.supernatural.SupernaturalRank;
import com.soldierskull.eclipse.player.stats.PlayerStatsProvider;
import com.soldierskull.eclipse.player.stats.ReputationFaction;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.world.BossInfo;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerBossInfo;

import java.util.EnumSet;
import java.util.List;

/**
 * Brasilian Werewolf - BOSS. Versao "2x" do Mapinguari em todos os aspectos:
 *
 *   vida 200 -> 400            dano de ataque 10 -> 20
 *   velocidade 0.25 -> 0.50    alcance de visao 32 -> 64
 *   pisada: raio 4 -> 8, dano 10 -> 20, empurrao 1.2 -> 2.4, recarga 2x mais rapida
 *   grito: raio 12 -> 24, veneno 5s -> 10s, duracao da animacao 16 -> 32 ticks, recarga 2x mais rapida
 *   XP 60 -> 120, reputacao Hunter +15 -> +30, tamanho 2x (hitbox e modelo)
 *
 * Rank BOSS: excluido dos bonus/duplicacao do Eclipse (EclipseCombatEvents.EXCLUDED_TYPES
 * e canChangeDimensions() == false), sem despawn natural, com barra de boss.
 * Nasce via {@link BrasilianWerewolfSpawnHandler} (noites de lua cheia / Eclipse).
 *
 * Animacao: ATTACK_TICKS, STOMP_WINDUP e ROAR_TICKS sao sincronizados para o
 * {@link BrasilianWerewolfModel} (cliente) animar golpe, pisada e grito.
 */
public class BrasilianWerewolfEntity extends MonsterEntity implements ISupernaturalMob {

    /** Escala visual do modelo (Blockbench: ~1.3 blocos de altura) - ver Renderer. */
    public static final float MODEL_SCALE = 3.0F;

    public static final int ATTACK_ANIM_TICKS = 19;   // ATAQUE = 0.95s
    private static final int ATTACK_HIT_TICK = 9;     // contato ~0.5s da animacao
    private static final int ROAR_DURATION = 32;      // 2x o Mapinguari (16)
    private static final int STOMP_WINDUP_TICKS = 16;
    private static final int DEATH_TICKS = 40;        // MORTE = 1.6s + segura o ultimo quadro

    private static final double STOMP_RADIUS = 8.0D;  // 2x (4)
    private static final float STOMP_DAMAGE = 20.0F;  // 2x (10)
    private static final double ROAR_RADIUS = 24.0D;  // 2x (12)
    private static final int ROAR_POISON_TICKS = 10 * 20; // 2x (5s)

    private static final DataParameter<Integer> ATTACK_TICKS =
            EntityDataManager.defineId(BrasilianWerewolfEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> STOMP_WINDUP =
            EntityDataManager.defineId(BrasilianWerewolfEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> ROAR_TICKS =
            EntityDataManager.defineId(BrasilianWerewolfEntity.class, DataSerializers.INT);

    private final ServerBossInfo bossInfo =
            (ServerBossInfo) (new ServerBossInfo(this.getDisplayName(), BossInfo.Color.RED, BossInfo.Overlay.NOTCHED_10))
                    .setDarkenScreen(false);

    private int stompCooldown = 60;
    private int roarCooldown = 40;

    public BrasilianWerewolfEntity(EntityType<? extends MonsterEntity> type, World world) {
        super(type, world);
        this.xpReward = 120;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ATTACK_TICKS, 0);
        this.entityData.define(STOMP_WINDUP, 0);
        this.entityData.define(ROAR_TICKS, 0);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 400.0D)          // Mapinguari 200
                .add(Attributes.ATTACK_DAMAGE, 20.0D)        // Mapinguari 10
                .add(Attributes.MOVEMENT_SPEED, 0.50D)       // Mapinguari 0.25
                .add(Attributes.FOLLOW_RANGE, 64.0D)         // Mapinguari 32
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D); // Mapinguari 0.8 (2x = 1.6, limitado a 1.0)
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new StompGoal(this));
        this.goalSelector.addGoal(2, new RoarGoal(this));
        this.goalSelector.addGoal(3, new BossMeleeGoal(this));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomWalkingGoal(this, 0.8D));
        this.goalSelector.addGoal(5, new LookRandomlyGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, true));
    }

    // ---------- Tick ----------

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level.isClientSide) {
            return;
        }
        if (this.stompCooldown > 0) {
            this.stompCooldown--;
        }
        if (this.roarCooldown > 0) {
            this.roarCooldown--;
        }
        int roar = this.entityData.get(ROAR_TICKS);
        if (roar > 0) {
            this.entityData.set(ROAR_TICKS, roar - 1);
        }
        int atk = this.entityData.get(ATTACK_TICKS);
        if (atk > 0) {
            atk--;
            this.entityData.set(ATTACK_TICKS, atk);
            if (atk == ATTACK_HIT_TICK) {
                // golpe no instante do contato da animacao
                LivingEntity target = this.getTarget();
                if (target != null && target.isAlive()
                        && this.distanceToSqr(target) <= reachSqr(target) * 1.3D) {
                    this.doHurtTarget(target);
                }
            }
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.bossInfo.setPercent(this.getHealth() / this.getMaxHealth());
    }

    @Override
    public void startSeenByPlayer(ServerPlayerEntity player) {
        super.startSeenByPlayer(player);
        this.bossInfo.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayerEntity player) {
        super.stopSeenByPlayer(player);
        this.bossInfo.removePlayer(player);
    }

    /** Alcance de golpe: proporcional ao tamanho (hitbox 2x). */
    private double reachSqr(LivingEntity target) {
        double w = this.getBbWidth() * 2.0D;
        return w * w + target.getBbWidth();
    }

    // ---------- Boss ----------

    @Override
    public boolean removeWhenFarAway(double distanceSq) {
        return false;
    }

    /** Marca de boss: nao atravessa dimensoes (tambem exclui do Eclipse via isExcluded). */
    @Override
    public boolean canChangeDimensions() {
        return false;
    }

    @Override
    public void die(DamageSource source) {
        if (!this.level.isClientSide && source.getEntity() instanceof PlayerEntity) {
            PlayerEntity killer = (PlayerEntity) source.getEntity();
            killer.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP).ifPresent(stats ->
                    stats.addReputation(ReputationFaction.HUNTERS, 30));
        }
        super.die(source);
    }

    /** Morte mais longa que a vanilla (20 ticks) para caber a animacao MORTE inteira. */
    @Override
    protected void tickDeath() {
        ++this.deathTime;
        if (this.deathTime >= DEATH_TICKS && !this.level.isClientSide && !this.removed) {
            this.level.broadcastEntityEvent(this, (byte) 60);
            this.remove();
        }
    }

    @Override
    public SupernaturalOrigin getSupernaturalOrigin() {
        return SupernaturalOrigin.OVERWORLD_SUPERNATURAL;
    }

    @Override
    public SupernaturalRank getSupernaturalRank() {
        return SupernaturalRank.BOSS;
    }

    // ---------- Sons ----------

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WOLF_GROWL;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WOLF_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WOLF_DEATH;
    }

    // ---------- Consultado pelo BrasilianWerewolfModel (cliente) ----------

    /** Ticks restantes da animacao de golpe (0 = nao esta atacando). */
    public int getAttackTicks() {
        return this.entityData.get(ATTACK_TICKS);
    }

    /** 0 = idle; sobe ate 16 (preparacao) e volta a 0 no tick do impacto. */
    public int getStompWindupTicks() {
        return this.entityData.get(STOMP_WINDUP);
    }

    public boolean isRoaring() {
        return this.entityData.get(ROAR_TICKS) > 0;
    }

    public float getRoarProgress() {
        return 1.0F - (this.entityData.get(ROAR_TICKS) / (float) ROAR_DURATION);
    }

    // ---------- Goals ----------

    /** Golpe corpo a corpo com animacao: o dano cai no instante do contato (aiStep). */
    static class BossMeleeGoal extends Goal {
        private final BrasilianWerewolfEntity mob;
        private int cooldown = 0;

        BossMeleeGoal(BrasilianWerewolfEntity mob) {
            this.mob = mob;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = mob.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void tick() {
            LivingEntity target = mob.getTarget();
            if (target == null) {
                return;
            }
            mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (cooldown > 0) {
                cooldown--;
            }
            if (mob.getAttackTicks() > 0) {
                mob.getNavigation().stop();
                return;
            }
            double dist = mob.distanceToSqr(target);
            if (dist > mob.reachSqr(target)) {
                mob.getNavigation().moveTo(target, 1.0D);
            } else {
                mob.getNavigation().stop();
                if (cooldown <= 0 && mob.getSensing().canSee(target)) {
                    cooldown = 30;
                    mob.entityData.set(ATTACK_TICKS, ATTACK_ANIM_TICKS);
                }
            }
        }
    }

    /** Pisada: empina, ~0.8s de preparacao, AoE de raio 8. */
    static class StompGoal extends Goal {
        private final BrasilianWerewolfEntity mob;
        private int windupTicks = -1;

        StompGoal(BrasilianWerewolfEntity mob) {
            this.mob = mob;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return mob.stompCooldown <= 0 && mob.getTarget() != null
                    && mob.getAttackTicks() <= 0
                    && mob.distanceTo(mob.getTarget()) <= STOMP_RADIUS;
        }

        @Override
        public void start() {
            windupTicks = STOMP_WINDUP_TICKS;
            mob.entityData.set(STOMP_WINDUP, windupTicks);
            mob.playSound(SoundEvents.RAVAGER_ROAR, 1.5F, 0.5F);
            mob.getNavigation().stop();
        }

        @Override
        public void tick() {
            if (windupTicks > 0) {
                windupTicks--;
                mob.entityData.set(STOMP_WINDUP, windupTicks);
                if (windupTicks == 0) {
                    stomp();
                    mob.stompCooldown = (3 + mob.random.nextInt(3)) * 20; // 2x mais rapido que o Mapinguari (5-8s)
                }
            }
        }

        @Override
        public boolean canContinueToUse() {
            return windupTicks > 0;
        }

        @Override
        public void stop() {
            windupTicks = -1;
            mob.entityData.set(STOMP_WINDUP, 0);
        }

        private void stomp() {
            List<LivingEntity> hit = mob.level.getEntitiesOfClass(LivingEntity.class,
                    mob.getBoundingBox().inflate(STOMP_RADIUS));
            for (LivingEntity entity : hit) {
                if (entity == mob || entity instanceof IMob || entity instanceof ISupernaturalMob) {
                    continue;
                }
                entity.hurt(DamageSource.mobAttack(mob), STOMP_DAMAGE);
                double dx = entity.getX() - mob.getX();
                double dz = entity.getZ() - mob.getZ();
                entity.knockback(2.4F, -dx, -dz);
            }
            mob.playSound(SoundEvents.GENERIC_BIG_FALL, 2.0F, 0.5F);
        }
    }

    /** Grito: raio 24, atravessa paredes, Veneno 10s. */
    static class RoarGoal extends Goal {
        private final BrasilianWerewolfEntity mob;

        RoarGoal(BrasilianWerewolfEntity mob) {
            this.mob = mob;
        }

        @Override
        public boolean canUse() {
            return mob.roarCooldown <= 0 && mob.getTarget() != null
                    && mob.distanceTo(mob.getTarget()) <= ROAR_RADIUS;
        }

        @Override
        public void start() {
            mob.playSound(SoundEvents.WOLF_HOWL, 3.0F, 0.4F);
            mob.entityData.set(ROAR_TICKS, ROAR_DURATION);
            List<LivingEntity> hit = mob.level.getEntitiesOfClass(LivingEntity.class,
                    mob.getBoundingBox().inflate(ROAR_RADIUS));
            for (LivingEntity entity : hit) {
                if (entity == mob || entity instanceof IMob || entity instanceof ISupernaturalMob) {
                    continue;
                }
                entity.addEffect(new EffectInstance(Effects.POISON, ROAR_POISON_TICKS, 0));
            }
            mob.roarCooldown = 5 * 20; // 2x mais rapido que o Mapinguari (10s)
        }

        @Override
        public boolean canContinueToUse() {
            return false; // acao instantanea
        }
    }
}
