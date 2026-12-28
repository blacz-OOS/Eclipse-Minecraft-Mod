package com.soldierskull.eclipse.item.poppet;

import javax.annotation.Nullable;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Efeitos dos Bonecos de Protecao. Fogo, afogamento, explosao e vazio sao anulados no
 * {@link LivingAttackEvent} (antes do dano); o Boneco da Morte age no {@link LivingDeathEvent}.
 */
@Mod.EventBusSubscriber(modid = "eclipse")
public final class PoppetEvents {

    private PoppetEvents() {
    }

    /** Primeiro boneco do tipo no inventario (principal ou mao secundaria). */
    @Nullable
    private static ItemStack find(ServerPlayerEntity player, PoppetItem.Type type) {
        for (ItemStack stack : player.inventory.items) {
            if (stack.getItem() instanceof PoppetItem && ((PoppetItem) stack.getItem()).getPoppetType() == type) {
                return stack;
            }
        }
        for (ItemStack stack : player.inventory.offhand) {
            if (stack.getItem() instanceof PoppetItem && ((PoppetItem) stack.getItem()).getPoppetType() == type) {
                return stack;
            }
        }
        return null;
    }

    private static void use(ServerPlayerEntity player, ItemStack stack) {
        TranslationTextComponent name = new TranslationTextComponent(stack.getDescriptionId());
        stack.hurtAndBreak(1, player, p -> { });
        player.displayClientMessage(new TranslationTextComponent("message.eclipse.poppet.used", name), true);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onAttack(LivingAttackEvent event) {
        if (!(event.getEntityLiving() instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.getEntityLiving();
        if (player.level.isClientSide) {
            return;
        }
        DamageSource source = event.getSource();

        if (source == DamageSource.OUT_OF_WORLD) {
            if (player.getY() < 0.0D) { // /kill tambem e OUT_OF_WORLD, mas acontece acima de y=0
                ItemStack poppet = find(player, PoppetItem.Type.VOID);
                if (poppet != null && player.level instanceof ServerWorld) {
                    event.setCanceled(true);
                    rescueFromVoid(player, (ServerWorld) player.level);
                    use(player, poppet);
                }
            }
            return;
        }
        if (source.isFire()) {
            ItemStack poppet = find(player, PoppetItem.Type.FIRE);
            if (poppet != null) {
                event.setCanceled(true);
                player.clearFire();
                // resistencia curta: evita gastar um uso por segundo enquanto sai do fogo/lava
                player.addEffect(new EffectInstance(Effects.FIRE_RESISTANCE, 100, 0, false, false));
                use(player, poppet);
            }
        } else if (source == DamageSource.DROWN) {
            ItemStack poppet = find(player, PoppetItem.Type.DROWNING);
            if (poppet != null) {
                event.setCanceled(true);
                player.setAirSupply(player.getMaxAirSupply());
                use(player, poppet);
            }
        } else if (source.isExplosion()) {
            ItemStack poppet = find(player, PoppetItem.Type.EXPLOSION);
            if (poppet != null) {
                event.setCanceled(true);
                use(player, poppet);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntityLiving() instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.getEntityLiving();
        if (player.level.isClientSide || event.getSource().isBypassInvul()) {
            return;
        }
        ItemStack poppet = find(player, PoppetItem.Type.DEATH);
        if (poppet == null) {
            return;
        }
        event.setCanceled(true);
        player.setHealth(player.getMaxHealth() * 0.5F);
        player.removeAllEffects();
        player.addEffect(new EffectInstance(Effects.REGENERATION, 900, 1));
        player.addEffect(new EffectInstance(Effects.ABSORPTION, 100, 1));
        player.addEffect(new EffectInstance(Effects.FIRE_RESISTANCE, 800, 0));
        player.level.broadcastEntityEvent(player, (byte) 35); // animacao do totem
        use(player, poppet);
    }

    /** Leva o jogador a superficie da mesma coluna (X/Z), sem dano de queda. */
    private static void rescueFromVoid(ServerPlayerEntity player, ServerWorld world) {
        int x = (int) Math.floor(player.getX());
        int z = (int) Math.floor(player.getZ());
        int top = world.getHeight(Heightmap.Type.MOTION_BLOCKING, x, z);
        player.fallDistance = 0.0F;
        player.setDeltaMovement(Vector3d.ZERO);
        player.teleportTo(x + 0.5D, Math.max(top, 1) + 0.5D, z + 0.5D);
        player.hurtMarked = true;
    }
}
