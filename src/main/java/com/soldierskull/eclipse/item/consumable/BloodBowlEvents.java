package com.soldierskull.eclipse.item.consumable;

import com.soldierskull.eclipse.Eclipse;
import com.soldierskull.eclipse.entity.supernatural.vampire.VampireEntity;
import com.soldierskull.eclipse.item.ModItems;
import com.soldierskull.eclipse.item.weapon.SilverDaggerItem;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

/**
 * Fonte do Blood Bowl (sem ritual e sem receita):
 * <ol>
 *   <li><b>Sangria</b>: adaga na mao principal + tigela (Bowl) na secundaria, agachado +
 *       botao direito. O jogador leva {@link #SELF_BLEED_DAMAGE} de dano (3 coracoes) e a tigela
 *       vira Blood Bowl. So pode ser feito UMA vez por dia de jogo por jogador (o dia sobrevive a morte).</li>
 *   <li><b>Abate</b>: matar um aldeao ou um vampiro com a adaga na mao principal e uma tigela
 *       na secundaria converte a tigela em Blood Bowl (sem limite).</li>
 * </ol>
 */
@EventBusSubscriber(modid = Eclipse.MOD_ID)
public final class BloodBowlEvents {

    /** 6 HP = 3 coracoes. */
    public static final float SELF_BLEED_DAMAGE = 6.0F;
    public static final String BLED_KEY = "eclipse_blood_bowl_bled_day";
    private static final long TICKS_PER_DAY = 24000L;

    private static long currentDay(PlayerEntity player) {
        return player.level.getDayTime() / TICKS_PER_DAY;
    }

    private BloodBowlEvents() {
    }

    private static boolean holdsDaggerAndBowl(PlayerEntity player) {
        return player.getMainHandItem().getItem() instanceof SilverDaggerItem
                && player.getOffhandItem().getItem() == Items.BOWL;
    }

    /** Troca UMA tigela da mao secundaria por um Blood Bowl. */
    private static void fillBowl(PlayerEntity player) {
        ItemStack off = player.getOffhandItem();
        ItemStack bowl = new ItemStack(ModItems.BLOOD_BOWL.get());
        if (off.getCount() <= 1) {
            player.setItemInHand(Hand.OFF_HAND, bowl);
        } else {
            off.shrink(1);
            if (!player.inventory.add(bowl)) {
                player.drop(bowl, false);
            }
        }
        player.level.playSound(null, player.blockPosition(), SoundEvents.BOTTLE_FILL,
                net.minecraft.util.SoundCategory.PLAYERS, 1.0F, 0.8F);
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        handleBleed(event);
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        handleBleed(event);
    }

    private static void handleBleed(PlayerInteractEvent event) {
        PlayerEntity player = event.getPlayer();
        // Cada clique dispara uma vez por mao; so a principal conta (a adaga esta nela).
        if (event.getHand() != Hand.MAIN_HAND || !player.isShiftKeyDown() || !holdsDaggerAndBowl(player)) {
            return;
        }
        if (player.level.isClientSide) {
            return;
        }
        if (!(player instanceof ServerPlayerEntity)) {
            return;
        }
        event.setCanceled(true); // nao abrir baus/portas com a adaga

        long today = currentDay(player);
        if (player.getPersistentData().contains(BLED_KEY) && player.getPersistentData().getLong(BLED_KEY) >= today) {
            player.displayClientMessage(new TranslationTextComponent("message.eclipse.blood_bowl.already_bled"), true);
            return;
        }
        if (!player.abilities.instabuild && player.getHealth() <= SELF_BLEED_DAMAGE) {
            player.displayClientMessage(new TranslationTextComponent("message.eclipse.blood_bowl.too_weak"), true);
            return;
        }
        player.getPersistentData().putLong(BLED_KEY, today);
        player.hurt(DamageSource.MAGIC, SELF_BLEED_DAMAGE);
        fillBowl(player);
        player.displayClientMessage(new TranslationTextComponent("message.eclipse.blood_bowl.bled"), true);
    }

    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void onKill(LivingDeathEvent event) {
        LivingEntity victim = event.getEntityLiving();
        if (victim.level.isClientSide) {
            return;
        }
        if (!(victim instanceof VillagerEntity) && !(victim instanceof VampireEntity)) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof PlayerEntity)) {
            return;
        }
        PlayerEntity killer = (PlayerEntity) event.getSource().getEntity();
        // Golpe direto com a adaga (projeteis/indireto nao contam).
        if (event.getSource().getDirectEntity() != killer || !holdsDaggerAndBowl(killer)) {
            return;
        }
        fillBowl(killer);
        killer.displayClientMessage(new TranslationTextComponent("message.eclipse.blood_bowl.collected"), true);
    }

    /** O dia da ultima sangria nao some ao morrer. */
    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.getOriginal().getPersistentData().contains(BLED_KEY)) {
            event.getPlayer().getPersistentData().putLong(BLED_KEY,
                    event.getOriginal().getPersistentData().getLong(BLED_KEY));
        }
    }
}
