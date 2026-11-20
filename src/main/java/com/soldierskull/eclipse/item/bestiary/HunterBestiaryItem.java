package com.soldierskull.eclipse.item.bestiary;

import com.soldierskull.eclipse.network.PacketHandler;
import com.soldierskull.eclipse.network.PacketOpenBestiary;
import com.soldierskull.eclipse.player.stats.PlayerStatsProvider;

import java.util.List;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.fml.network.PacketDistributor;

/**
 * Bestiário do Caçador: livro entregue pela habilidade Conhecimento dos Monstros.
 * O progresso (espécies abatidas) é por jogador, guardado em PlayerStats; o livro só
 * abre para quem tem a habilidade. A tela é um livro comum montado no cliente a
 * partir das espécies enviadas pelo servidor (PacketOpenBestiary).
 */
public class HunterBestiaryItem extends Item {

    public HunterBestiaryItem(Properties properties) {
        super(properties.stacksTo(1).fireResistant());
    }

    @Override
    public void appendHoverText(ItemStack stack, World world, List<net.minecraft.util.text.ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent("tooltip.eclipse.hunter_bestiary"));
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!world.isClientSide && player instanceof ServerPlayerEntity) {
            ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;
            serverPlayer.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP).ifPresent(stats -> {
                if (!stats.hasUnlockedSkill(BestiarySpecies.REQUIRED_SKILL)) {
                    serverPlayer.displayClientMessage(new TranslationTextComponent("message.eclipse.bestiary.locked"), true);
                    return;
                }
                world.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.BOOK_PAGE_TURN, SoundCategory.PLAYERS, 1.0F, 0.8F);
                PacketHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> serverPlayer),
                        new PacketOpenBestiary(stats.getBestiaryEntries()));
            });
        }
        return ActionResult.sidedSuccess(stack, world.isClientSide());
    }
}
