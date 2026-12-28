package com.soldierskull.eclipse.entity.supernatural.vampire;

import com.soldierskull.eclipse.entity.supernatural.ISupernaturalMob;
import com.soldierskull.eclipse.entity.supernatural.SupernaturalOrigin;
import com.soldierskull.eclipse.entity.supernatural.SupernaturalRank;
import com.soldierskull.eclipse.event.eclipse.EclipseEventManager;
import com.soldierskull.eclipse.item.weapon.SilverWeapon;
import net.minecraft.entity.CreatureAttribute;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

/**
 * Vampiro comum - entidade HOSTIL.
 *
 *  - ataca jogadores e revida de quem o ferir (chama os vizinhos);
 *  - cada golpe que acerta cura o vampiro em 50% do dano (sede de sangue);
 *  - queima ao sol (como zumbis) - exceto durante o Eclipse ou com capacete;
 *  - arma de prata ({@link SilverWeapon}) causa 3x de dano nele (Grimorio, Vampirismo);
 *  - nasce a noite / durante o Eclipse (ver OverworldSpawnHandler/OverworldSpawnPredicates).
 */
public class VampireEntity extends MonsterEntity implements ISupernaturalMob {

    private static final float SILVER_MULTIPLIER = 3.0F;
    private static final float LIFESTEAL = 0.5F;

    public VampireEntity(EntityType<? extends MonsterEntity> type, World world) {
        super(type, world);
        this.xpReward = 15;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 28.0D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.FOLLOW_RANGE, 28.0D)
                .add(Attributes.ARMOR, 2.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.1D, false));
        // procura sombra quando o sol o queima e não há ninguém para atacar
        this.goalSelector.addGoal(3, new net.minecraft.entity.ai.goal.FleeSunGoal(this, 1.1D));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomWalkingGoal(this, 0.8D));
        this.goalSelector.addGoal(5, new LookAtGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(6, new LookRandomlyGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void aiStep() {
        if (this.isAlive() && !this.level.isClientSide && this.isSunBurnTick()
                && !(this.level instanceof ServerWorld && EclipseEventManager.isActive((ServerWorld) this.level))
                && this.getItemBySlot(EquipmentSlotType.HEAD).isEmpty()) {
            this.setSecondsOnFire(8);
        }
        super.aiStep();
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && !this.level.isClientSide && target instanceof LivingEntity) {
            this.heal((float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * LIFESTEAL);
            this.playSound(com.soldierskull.eclipse.entity.supernatural.ModMobSounds.VAMPIRE_BITE.get(), 0.9F, 1.0F);
        }
        return hit;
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

    @Override
    public CreatureAttribute getMobType() {
        return CreatureAttribute.UNDEAD;
    }

    @Override
    public SupernaturalOrigin getSupernaturalOrigin() {
        return SupernaturalOrigin.OVERWORLD_SUPERNATURAL;
    }

    @Override
    public SupernaturalRank getSupernaturalRank() {
        return SupernaturalRank.COMMON;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return com.soldierskull.eclipse.entity.supernatural.ModMobSounds.VAMPIRE_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return com.soldierskull.eclipse.entity.supernatural.ModMobSounds.VAMPIRE_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return com.soldierskull.eclipse.entity.supernatural.ModMobSounds.VAMPIRE_DEATH.get();
    }
}
