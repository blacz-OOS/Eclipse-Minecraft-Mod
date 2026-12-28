package com.soldierskull.eclipse.entity.supernatural.hispowerewolf;

import java.util.UUID;

import com.soldierskull.eclipse.effect.ModEffects;
import com.soldierskull.eclipse.entity.supernatural.ISupernaturalMob;
import com.soldierskull.eclipse.entity.supernatural.SupernaturalOrigin;
import com.soldierskull.eclipse.entity.supernatural.SupernaturalRank;
import com.soldierskull.eclipse.item.weapon.SilverWeapon;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Lobisomem Hispo: predador solitário do Overworld (florestas, taigas, planícies e savanas),
 * incomum mas não raro; só nasce à noite ou durante o Eclipse (ver OverworldSpawnPredicates).
 *
 *  - 40 de vida, dano 6, rápido; ganha +25% de velocidade com menos da metade da vida;
 *  - Investida (HispoPounceGoal): salta sobre a presa de 4 a 9 blocos; ao pousar fica ofegante
 *    e imóvel por um instante (janela de contra-ataque);
 *  - garras: 30% de chance de Sangramento I em cada golpe (a Investida sempre sangra);
 *  - prata causa 2x de dano, como em todo lobisomem;
 *  - caça jogadores e animais de fazenda (nunca animais domesticados).
 */
public class HispoWerewolfEntity extends MonsterEntity implements ISupernaturalMob {

    public static final int STATE_NORMAL = 0;
    public static final int STATE_LEAPING = 1;
    public static final int STATE_RECOVERING = 2;
    /** Agachado rosnando: aviso (~0,6s) antes do salto da Investida. */
    public static final int STATE_CROUCHING = 3;

    private static final float SILVER_MULTIPLIER = 2.0F;
    private static final float BLEED_CHANCE = 0.30F;
    private static final UUID ENRAGE_SPEED_ID = UUID.fromString("5e1b6f0a-9c3d-4b7e-8a21-3f5d7c9e1a42");

    private static final DataParameter<Integer> STATE =
            EntityDataManager.defineId(HispoWerewolfEntity.class, DataSerializers.INT);

    private int recoveryTicks;

    public HispoWerewolfEntity(EntityType<? extends MonsterEntity> type, World world) {
        super(type, world);
        this.xpReward = 12;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.5D)
                .add(Attributes.MOVEMENT_SPEED, 0.33D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.25D)
                .add(Attributes.ARMOR, 1.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(STATE, STATE_NORMAL);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new HispoPounceGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.25D, true));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomWalkingGoal(this, 0.9D));
        this.goalSelector.addGoal(4, new LookAtGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(5, new LookRandomlyGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AnimalEntity.class, 10, true, false,
                prey -> !(prey instanceof TameableEntity)));
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntitySize size) {
        return 1.2F;
    }

    // ---------- Estado (sincronizado para o modelo) ----------

    public int getHispoState() {
        return this.entityData.get(STATE);
    }

    void setHispoState(int state) {
        this.entityData.set(STATE, state);
    }

    /** Fica ofegante e imóvel (a IA inteira para: ver isImmobile) por {@code ticks}. */
    void startRecovery(int ticks) {
        this.recoveryTicks = ticks;
        setHispoState(STATE_RECOVERING);
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || this.recoveryTicks > 0;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level.isClientSide) {
            return;
        }
        if (this.recoveryTicks > 0 && --this.recoveryTicks == 0 && getHispoState() == STATE_RECOVERING) {
            setHispoState(STATE_NORMAL);
        }
        if (this.tickCount % 10 == 0) {
            updateEnrage();
        }
    }

    /** Com menos da metade da vida: +25% de velocidade (enfurecido). */
    private void updateEnrage() {
        ModifiableAttributeInstance speed = getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }
        boolean low = getHealth() < getMaxHealth() * 0.5F;
        AttributeModifier existing = speed.getModifier(ENRAGE_SPEED_ID);
        if (low && existing == null) {
            speed.addTransientModifier(new AttributeModifier(ENRAGE_SPEED_ID, "Hispo enrage", 0.25D, AttributeModifier.Operation.MULTIPLY_TOTAL));
        } else if (!low && existing != null) {
            speed.removeModifier(existing);
        }
    }

    // ---------- Combate ----------

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity && this.random.nextFloat() < BLEED_CHANCE) {
            ModEffects.applyBleeding((LivingEntity) target, 1);
        }
        return hit;
    }

    /** Golpe da Investida: dano normal + Sangramento garantido. */
    void pounceHit(LivingEntity target) {
        if (super.doHurtTarget(target)) {
            ModEffects.applyBleeding(target, 1);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        Entity attacker = source.getDirectEntity();
        if (attacker instanceof LivingEntity
                && ((LivingEntity) attacker).getMainHandItem().getItem() instanceof SilverWeapon) {
            amount *= SILVER_MULTIPLIER;
        }
        return super.hurt(source, amount);
    }

    // ---------- Sons ----------

    @Override
    protected SoundEvent getAmbientSound() {
        return HispoSounds.HISPO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return HispoSounds.HISPO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return HispoSounds.HISPO_DEATH.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.WOLF_STEP, 0.3F, 0.7F);
    }

    // ---------- Sobrenatural ----------

    @Override
    public SupernaturalOrigin getSupernaturalOrigin() {
        return SupernaturalOrigin.OVERWORLD_SUPERNATURAL;
    }

    @Override
    public SupernaturalRank getSupernaturalRank() {
        return SupernaturalRank.DANGEROUS;
    }

    // ---------- Consultado pelo HispoWerewolfModel (cliente) ----------

    public int getDeathTime() {
        return this.deathTime;
    }
}
