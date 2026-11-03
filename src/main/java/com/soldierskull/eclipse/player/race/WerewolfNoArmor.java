package com.soldierskull.eclipse.player.race;

import com.soldierskull.eclipse.skills.WerewolfSkillEffects;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TranslationTextComponent;

/**
 * Forma de lobisomem não usa armadura: ao se transformar (Transformação, Forma Alfa ou a forma
 * forçada da noite), tudo que estiver nos 4 slots de armadura cai no chão (inclui a Capa de Vampiro,
 * que ocupa o slot do peitoral). Enquanto a forma durar não dá para vestir nada: o que for equipado
 * é dropado no tick seguinte. Quem soltou fica com delay de pegar (o jogo aplica 40 ticks), então a
 * peça não volta sozinha para o inventário. Chamado todo tick, por jogador (ver SkillTickEvents).
 */
public final class WerewolfNoArmor {

    private static final EquipmentSlotType[] ARMOR_SLOTS = {
            EquipmentSlotType.HEAD, EquipmentSlotType.CHEST, EquipmentSlotType.LEGS, EquipmentSlotType.FEET
    };

    private WerewolfNoArmor() {
    }

    public static void tick(ServerPlayerEntity player) {
        if (!player.isAlive() || player.isSpectator()) {
            return;
        }
        if (!WerewolfSkillEffects.isPartialTransformed(player.getUUID())
                && !WerewolfSkillEffects.isAlphaForm(player.getUUID())) {
            return;
        }
        boolean dropped = false;
        for (EquipmentSlotType slot : ARMOR_SLOTS) {
            ItemStack stack = player.getItemBySlot(slot);
            if (!stack.isEmpty()) {
                player.setItemSlot(slot, ItemStack.EMPTY);
                player.drop(stack, true, false);
                dropped = true;
            }
        }
        if (dropped) {
            player.displayClientMessage(new TranslationTextComponent("message.eclipse.werewolf_no_armor"), true);
        }
    }
}
