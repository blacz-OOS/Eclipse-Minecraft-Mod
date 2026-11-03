package com.soldierskull.eclipse.player.race;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.soldierskull.eclipse.client.ClientStatsCache;
import com.soldierskull.eclipse.entity.supernatural.ghost.GhostEntity;
import com.soldierskull.eclipse.player.stats.PlayerStatsProvider;
import com.soldierskull.eclipse.skills.buff.BloodRegeneration;

import net.minecraft.entity.CreatureAttribute;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.item.ArmorStandEntity;
import net.minecraft.entity.merchant.villager.AbstractVillagerEntity;
import net.minecraft.entity.monster.AbstractIllagerEntity;
import net.minecraft.entity.monster.BlazeEntity;
import net.minecraft.entity.monster.SlimeEntity;
import net.minecraft.entity.monster.VexEntity;
import net.minecraft.entity.monster.WitchEntity;
import net.minecraft.entity.monster.piglin.PiglinEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.SnowGolemEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Sangue do Vampiro. Enquanto a raça for Vampiro, a barra de fome vira a barra de SANGUE: o
 * valor guardado é o próprio nível de fome do jogo (0-20, 10 gotas), então o gasto por esforço, o
 * "sprint" e a regeneração natural continuam funcionando; o cliente só troca o desenho
 * (ver client/gui/BloodBarOverlay).
 *
 * Habilidade inerente "Beber Sangue": agachado + mão principal vazia + botão direito num ser vivo.
 * Causa 2 de dano (1 coração) por gole, com intervalo de 1s, e enche a barra: 4 pontos (2 gotas)
 * de humanoides (jogadores, aldeões, saqueadores, bruxas, piglins) e 2 pontos (1 gota) dos demais.
 * Não têm sangue: mortos-vivos, golens, slimes, blazes, vex, fantasmas, dragão e suportes de armadura.
 * Cada gole também ativa a Regeneração Sanguínea/Superior (ver BloodRegeneration).
 * Vampiros não comem comida comum: só bebem sangue (da presa ou da Garrafa de Sangue).
 */
@Mod.EventBusSubscriber(modid = "eclipse")
public final class VampireBlood {

    public static final int SIP_DAMAGE_HEARTS_HALVES = 2;
    private static final long SIP_COOLDOWN_TICKS = 20L;

    private static final Map<UUID, Long> LAST_SIP = new HashMap<>();

    private VampireBlood() {
    }

    public static boolean isVampire(PlayerEntity player) {
        if (player.level.isClientSide) {
            return ClientStatsCache.race == RaceType.VAMPIRE.ordinal();
        }
        return player.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP)
                .map(stats -> stats.getRace() == RaceType.VAMPIRE).orElse(false);
    }

    /** Enche a barra de sangue (pontos de fome) e ativa as regenerações do vampiro. */
    public static void addBlood(ServerPlayerEntity player, int points) {
        player.getFoodData().eat(points, 0.2F);
        BloodRegeneration.onDrink(player);
    }

    public static boolean hasBlood(LivingEntity target) {
        if (target instanceof ArmorStandEntity || target instanceof GhostEntity
                || target instanceof IronGolemEntity || target instanceof SnowGolemEntity
                || target instanceof SlimeEntity || target instanceof BlazeEntity
                || target instanceof VexEntity || target instanceof EnderDragonEntity) {
            return false;
        }
        return target.getMobType() != CreatureAttribute.UNDEAD;
    }

    private static int bloodPoints(LivingEntity target) {
        boolean humanoid = target instanceof PlayerEntity || target instanceof AbstractVillagerEntity
                || target instanceof AbstractIllagerEntity || target instanceof WitchEntity
                || target instanceof PiglinEntity;
        return humanoid ? 4 : 2;
    }

    @SubscribeEvent
    public static void onDrinkFromEntity(PlayerInteractEvent.EntityInteract event) {
        PlayerEntity player = event.getPlayer();
        if (event.getHand() != Hand.MAIN_HAND || !player.isShiftKeyDown() || !player.getMainHandItem().isEmpty()
                || !(event.getTarget() instanceof LivingEntity) || !isVampire(player)) {
            return;
        }
        // Consome a interação (sem montar, negociar etc.) em ambos os lados.
        event.setCanceled(true);
        event.setCancellationResult(ActionResultType.SUCCESS);
        if (player.level.isClientSide || !(player instanceof ServerPlayerEntity) || !player.isAlive()) {
            return;
        }

        ServerPlayerEntity vampire = (ServerPlayerEntity) player;
        LivingEntity target = (LivingEntity) event.getTarget();
        if (!hasBlood(target)) {
            vampire.displayClientMessage(new TranslationTextComponent("message.eclipse.no_blood"), true);
            return;
        }
        long now = vampire.level.getGameTime();
        Long last = LAST_SIP.get(vampire.getUUID());
        if (last != null && now - last < SIP_COOLDOWN_TICKS) {
            return;
        }
        LAST_SIP.put(vampire.getUUID(), now);

        if (target.hurt(DamageSource.playerAttack(vampire), (float) SIP_DAMAGE_HEARTS_HALVES)) {
            addBlood(vampire, bloodPoints(target));
        }
    }

    /** Vampiros não comem comida comum (a barra deles é de sangue). */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onEatStart(LivingEntityUseItemEvent.Start event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof PlayerEntity) || !event.getItem().isEdible() || !isVampire((PlayerEntity) entity)) {
            return;
        }
        event.setCanceled(true);
        if (entity instanceof ServerPlayerEntity) {
            ((ServerPlayerEntity) entity).displayClientMessage(new TranslationTextComponent("message.eclipse.vampire_no_food"), true);
        }
    }

    public static void clear(UUID playerId) {
        LAST_SIP.remove(playerId);
    }
}
