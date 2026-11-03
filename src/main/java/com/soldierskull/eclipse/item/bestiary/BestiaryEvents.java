package com.soldierskull.eclipse.item.bestiary;

import com.soldierskull.eclipse.entity.supernatural.ISupernaturalMob;
import com.soldierskull.eclipse.item.ModItems;
import com.soldierskull.eclipse.player.stats.PlayerStatsProvider;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Regras do Bestiário do Caçador:
 *  - abater uma espécie sobrenatural do Eclipse pela primeira vez, COM a habilidade
 *    Conhecimento dos Monstros, abre a seção dela no livro;
 *  - o livro é entregue uma única vez a quem já tem a habilidade (ao desbloquear ou ao entrar).
 */
@Mod.EventBusSubscriber(modid = "eclipse")
public final class BestiaryEvents {

    private static final String GRANTED_KEY = "eclipse_bestiary_granted";

    private BestiaryEvents() {
    }

    @SubscribeEvent
    public static void onKill(LivingDeathEvent event) {
        Entity killer = event.getSource().getEntity();
        if (!(killer instanceof ServerPlayerEntity) || !(event.getEntityLiving() instanceof ISupernaturalMob)) {
            return;
        }
        ResourceLocation id = event.getEntityLiving().getType().getRegistryName();
        if (id == null || !"eclipse".equals(id.getNamespace()) || !BestiarySpecies.contains(id.getPath())) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) killer;
        String key = id.getPath();
        player.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP).ifPresent(stats -> {
            if (stats.hasUnlockedSkill(BestiarySpecies.REQUIRED_SKILL) && stats.unlockBestiaryEntry(key)) {
                player.displayClientMessage(new TranslationTextComponent("message.eclipse.bestiary.unlocked",
                        new TranslationTextComponent("entity.eclipse." + key)), false);
            }
        });
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getPlayer() instanceof ServerPlayerEntity) {
            ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
            player.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP).ifPresent(stats -> {
                if (stats.hasUnlockedSkill(BestiarySpecies.REQUIRED_SKILL)) {
                    grantBook(player);
                }
            });
        }
    }

    /** Entrega o livro uma única vez por jogador (quem perder o livro pode fabricar outro). */
    public static void grantBook(ServerPlayerEntity player) {
        // sub-tag "PlayerPersisted": o Forge a mantém depois da morte do jogador
        CompoundNBT persisted = player.getPersistentData().getCompound(PlayerEntity.PERSISTED_NBT_TAG);
        if (persisted.getBoolean(GRANTED_KEY)) {
            return;
        }
        persisted.putBoolean(GRANTED_KEY, true);
        player.getPersistentData().put(PlayerEntity.PERSISTED_NBT_TAG, persisted);
        ItemStack book = new ItemStack(ModItems.HUNTER_BESTIARY.get());
        if (!player.addItem(book)) {
            player.drop(book, false);
        }
    }
}
