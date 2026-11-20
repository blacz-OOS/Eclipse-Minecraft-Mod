package com.soldierskull.eclipse.item.equipment;

import com.soldierskull.eclipse.item.ModItems;

import javax.annotation.Nullable;

import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ElytraItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * Capa de Vampiro: planar como uma Elytra (todo o voo, a durabilidade e o equipar vêm de
 * {@link ElytraItem}), com 1/3 da durabilidade dela (144 contra 432). Conserta-se com Asa de
 * Morcego na bigorna. A aparência é desenhada por VampireCapeLayer (cliente).
 *
 * O vanilla só reconhece a Elytra "de verdade" (item == Items.ELYTRA) como equipável no peitoral
 * (botão direito, shift+clique, dispenser); por isso getEquipmentSlot() informa o slot CHEST,
 * que é o gancho do Forge usado por MobEntity.getEquipmentSlotForItem e pelo slot de armadura.
 */
public class VampireCapeItem extends ElytraItem {

    public static final int DURABILITY = 144; // 432 / 3

    public VampireCapeItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.getItem() == ModItems.BAT_WING.get();
    }

    /** Equipável no peitoral como a Elytra: botão direito, shift+clique, slot de armadura e dispenser. */
    @Nullable
    @Override
    public EquipmentSlotType getEquipmentSlot(ItemStack stack) {
        return EquipmentSlotType.CHEST;
    }
}
