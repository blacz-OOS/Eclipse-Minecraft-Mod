package com.soldierskull.eclipse.item.equipment;

import java.util.List;

import com.soldierskull.eclipse.Eclipse;

import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.Item;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Descricao do efeito especial no tooltip das ferramentas/armaduras (textos em lang: tooltip.eclipse.*). */
@Mod.EventBusSubscriber(modid = Eclipse.MOD_ID, value = Dist.CLIENT)
public final class EquipmentTooltips {

    private EquipmentTooltips() {
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        Item item = event.getItemStack().getItem();
        if (!(item instanceof IEclipseGear)) {
            return;
        }
        EclipseMaterial material = ((IEclipseGear) item).getEclipseMaterial();
        List<ITextComponent> tooltip = event.getToolTip();

        if (item instanceof EclipseArmorItem) {
            tooltip.add(new TranslationTextComponent("tooltip.eclipse.set_bonus").withStyle(TextFormatting.GOLD));
            tooltip.add(new TranslationTextComponent("tooltip.eclipse." + material.getKey() + ".set")
                    .withStyle(TextFormatting.GRAY));
            if (material == EclipseMaterial.AETHERITE && ((EclipseArmorItem) item).getSlot() == EquipmentSlotType.FEET) {
                tooltip.add(new TranslationTextComponent("tooltip.eclipse.aetherite.boots")
                        .withStyle(TextFormatting.GRAY));
            }
        } else {
            tooltip.add(new TranslationTextComponent("tooltip.eclipse.weapon_effect").withStyle(TextFormatting.GOLD));
            tooltip.add(new TranslationTextComponent("tooltip.eclipse." + material.getKey() + ".weapon")
                    .withStyle(TextFormatting.GRAY));
        }
    }
}
