package com.soldierskull.eclipse.item.book;

import java.util.List;

import com.soldierskull.eclipse.client.book.RitualBookClient;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

/**
 * Livro de Rituais: explica TODOS os rituais do mod - nome, para que serve, custos e como fazer.
 * O conteúdo vem do RitualRegistry (que existe nos dois lados), então abre direto no cliente.
 */
public class RitualBookItem extends Item {

    public RitualBookItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public void appendHoverText(ItemStack stack, World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent("tooltip.eclipse.ritual_book"));
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (world.isClientSide) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> RitualBookClient::open);
            world.playSound(player, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BOOK_PAGE_TURN, SoundCategory.PLAYERS, 1.0F, 0.8F);
        }
        return ActionResult.sidedSuccess(stack, world.isClientSide());
    }
}
