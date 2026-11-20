package com.soldierskull.eclipse.item.hunter;

import java.util.List;

import com.soldierskull.eclipse.player.faction.FactionType;
import com.soldierskull.eclipse.player.stats.PlayerStatsProvider;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

/**
 * Corneta de Chifre de Wendigo (só Caçadores): o berro que assusta criaturas hostis num raio de
 * 14 blocos - elas perdem o alvo, são empurradas para longe e ficam lentas e fracas por alguns
 * segundos. Recarga de 30s; cada uso gasta 1 de durabilidade.
 */
public class WendigoHornTrumpetItem extends Item {

    private static final double RADIUS = 14.0D;
    private static final int COOLDOWN_TICKS = 600;

    public WendigoHornTrumpetItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (world.isClientSide || !(player instanceof ServerPlayerEntity)) {
            return ActionResult.pass(stack);
        }
        ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;
        boolean hunter = serverPlayer.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP)
                .map(stats -> stats.getFaction() == FactionType.HUNTERS).orElse(false);
        if (!hunter) {
            serverPlayer.displayClientMessage(new TranslationTextComponent("message.eclipse.horn.hunters_only"), true);
            return ActionResult.fail(stack);
        }

        List<LivingEntity> targets = world.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(RADIUS),
                e -> e != player && e.isAlive() && e instanceof IMob);
        for (LivingEntity target : targets) {
            if (target instanceof MobEntity) {
                ((MobEntity) target).setTarget(null);
            }
            double dx = target.getX() - player.getX();
            double dz = target.getZ() - player.getZ();
            double len = Math.max(0.1D, Math.sqrt(dx * dx + dz * dz));
            target.setDeltaMovement(target.getDeltaMovement().add(dx / len * 1.1D, 0.35D, dz / len * 1.1D));
            target.hurtMarked = true;
            target.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 80, 1));
            target.addEffect(new EffectInstance(Effects.WEAKNESS, 160, 0));
        }
        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.RAVAGER_ROAR, SoundCategory.PLAYERS, 1.6F, 0.6F);
        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        return ActionResult.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent("tooltip.eclipse.wendigo_horn_trumpet"));
    }
}
