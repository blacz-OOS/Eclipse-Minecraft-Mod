package com.soldierskull.eclipse.entity.projectile;

import com.soldierskull.eclipse.item.ModItems;
import com.soldierskull.eclipse.skills.combat.CombatEvents;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.world.World;
import net.minecraftforge.fml.network.NetworkHooks;

/**
 * Flecha Especial / Flecha de Chifre dos Caçadores como entidade própria (a flecha comum do jogo
 * não sabe qual item devolver, nem ter outra textura). Ao ser recolhida, devolve o item de origem;
 * o servidor marca a flecha com as flags lidas pelo CombatEvents (bônus contra sobrenaturais).
 */
public class HunterArrowEntity extends AbstractArrowEntity {

    private static final DataParameter<Boolean> SUPERIOR =
            EntityDataManager.defineId(HunterArrowEntity.class, DataSerializers.BOOLEAN);

    public HunterArrowEntity(EntityType<? extends HunterArrowEntity> type, World world) {
        super(type, world);
        markSpecial();
    }

    public HunterArrowEntity(World world, LivingEntity shooter, boolean superior) {
        super(ModProjectileEntities.HUNTER_ARROW.get(), shooter, world);
        markSpecial();
        setSuperior(superior);
    }

    private void markSpecial() {
        getPersistentData().putBoolean(CombatEvents.SPECIAL_ARROW_KEY, true);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(SUPERIOR, false);
    }

    public boolean isSuperior() {
        return this.entityData.get(SUPERIOR);
    }

    public void setSuperior(boolean superior) {
        this.entityData.set(SUPERIOR, superior);
        if (superior) {
            getPersistentData().putBoolean(CombatEvents.SUPERIOR_ARROW_KEY, true);
        } else {
            getPersistentData().remove(CombatEvents.SUPERIOR_ARROW_KEY);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("EclipseSuperior", isSuperior());
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        setSuperior(tag.getBoolean("EclipseSuperior"));
    }

    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(isSuperior() ? ModItems.HUNTER_HORN_ARROW.get() : ModItems.HUNTER_SPECIAL_ARROW.get());
    }

    @Override
    public IPacket<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
