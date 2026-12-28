package com.soldierskull.eclipse.item.equipment;

import java.util.function.Supplier;

import com.soldierskull.eclipse.block.ModOres;
import com.soldierskull.eclipse.item.ModItems;

import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.IItemTier;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.LazyValue;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;

/**
 * Materiais dos minerios do Eclipse. Cada constante serve ao mesmo tempo de
 * "tier" de ferramenta ({@link IItemTier}) e de material de armadura
 * ({@link IArmorMaterial}); os efeitos especiais de cada um ficam em
 * {@link EquipmentEffects}.
 *
 * O nome da armadura ("eclipse:tenebrium") faz o jogo procurar as texturas em
 * assets/eclipse/textures/models/armor/tenebrium_layer_1.png e _layer_2.png.
 *
 * Numeros de balanceamento oficiais: florium < cinderite ~
 * lunar ~ espectum < rubi < aetherite < tenebrium (topo, nivel de mineracao 5 - acima do netherite).
 */
public enum EclipseMaterial implements IItemTier, IArmorMaterial {

    //          chave       nivel usos  veloc dano  ench  mult  {botas, calca, peito, capacete}  rigidez resist.kb  som                            reparo
    FLORIUM  ("florium",   2,  190, 5.5F, 1.5F, 20, 11, new int[]{2, 3, 4, 2}, 0.0F, 0.0F, SoundEvents.ARMOR_EQUIP_LEATHER,   () -> Ingredient.of(ModOres.FLORIUM.ingot.get())),
    CINDERITE("cinderite", 3,  350, 6.5F, 2.5F, 12, 18, new int[]{2, 5, 6, 2}, 0.5F, 0.0F, SoundEvents.ARMOR_EQUIP_IRON,      () -> Ingredient.of(ModOres.CINDERITE.ingot.get())),
    LUNAR    ("lunar",     3,  300, 7.0F, 2.0F, 22, 16, new int[]{2, 5, 6, 2}, 0.0F, 0.0F, SoundEvents.ARMOR_EQUIP_GOLD,      () -> Ingredient.of(ModOres.LUNAR.ingot.get())),
    ESPECTUM ("espectum",  3,  280, 7.5F, 2.0F, 25, 14, new int[]{2, 4, 5, 2}, 0.0F, 0.0F, SoundEvents.ARMOR_EQUIP_CHAIN,     () -> Ingredient.of(ModOres.ESPECTUM.ingot.get())),
    RUBY     ("ruby",      4,  800, 7.5F, 2.8F, 16, 24, new int[]{3, 6, 7, 3}, 1.0F, 0.0F, SoundEvents.ARMOR_EQUIP_DIAMOND,   () -> Ingredient.of(ModOres.RUBY.drop.get())),
    AETHERITE("aetherite", 4,  900, 8.0F, 3.0F, 18, 27, new int[]{3, 6, 8, 3}, 1.5F, 0.0F, SoundEvents.ARMOR_EQUIP_DIAMOND,   () -> Ingredient.of(ModOres.AETHERITE.ingot.get())),
    TENEBRIUM("tenebrium", 5, 1800, 8.5F, 4.0F, 15, 34, new int[]{3, 6, 8, 3}, 3.0F, 0.1F, SoundEvents.ARMOR_EQUIP_NETHERITE, () -> Ingredient.of(ModOres.TENEBRIUM.ingot.get())),
    // So armadura (sem ferramentas): ver isArmorOnly(). Os numeros de ferramenta abaixo nao sao usados.
    PURE_SILVER("pure_silver", 3, 300, 6.0F, 2.0F, 25, 20, new int[]{2, 5, 6, 2}, 0.5F, 0.0F, SoundEvents.ARMOR_EQUIP_IRON, () -> Ingredient.of(ModItems.PURE_SILVER_INGOT.get()));

    /** Durabilidade base por slot (botas, calca, peito, capacete), igual a vanilla. */
    private static final int[] BASE_DURABILITY = {13, 15, 16, 11};

    private final String key;
    private final int level;
    private final int uses;
    private final float speed;
    private final float attackDamageBonus;
    private final int enchantmentValue;
    private final int armorDurabilityMultiplier;
    private final int[] slotProtections;
    private final float toughness;
    private final float knockbackResistance;
    private final SoundEvent equipSound;
    private final LazyValue<Ingredient> repairIngredient;

    EclipseMaterial(String key, int level, int uses, float speed, float attackDamageBonus, int enchantmentValue,
                    int armorDurabilityMultiplier, int[] slotProtections, float toughness, float knockbackResistance,
                    SoundEvent equipSound, Supplier<Ingredient> repairIngredient) {
        this.key = key;
        this.level = level;
        this.uses = uses;
        this.speed = speed;
        this.attackDamageBonus = attackDamageBonus;
        this.enchantmentValue = enchantmentValue;
        this.armorDurabilityMultiplier = armorDurabilityMultiplier;
        this.slotProtections = slotProtections;
        this.toughness = toughness;
        this.knockbackResistance = knockbackResistance;
        this.equipSound = equipSound;
        this.repairIngredient = new LazyValue<>(repairIngredient);
    }

    /** Chave usada nos ids dos itens, nas texturas e nas traducoes (ex.: "tenebrium"). */
    public String getKey() {
        return this.key;
    }

    /** Materiais que so tem armadura (nada de espada/picareta/machado/pa/enxada). */
    public boolean isArmorOnly() {
        return this == PURE_SILVER;
    }

    /** Tenebrium e Cinderite nao queimam na lava/fogo (como o netherite). */
    public boolean isFireResistant() {
        return this == TENEBRIUM || this == CINDERITE;
    }

    // ---- IItemTier ----------------------------------------------------------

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

    // ---- IArmorMaterial -----------------------------------------------------

    @Override
    public int getDurabilityForSlot(EquipmentSlotType slot) {
        return BASE_DURABILITY[slot.getIndex()] * this.armorDurabilityMultiplier;
    }

    @Override
    public int getDefenseForSlot(EquipmentSlotType slot) {
        return this.slotProtections[slot.getIndex()];
    }

    @Override
    public SoundEvent getEquipSound() {
        return this.equipSound;
    }

    @Override
    public String getName() {
        return "eclipse:" + this.key;
    }

    @Override
    public float getToughness() {
        return this.toughness;
    }

    @Override
    public float getKnockbackResistance() {
        return this.knockbackResistance;
    }

    // ---- Comum aos dois -----------------------------------------------------

    @Override
    public int getEnchantmentValue() {
        return this.enchantmentValue;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return this.repairIngredient.get();
    }
}
