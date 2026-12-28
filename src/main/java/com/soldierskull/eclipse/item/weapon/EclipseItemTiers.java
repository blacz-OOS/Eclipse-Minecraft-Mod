package com.soldierskull.eclipse.item.weapon;

import java.util.function.Supplier;

import net.minecraft.item.IItemTier;
import net.minecraft.item.crafting.Ingredient;

/**
 * Tier de material "Prata" pras armas dos Caçadores (Espada de Prata,
 * Adaga de Prata - Fase 10). Durabilidade, dano e encantabilidade ficam entre
 * Ferro e Diamante: a prata é um material "especial", mas não o mais forte
 * do jogo.
 */
public enum EclipseItemTiers implements IItemTier {

    SILVER_INGOT(3, 300, 7.0F, 2.5F, 14, () -> Ingredient.of(com.soldierskull.eclipse.item.ModItems.PURE_SILVER_INGOT.get()));

    private final int level;
    private final int uses;
    private final float speed;
    private final float attackDamageBonus;
    private final int enchantmentValue;
    private final Supplier<Ingredient> repairIngredient;

    EclipseItemTiers(int level, int uses, float speed, float attackDamageBonus, int enchantmentValue, Supplier<Ingredient> repairIngredient) {
        this.level = level;
        this.uses = uses;
        this.speed = speed;
        this.attackDamageBonus = attackDamageBonus;
        this.enchantmentValue = enchantmentValue;
        this.repairIngredient = repairIngredient;
    }

    @Override
    public int getUses() {
        return this.uses;
    }

    @Override
    public float getSpeed() {
        return this.speed;
    }

    @Override
    public float getAttackDamageBonus() {
        return this.attackDamageBonus;
    }

    @Override
    public int getLevel() {
        return this.level;
    }

    @Override
    public int getEnchantmentValue() {
        return this.enchantmentValue;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return this.repairIngredient.get();
    }
}
