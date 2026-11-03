package com.soldierskull.eclipse.item.talisman;

import java.util.List;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

/**
 * Medalhão da Presa Alfa: passivo. Quem o carrega no inventário causa 1,5x de dano em lobisomens
 * (mobs e jogadores Lobisomem). O efeito vive em CombatEvents; só um medalhão conta por vez.
 */
public class AlphaMedallionItem extends Item {

    public static final float DAMAGE_MULTIPLIER = 1.5F;

    public AlphaMedallionItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent("tooltip.eclipse.alpha_fang"));
    }
}
