package com.soldierskull.eclipse.item.talisman;

import java.util.List;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

/**
 * Talismas: itens de habilidade ativa (clique direito), com recarga e
 * durabilidade. Cada tipo e feito de um dos minerios do Eclipse.
 * Receitas em data/eclipse/recipes/*_talisman.json.
 */
public class EclipseTalismanItem extends Item {

    public enum Type {
        /** Cinderite: onda de brasa que queima e afasta monstros proximos. */
        EMBER(400),
        /** Aetherite: impulso para frente e para cima, com queda suave. */
        AETHER(160),
        /** Espectum: invisibilidade e velocidade. */
        SPECTER(900),
        /** Rubi: troca vida por forca. */
        BLOOD(600),
        /** Lunar: cura sob a lua (so funciona a noite). */
        LUNAR(600);

        final int cooldownTicks;

        Type(int cooldownTicks) {
            this.cooldownTicks = cooldownTicks;
        }
    }

    private final Type type;

    public EclipseTalismanItem(Type type, Item.Properties properties) {
        super(properties);
        this.type = type;
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!world.isClientSide() && player instanceof ServerPlayerEntity) {
            if (!activate((ServerWorld) world, (ServerPlayerEntity) player)) {
                return ActionResult.fail(stack);
            }
            player.getCooldowns().addCooldown(this, this.type.cooldownTicks);
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        }
        return ActionResult.sidedSuccess(stack, world.isClientSide());
    }

    /** Executa a habilidade no servidor. Devolve false se nao pode ser usada agora (nada e gasto). */
    private boolean activate(ServerWorld world, ServerPlayerEntity player) {
        switch (this.type) {
            case EMBER:
                return ember(world, player);
            case AETHER:
                return aether(world, player);
            case SPECTER:
                return specter(world, player);
            case BLOOD:
                return blood(world, player);
            case LUNAR:
                return lunar(world, player);
            default:
                return false;
        }
    }

    private static boolean ember(ServerWorld world, ServerPlayerEntity player) {
        List<LivingEntity> targets = world.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(5.0D), e -> e != player && e.isAlive() && e instanceof IMob);
        for (LivingEntity target : targets) {
            target.setSecondsOnFire(6);
            target.hurt(DamageSource.playerAttack(player), 4.0F);
            double dx = target.getX() - player.getX();
            double dz = target.getZ() - player.getZ();
            double len = Math.max(0.1D, Math.sqrt(dx * dx + dz * dz));
            target.setDeltaMovement(target.getDeltaMovement().add(dx / len * 0.8D, 0.3D, dz / len * 0.8D));
            target.hurtMarked = true;
        }
        world.sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 1.0D, player.getZ(),
                60, 1.8D, 0.5D, 1.8D, 0.05D);
        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BLAZE_SHOOT, SoundCategory.PLAYERS, 1.0F, 0.8F);
        return true;
    }

    private static boolean aether(ServerWorld world, ServerPlayerEntity player) {
        Vector3d look = player.getLookAngle();
        player.setDeltaMovement(look.x * 1.4D, Math.max(0.5D, look.y + 0.4D), look.z * 1.4D);
        player.hurtMarked = true; // forca sincronizar a velocidade com o cliente
        player.fallDistance = 0.0F;
        player.addEffect(new EffectInstance(Effects.SLOW_FALLING, 100, 0));
        world.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.2D, player.getZ(),
                25, 0.4D, 0.1D, 0.4D, 0.05D);
        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENDER_DRAGON_FLAP, SoundCategory.PLAYERS, 0.8F, 1.4F);
        return true;
    }

    private static boolean specter(ServerWorld world, ServerPlayerEntity player) {
        player.addEffect(new EffectInstance(Effects.INVISIBILITY, 400, 0));
        player.addEffect(new EffectInstance(Effects.MOVEMENT_SPEED, 400, 0));
        world.sendParticles(ParticleTypes.SMOKE, player.getX(), player.getY() + 1.0D, player.getZ(),
                30, 0.4D, 0.7D, 0.4D, 0.02D);
        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.8F, 0.6F);
        return true;
    }

    private static boolean blood(ServerWorld world, ServerPlayerEntity player) {
        if (player.getHealth() <= 6.0F) {
            player.displayClientMessage(new TranslationTextComponent("message.eclipse.talisman.blood_low"), true);
            return false;
        }
        player.hurt(DamageSource.MAGIC, 4.0F);
        player.addEffect(new EffectInstance(Effects.DAMAGE_BOOST, 600, 1));
        player.addEffect(new EffectInstance(Effects.MOVEMENT_SPEED, 600, 0));
        world.sendParticles(ParticleTypes.DAMAGE_INDICATOR, player.getX(), player.getY() + 1.0D, player.getZ(),
                15, 0.3D, 0.5D, 0.3D, 0.1D);
        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WITHER_SPAWN, SoundCategory.PLAYERS, 0.3F, 1.8F);
        return true;
    }

    private static boolean lunar(ServerWorld world, ServerPlayerEntity player) {
        if (!world.isNight()) {
            player.displayClientMessage(new TranslationTextComponent("message.eclipse.talisman.lunar_day"), true);
            return false;
        }
        player.heal(8.0F);
        player.removeEffect(Effects.POISON);
        player.removeEffect(Effects.WITHER);
        player.removeEffect(Effects.WEAKNESS);
        player.removeEffect(Effects.MOVEMENT_SLOWDOWN);
        player.removeEffect(Effects.BLINDNESS);
        player.addEffect(new EffectInstance(Effects.REGENERATION, 100, 1));
        world.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0D, player.getZ(),
                25, 0.4D, 0.8D, 0.4D, 0.03D);
        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BEACON_ACTIVATE, SoundCategory.PLAYERS, 1.0F, 1.2F);
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent("tooltip.eclipse.talisman." + this.type.name().toLowerCase())
                .withStyle(TextFormatting.GRAY));
    }
}
