package com.soldierskull.eclipse.event;

import java.util.ArrayList;
import java.util.List;

import com.soldierskull.eclipse.skills.EclipseBalance;
import com.soldierskull.eclipse.skills.EclipseDrops;
import com.soldierskull.eclipse.skills.EclipseEventManager;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Adiciona os drops especiais (ver EclipseDrops) a hostis mortos durante o Eclipse. */
@Mod.EventBusSubscriber(modid = "eclipse")
public final class EclipseLootEvents {

    private EclipseLootEvents() { }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        LivingEntity victim = event.getEntityLiving();
        if (!(victim instanceof IMob) || !(victim.level instanceof ServerWorld)) return;
        if (EclipseCombatEvents.isExcluded(victim)) return;
        if (!EclipseEventManager.isActive((ServerWorld) victim.level)) return;
        if (EclipseBalance.SPECIAL_DROPS_REQUIRE_PLAYER_KILL && !(event.getSource().getEntity() instanceof PlayerEntity)) return;
        if (!EclipseBalance.DUPLICATES_DROP_SPECIAL
                && victim.getPersistentData().getBoolean(EclipseCombatEvents.DUPLICATE_TAG)) return;

        List<ItemStack> stacks = new ArrayList<>();
        EclipseDrops.roll(victim, event.getLootingLevel(), victim.getRandom(), stacks);
        for (ItemStack stack : stacks) {
            event.getDrops().add(new ItemEntity(victim.level, victim.getX(), victim.getY(), victim.getZ(), stack));
        }
    }
}
