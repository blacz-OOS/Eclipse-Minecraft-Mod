package com.soldierskull.eclipse.item.grimoire;

import com.soldierskull.eclipse.client.book.GrimoireBookClient;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

/**
 * Grimório do Eclipse: o livro de lore do mod (vampiros, lobisomens, caçadores, cultistas, bestiário,
 * rituais, Abismo...). Clique direito abre o livro, como os demais livros do mod. As missões ficam no
 * Livro de Missões e os rituais no Livro de Rituais - o grimório não tem mais função de assistente.
 */
public class EclipseGrimoireItem extends Item {

    public EclipseGrimoireItem(Properties properties) {
        super(properties.stacksTo(1).fireResistant());
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);

        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BOOK_PAGE_TURN, SoundCategory.PLAYERS, 1.0F, 0.8F);

        if (world.isClientSide) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> GrimoireBookClient::open);
        }
        return ActionResult.sidedSuccess(stack, world.isClientSide());
    }
}
