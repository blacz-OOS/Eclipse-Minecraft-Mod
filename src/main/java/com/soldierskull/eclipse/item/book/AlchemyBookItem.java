package com.soldierskull.eclipse.item.book;

import java.util.ArrayList;
import java.util.List;

import com.soldierskull.eclipse.alchemy.AlchemyRecipeSummary;
import com.soldierskull.eclipse.alchemy.CauldronRecipe;
import com.soldierskull.eclipse.alchemy.CauldronRecipeManager;
import com.soldierskull.eclipse.alchemy.DistilleryRecipe;
import com.soldierskull.eclipse.alchemy.DistilleryRecipeManager;
import com.soldierskull.eclipse.network.PacketHandler;
import com.soldierskull.eclipse.network.PacketOpenAlchemyBook;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.fml.network.PacketDistributor;

/**
 * Livro de Alquimia: ensina a usar o Caldeirão e a Destilaria do Eclipse e lista todas as receitas. As receitas
 * vêm do servidor (data/eclipse/cauldron e data/eclipse/distillery), então o livro sempre mostra o que o mundo usa.
 */
public class AlchemyBookItem extends Item {

    public AlchemyBookItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public void appendHoverText(ItemStack stack, World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent("tooltip.eclipse.alchemy_book"));
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!world.isClientSide && player instanceof ServerPlayerEntity) {
            world.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BOOK_PAGE_TURN, SoundCategory.PLAYERS, 1.0F, 1.0F);
            List<AlchemyRecipeSummary> recipes = new ArrayList<>();
            for (CauldronRecipe recipe : CauldronRecipeManager.INSTANCE.getAll()) {
                recipes.add(recipe.summary());
            }
            for (DistilleryRecipe recipe : DistilleryRecipeManager.INSTANCE.getAll()) {
                recipes.add(recipe.summary());
            }
            PacketHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> (ServerPlayerEntity) player),
                    new PacketOpenAlchemyBook(recipes));
        }
        return ActionResult.sidedSuccess(stack, world.isClientSide());
    }
}
