package com.soldierskull.eclipse.entity.supernatural.corruptedsaci;

import com.soldierskull.eclipse.entity.supernatural.ISupernaturalMob;
import com.soldierskull.eclipse.entity.supernatural.SupernaturalOrigin;
import com.soldierskull.eclipse.entity.supernatural.SupernaturalRank;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.BookItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.WritableBookItem;
import net.minecraft.item.WrittenBookItem;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

import java.util.UUID;

/**
 * Saci Corrompido (item 16.3). A cada 10s fica "pronto pra roubar": persegue
 * o jogador, e SO rouba quando estiver encostado (e com linha de visao) a
 * MAO PRINCIPAL dele (nao rouba livros/tomos). Depois foge 10s atacando por
 * 2 de dano se o jogador chegar perto, e dropa o item roubado ao morrer.
 *
 * MALDICAO: enquanto o saci estiver vivo carregando o item, o jogador
 * roubado sofre 1 coracao (2.0) de dano a cada segundo. Termina quando o
 * saci morre (item devolvido) ou o jogador morre.
 *
 * "Tomos" no Eclipse sao itens dedicados do mod (ver quests/QuestBookItem)
 * - a checagem abaixo cobre tanto livros vanilla quanto qualquer item cujo
 * registry name contenha "tome"/"book".
 *
 * ANIMACAO: FLEEING/HOLDING_ITEM/STEAL_PULSE sincronizados pro
 * CorruptedSaciModel diferenciar idle/roubo/fuga.
 */
public class CorruptedSaciEntity extends MonsterEntity implements ISupernaturalMob {

    private static final int STEAL_INTERVAL_TICKS = 10 * 20;
    private static final int FLEE_DURATION_TICKS = 10 * 20;
    private static final int STEAL_PULSE_DURATION = 10; // ~0.5s de animacao do roubo em si
    private static final double STEAL_REACH_SQR = 2.5D * 2.5D; // precisa estar encostado
    private static final int FLEE_ATTACK_INTERVAL = 20;
    private static final int CURSE_INTERVAL_TICKS = 20;  // 1s
    private static final float CURSE_DAMAGE = 1.0F;      // 1 coracao
    /** A maldição nunca mata sozinha: para de drenar quando a vítima chega a 2 corações. */
    private static final float CURSE_MIN_HEALTH = 4.0F;

