package com.soldierskull.eclipse.item.consumable;

import com.soldierskull.eclipse.player.race.VampireBlood;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.UseAction;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/**
 * "Sangue Engarrafado": item de beber do Vampiro. Cura 2 HP na hora e enche 3 gotas da barra de sangue. Como todo gole de sangue, ativa as regenerações: com Regeneração Sanguínea a
 * regeneração natural fica 2x por 15s; com Regeneração Superior, 4x (ver BloodRegeneration).
 */
public class VampireBloodBottleItem extends Item {

    private static final float BASE_HEAL = 2.0F;
    /** Pontos de sangue (fome) que a garrafa devolve: 6 = 3 gotas. */
    private static final int BLOOD_POINTS = 6;

    public VampireBloodBottleItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public UseAction getUseAnimation(ItemStack stack) {
        return UseAction.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        player.startUsingItem(hand);
        return ActionResult.consume(player.getItemInHand(hand));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, World world, LivingEntity entity) {
        if (!world.isClientSide && entity instanceof ServerPlayerEntity) {
            ServerPlayerEntity player = (ServerPlayerEntity) entity;
            player.heal(BASE_HEAL);
            VampireBlood.addBlood(player, BLOOD_POINTS);
            if (!player.abilities.instabuild) {
                stack.shrink(1);
            }
        }
        return stack;
    }
}
