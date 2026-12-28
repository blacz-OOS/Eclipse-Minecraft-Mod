package com.soldierskull.eclipse.item.consumable;

import com.soldierskull.eclipse.Eclipse;
import com.soldierskull.eclipse.item.ModItems;

import net.minecraft.entity.CreatureAttribute;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

/**
 * Frasco de Sangue: ao matar um mob VIVO (nao morto-vivo, nao golem) com um Frasco de Vidro na mao
 * secundaria, o frasco vira um Frasco de Sangue (usado na receita do Giz de Sangue).
 */
@EventBusSubscriber(modid = Eclipse.MOD_ID)
public final class BloodBottleEvents {

    private BloodBottleEvents() {
    }

    @SubscribeEvent
    public static void onKill(LivingDeathEvent event) {
        LivingEntity victim = event.getEntityLiving();
        if (victim.level.isClientSide || !(victim instanceof MobEntity) || victim instanceof IronGolemEntity
                || victim.getMobType() == CreatureAttribute.UNDEAD) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof PlayerEntity)) {
            return;
        }
        PlayerEntity killer = (PlayerEntity) event.getSource().getEntity();
        ItemStack off = killer.getItemInHand(Hand.OFF_HAND);
        if (off.getItem() != Items.GLASS_BOTTLE) {
            return;
        }
        off.shrink(1);
        ItemStack blood = new ItemStack(ModItems.BLOOD_BOTTLE.get());
        if (!killer.addItem(blood)) {
            killer.drop(blood, false);
        }
        killer.displayClientMessage(new TranslationTextComponent("message.eclipse.blood_bottle.collected"), true);
    }
}