    private static final DataParameter<Boolean> FLEEING =
            EntityDataManager.defineId(CorruptedSaciEntity.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> HOLDING_ITEM =
            EntityDataManager.defineId(CorruptedSaciEntity.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Integer> STEAL_PULSE =
            EntityDataManager.defineId(CorruptedSaciEntity.class, DataSerializers.INT);

    private int stealTimer = 0;
    private int fleeTicksRemaining = 0;
    private int fleeRepathTimer = 0;
    private int fleeAttackCooldown = 0;
    private int curseTimer = 0;
    private ItemStack stolenItem = ItemStack.EMPTY;
    private UUID victimId = null;

    public CorruptedSaciEntity(EntityType<? extends MonsterEntity> type, World world) {
        super(type, world);
        this.xpReward = 5;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(FLEEING, false);
        this.entityData.define(HOLDING_ITEM, false);
        this.entityData.define(STEAL_PULSE, 0);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.36D)
                .add(Attributes.FOLLOW_RANGE, 20.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new net.minecraft.entity.ai.goal.SwimGoal(this));
        this.targetSelector.addGoal(0, new net.minecraft.entity.ai.goal.HurtByTargetGoal(this));
        // nao persegue nem anda aleatoriamente enquanto foge
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2D, true) {
            @Override
            public boolean canUse() {
                return fleeTicksRemaining <= 0 && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return fleeTicksRemaining <= 0 && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(2, new WaterAvoidingRandomWalkingGoal(this, 1.0D) {
            @Override
            public boolean canUse() {
                return fleeTicksRemaining <= 0 && super.canUse();
            }
        });
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level.isClientSide) return;

        if (this.entityData.get(STEAL_PULSE) > 0) {
            this.entityData.set(STEAL_PULSE, this.entityData.get(STEAL_PULSE) - 1);
        }

        tickCurse();

        if (!stolenItem.isEmpty()) {
            // com o item roubado ele brilha (dá pra caçar pelo mapa/através de paredes)...
            if (this.tickCount % 20 == 0) {
                this.addEffect(new net.minecraft.potion.EffectInstance(net.minecraft.potion.Effects.GLOWING, 60, 0, false, false));
            }
            // ...e continua fugindo enquanto o dono do item estiver perto (antes voltava a atacar após 10s)
            LivingEntity chaser = this.getTarget();
            if (fleeTicksRemaining <= 0 && chaser != null && this.distanceToSqr(chaser) < 14.0D * 14.0D) {
                fleeTicksRemaining = 40;
            }
        }

        if (fleeTicksRemaining > 0) {
            tickFlee();
            return;
        }

        tickSteal();
    }

    /** Espera o timer, persegue (MeleeAttackGoal) e so rouba quando encostar no alvo. */
    private void tickSteal() {
        if (!stolenItem.isEmpty()) return;

        if (stealTimer < STEAL_INTERVAL_TICKS) {
            stealTimer++;
            return;
        }

        LivingEntity target = this.getTarget();
        if (!(target instanceof PlayerEntity)) return;
        PlayerEntity player = (PlayerEntity) target;

        if (this.distanceToSqr(player) > STEAL_REACH_SQR || !this.getSensing().canSee(player)) return;

        if (tryStealFrom(player)) {
            stealTimer = 0;
        } else {
            // mao vazia ou item protegido: tenta de novo em 1s
            stealTimer = STEAL_INTERVAL_TICKS - 20;
        }
    }

    /** Foge pra longe do jogador, atacando se ele estiver colado. */
    private void tickFlee() {
        fleeTicksRemaining--;
        this.entityData.set(FLEEING, true);

        LivingEntity target = this.getTarget();
        if (target != null) {
            if (--fleeRepathTimer <= 0 || this.getNavigation().isDone()) {
                fleeRepathTimer = 10;
                Vector3d dest = RandomPositionGenerator.getPosAvoid(this, 16, 7, target.position());
                if (dest != null) {
                    this.getNavigation().moveTo(dest.x, dest.y, dest.z, 1.4D);
                }
            }

            // ataca enquanto foge (dano fixo de 2 em doHurtTarget)
            if (fleeAttackCooldown > 0) {
                fleeAttackCooldown--;
            } else if (this.distanceToSqr(target) <= STEAL_REACH_SQR) {
                this.doHurtTarget(target);
                fleeAttackCooldown = FLEE_ATTACK_INTERVAL;
            }
        }

        if (fleeTicksRemaining <= 0) {
            this.entityData.set(FLEEING, false);
            fleeRepathTimer = 0;
        }
    }

    /** 1 coracao por segundo na vitima, enquanto o saci estiver vivo com o item. */
    private void tickCurse() {
        if (victimId == null) return;
        if (stolenItem.isEmpty()) {
            victimId = null;
            return;
        }

        PlayerEntity victim = this.level.getPlayerByUUID(victimId);
        if (victim == null) return; // offline / outra dimensao: pausa
        if (!victim.isAlive()) {
            victimId = null;        // jogador morreu: maldição cumprida
            return;
        }

        if (--curseTimer > 0) return;
        curseTimer = CURSE_INTERVAL_TICKS;
        if (victim.getHealth() <= CURSE_MIN_HEALTH) return; // piso: a vítima tem tempo de caçar o saci
        victim.hurt(DamageSource.MAGIC, CURSE_DAMAGE); // MAGIC ignora armadura
    }

    private boolean tryStealFrom(PlayerEntity player) {
        ItemStack held = player.getItemBySlot(EquipmentSlotType.MAINHAND);
        if (held.isEmpty() || isProtected(held)) return false;

        this.stolenItem = held.copy();
        player.setItemSlot(EquipmentSlotType.MAINHAND, ItemStack.EMPTY);
        this.victimId = player.getUUID();
        this.curseTimer = CURSE_INTERVAL_TICKS;
        this.fleeTicksRemaining = FLEE_DURATION_TICKS;
        this.fleeRepathTimer = 0;
        this.fleeAttackCooldown = 0;
        this.setPersistenceRequired(); // nao despawna carregando o item
        this.entityData.set(HOLDING_ITEM, true);
        this.entityData.set(STEAL_PULSE, STEAL_PULSE_DURATION);
        this.playSound(com.soldierskull.eclipse.entity.supernatural.ModMobSounds.CORRUPTED_SACI_STEAL.get(), 1.0F, 1.0F);
        return true;
    }

    /** Nao rouba livros nem tomos ("nao gosta de ler" - item explicito). */
    private boolean isProtected(ItemStack stack) {
        if (stack.getItem() instanceof BookItem
                || stack.getItem() instanceof WrittenBookItem
                || stack.getItem() instanceof WritableBookItem) {
            return true;
        }
        String path = stack.getItem().getRegistryName() == null ? "" : stack.getItem().getRegistryName().getPath();
        return path.contains("tome") || path.contains("book");
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (fleeTicksRemaining > 0 && target instanceof LivingEntity) {
            // dano fixo de 2 mesmo fugindo (nao usa o attack damage attribute pra manter exatamente o valor da spec)
            return target.hurt(DamageSource.mobAttack(this), 1.0F);
        }
        return super.doHurtTarget(target);
    }

    @Override
    public void die(DamageSource source) {
        if (!stolenItem.isEmpty() && !this.level.isClientSide) {
            ItemEntity drop = new ItemEntity(this.level, this.getX(), this.getY(), this.getZ(), stolenItem);
            this.level.addFreshEntity(drop);
            stolenItem = ItemStack.EMPTY;
            this.entityData.set(HOLDING_ITEM, false);
        }
        victimId = null; // maldição termina com a morte do saci
        super.die(source);
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT compound) {
        super.addAdditionalSaveData(compound);
        if (!stolenItem.isEmpty()) {
            compound.put("StolenItem", stolenItem.save(new CompoundNBT()));
        }
        if (victimId != null) {
            compound.putUUID("CurseVictim", victimId);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("StolenItem")) {
            stolenItem = ItemStack.of(compound.getCompound("StolenItem"));
        }
        if (compound.hasUUID("CurseVictim")) {
            victimId = compound.getUUID("CurseVictim");
        }
    }

    @Override
    public SupernaturalOrigin getSupernaturalOrigin() {
        return SupernaturalOrigin.OVERWORLD_SUPERNATURAL;
    }

    @Override
    public SupernaturalRank getSupernaturalRank() {
        return SupernaturalRank.COMMON;
    }

    // ---------- Consultado pelo CorruptedSaciModel (cliente) ----------

    public boolean isFleeing() {
        return this.entityData.get(FLEEING);
    }

    public boolean isHoldingItem() {
        return this.entityData.get(HOLDING_ITEM);
    }

    public boolean isStealPulseActive() {
        return this.entityData.get(STEAL_PULSE) > 0;
    }

    public int getDeathTime() {
        return this.deathTime;
    }

    @Override
    protected net.minecraft.util.SoundEvent getAmbientSound() {
        return com.soldierskull.eclipse.entity.supernatural.ModMobSounds.CORRUPTED_SACI_AMBIENT.get();
    }

    @Override
    protected net.minecraft.util.SoundEvent getHurtSound(net.minecraft.util.DamageSource source) {
        return com.soldierskull.eclipse.entity.supernatural.ModMobSounds.CORRUPTED_SACI_HURT.get();
    }

    @Override
    protected net.minecraft.util.SoundEvent getDeathSound() {
        return com.soldierskull.eclipse.entity.supernatural.ModMobSounds.CORRUPTED_SACI_DEATH.get();
    }
}
