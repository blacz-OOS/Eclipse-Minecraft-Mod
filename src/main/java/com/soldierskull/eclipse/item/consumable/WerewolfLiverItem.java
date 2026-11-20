package com.soldierskull.eclipse.item.consumable;

import com.soldierskull.eclipse.network.PacketHandler;
import com.soldierskull.eclipse.network.PacketSyncStats;
import com.soldierskull.eclipse.player.stats.AffinityType;
import com.soldierskull.eclipse.player.stats.PlayerStatsProvider;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.fml.network.PacketDistributor;

/**
 * Fígado de Lobisomem: comido cru, aprofunda a natureza lupina (+5 de Afinidade Lupina). Também é
 * oferenda do ritual Liver Offering (ver RitualRegistry), que dá os mesmos +5. O alimento em si
 * (fome, efeitos) vem das Food properties registradas em ModItems.
 */
public class WerewolfLiverItem extends Item {

    public static final int AFFINITY_GAIN = 5;

    public WerewolfLiverItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, World world, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, world, entity); // consome e aplica a comida
        if (!world.isClientSide && entity instanceof ServerPlayerEntity) {
            ServerPlayerEntity player = (ServerPlayerEntity) entity;
            player.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP).ifPresent(stats -> {
                stats.addAffinity(AffinityType.LUPINE, AFFINITY_GAIN);
                player.displayClientMessage(new TranslationTextComponent("message.eclipse.liver.eaten", AFFINITY_GAIN), true);
                PacketHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), new PacketSyncStats(stats));
            });
        }
        return result;
    }
}
