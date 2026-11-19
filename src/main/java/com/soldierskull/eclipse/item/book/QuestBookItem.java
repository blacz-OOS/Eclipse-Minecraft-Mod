package com.soldierskull.eclipse.item.book;

import java.util.ArrayList;
import java.util.List;

import com.soldierskull.eclipse.network.PacketHandler;
import com.soldierskull.eclipse.network.PacketOpenQuestBook;
import com.soldierskull.eclipse.player.stats.PlayerStatsProvider;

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
 * Livro de Missões: registra as missões concluídas. As em andamento (com o progresso de cada
 * objetivo) ficam na aba Missões da tela de status. Os dados vêm do jogador (PlayerStats), então o
 * livro mostra sempre o estado de quem o abre. A tela é montada no cliente (ver QuestBookClient).
 */
public class QuestBookItem extends Item {

    public QuestBookItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public void appendHoverText(ItemStack stack, World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent("tooltip.eclipse.quest_book"));
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!world.isClientSide && player instanceof ServerPlayerEntity) {
            ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;
            serverPlayer.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP).ifPresent(stats -> {
                world.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.BOOK_PAGE_TURN, SoundCategory.PLAYERS, 1.0F, 1.0F);
                PacketHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> serverPlayer),
                        new PacketOpenQuestBook(new ArrayList<>(stats.getCompletedQuests())));
            });
        }
        return ActionResult.sidedSuccess(stack, world.isClientSide());
    }
}
