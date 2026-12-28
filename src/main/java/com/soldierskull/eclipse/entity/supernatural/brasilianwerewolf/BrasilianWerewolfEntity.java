package com.soldierskull.eclipse.entity.supernatural.brasilianwerewolf;

import com.soldierskull.eclipse.entity.supernatural.ISupernaturalMob;
import com.soldierskull.eclipse.entity.supernatural.SupernaturalOrigin;
import com.soldierskull.eclipse.entity.supernatural.SupernaturalRank;
import com.soldierskull.eclipse.entity.supernatural.ai.SupernaturalAi;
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
    private static final int ROAR_POISON_TICKS = 6 * 20;  // 6s de Veneno (antes 10s sem pausa)

    private static final DataParameter<Integer> ATTACK_TICKS =
            EntityDataManager.defineId(BrasilianWerewolfEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> STOMP_WINDUP =
            EntityDataManager.defineId(BrasilianWerewolfEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> ROAR_TICKS =
            EntityDataManager.defineId(BrasilianWerewolfEntity.class, DataSerializers.INT);

    private final ServerBossInfo bossInfo =
            (ServerBossInfo) (new ServerBossInfo(this.getDisplayName(), BossInfo.Color.RED, BossInfo.Overlay.NOTCHED_10))
                    .setDarkenScreen(false);

    private static final java.util.UUID ENRAGE_ID = java.util.UUID.fromString("a7c1d2e3-4b5f-4a60-9d71-8e92a3b4c5d6");
    private static final int STAGGER_AFTER_STOMP = 24;   // 1,2s sem golpear depois da pisada (janela de ataque)

    private int stompCooldown = 60;
    private int roarCooldown = 40;
    private int staggerTicks = 0;
    private boolean enraged = false;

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
        this.goalSelector.addGoal(0, new net.minecraft.entity.ai.goal.SwimGoal(this));
        this.targetSelector.addGoal(0, new net.minecraft.entity.ai.goal.HurtByTargetGoal(this));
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
        if (this.staggerTicks > 0) {
            this.staggerTicks--;
        }
        if (this.tickCount % 10 == 0) {
            updateEnrage();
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

    /**
     * Abaixo de 50% da vida o chefe se enfurece: +15% de velocidade e pisada/grito mais frequentes.
     * Ruge uma vez ao entrar nessa fase (aviso para o jogador).
     */
    private void updateEnrage() {
        boolean low = this.getHealth() < this.getMaxHealth() * 0.5F;
        net.minecraft.entity.ai.attributes.ModifiableAttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }
        if (low && !this.enraged) {
            this.enraged = true;
            speed.addTransientModifier(new net.minecraft.entity.ai.attributes.AttributeModifier(
                    ENRAGE_ID, "Brasilian enrage", 0.15D, net.minecraft.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_TOTAL));
            this.roarCooldown = 0; // grito imediato
            this.playSound(com.soldierskull.eclipse.entity.supernatural.ModMobSounds.BRASILIAN_WEREWOLF_ROAR.get(), 3.0F, 1.0F);
        } else if (!low && this.enraged) {
            this.enraged = false;
            speed.removeModifier(ENRAGE_ID);
        }
    }

    /** Fator dos cooldowns: 0,7 enfurecido. */
    private float cooldownFactor() {
        return this.enraged ? 0.7F : 1.0F;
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
        return com.soldierskull.eclipse.entity.supernatural.ModMobSounds.BRASILIAN_WEREWOLF_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return com.soldierskull.eclipse.entity.supernatural.ModMobSounds.BRASILIAN_WEREWOLF_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return com.soldierskull.eclipse.entity.supernatural.ModMobSounds.BRASILIAN_WEREWOLF_DEATH.get();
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
        private int repath;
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
            if (mob.getAttackTicks() > 0 || mob.staggerTicks > 0) {
                mob.getNavigation().stop();
                return;
            }
            double dist = mob.distanceToSqr(target);
            if (dist > mob.reachSqr(target)) {
                // recalcular o caminho todo tick é caro (A* por tick): refaz a cada 10 ticks ou quando termina
                if (--repath <= 0 || mob.getNavigation().isDone()) {
                    repath = 10;
                    mob.getNavigation().moveTo(target, 1.0D);
                }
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
                    && mob.getAttackTicks() <= 0 && mob.staggerTicks <= 0
                    && mob.distanceTo(mob.getTarget()) <= STOMP_RADIUS;
        }

        @Override
        public void start() {
            windupTicks = STOMP_WINDUP_TICKS;
            mob.entityData.set(STOMP_WINDUP, windupTicks);
            mob.playSound(com.soldierskull.eclipse.entity.supernatural.ModMobSounds.BRASILIAN_WEREWOLF_STOMP_WINDUP.get(), 1.4F, 1.0F);
            mob.getNavigation().stop();
        }

        @Override
        public void tick() {
            if (windupTicks > 0) {
                windupTicks--;
                mob.entityData.set(STOMP_WINDUP, windupTicks);
                if (windupTicks == 0) {
                    stomp();
                    mob.stompCooldown = Math.round((3 + mob.random.nextInt(3)) * 20 * mob.cooldownFactor());
                    mob.staggerTicks = STAGGER_AFTER_STOMP; // cansado: janela para o jogador contra-atacar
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
                if (!SupernaturalAi.isValidAoeTarget(mob, entity) || SupernaturalAi.jumpedOver(mob, entity)) {
                    continue; // quem pula a onda de choque não toma dano
                }
                entity.hurt(DamageSource.mobAttack(mob), STOMP_DAMAGE);
                double dx = entity.getX() - mob.getX();
                double dz = entity.getZ() - mob.getZ();
                entity.knockback(2.4F, -dx, -dz);
            }
            mob.playSound(com.soldierskull.eclipse.entity.supernatural.ModMobSounds.BRASILIAN_WEREWOLF_STOMP.get(), 2.0F, 1.0F);
        }
    }

    /** Grito: raio 24, exige linha de visão, Veneno 6s, a cada 10s. */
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
            mob.playSound(com.soldierskull.eclipse.entity.supernatural.ModMobSounds.BRASILIAN_WEREWOLF_ROAR.get(), 3.0F, 1.0F);
            mob.entityData.set(ROAR_TICKS, ROAR_DURATION);
            List<LivingEntity> hit = mob.level.getEntitiesOfClass(LivingEntity.class,
                    mob.getBoundingBox().inflate(ROAR_RADIUS));
            for (LivingEntity entity : hit) {
                if (!SupernaturalAi.isValidAoeTarget(mob, entity) || !mob.canSee(entity)) {
                    continue; // o grito não atravessa paredes
                }
                entity.addEffect(new EffectInstance(Effects.POISON, ROAR_POISON_TICKS, 0));
            }
            mob.roarCooldown = Math.round(10 * 20 * mob.cooldownFactor()); // 10s (7s enfurecido)
        }

        @Override
        public boolean canContinueToUse() {
            return false; // acao instantanea
        }
    }

    @Override
    protected void playStepSound(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        this.playSound(com.soldierskull.eclipse.entity.supernatural.ModMobSounds.BRASILIAN_WEREWOLF_STEP.get(), 0.6F, 1.0F);
    }
}
