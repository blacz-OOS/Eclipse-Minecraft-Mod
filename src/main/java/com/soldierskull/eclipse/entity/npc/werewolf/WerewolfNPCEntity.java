package com.soldierskull.eclipse.entity.npc.werewolf;

import net.minecraft.entity.CreatureAttribute;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import com.soldierskull.eclipse.entity.npc.vampire.VampireDukeNPCEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

/**
 * Lobisomem humanoide - NPC (mesma logica do Duque Vampiro, para os lobisomens). So conversa com jogadores cuja Afinidade Lupina
 * seja {@value WerewolfDialogue#MIN_AFFINITY} ou mais (ver
 * {@link WerewolfDialogue} e NPCInteractionHandler). Para os demais, apenas
 * os ataca assim que os ve. Para quem atende a condicao e neutro (revida se atacado).
 * Rival declarado do Duque Vampiro: os dois se atacam.
 */
public class WerewolfNPCEntity extends CreatureEntity {

    public WerewolfNPCEntity(EntityType<? extends CreatureEntity> type, World world) {
        super(type, world);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return net.minecraft.entity.MobEntity.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 70.0D)
                .add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.FOLLOW_RANGE, 20.0D)
                .add(Attributes.ARMOR, 3.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomWalkingGoal(this, 0.6D, 0.03F));
        this.goalSelector.addGoal(3, new LookAtGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(4, new LookRandomlyGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        // Rivais: Duque Vampiro e Lobisomem NPC se atacam assim que se veem.
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, VampireDukeNPCEntity.class, true));
        // Hostil a quem nao atende a condicao (afinidade minima, ver WerewolfDialogue); amigavel (neutro) para os demais.
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, 10, true, false,
                target -> target instanceof PlayerEntity && !WerewolfDialogue.canTalk((PlayerEntity) target)));
    }

    @Override
    public boolean removeWhenFarAway(double distanceSq) {
        return false;
    }

    @Override
    public CreatureAttribute getMobType() {
        return CreatureAttribute.UNDEFINED;
    }
}
