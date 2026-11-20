package com.soldierskull.eclipse.item.equipment;

import com.soldierskull.eclipse.Eclipse;
import com.soldierskull.eclipse.entity.supernatural.ISupernaturalMob;
import com.soldierskull.eclipse.world.dimension.ModDimensions;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Efeitos especiais dos materiais dos minerios, por tema:
 *
 * <pre>
 *  Material   Arma/ferramenta (ao acertar)             Conjunto completo (4 pecas)
 *  Tenebrium  Wither II por 3s                         Visao Noturna no escuro; no Abismo tambem Forca I
 *  Cinderite  incendeia o alvo por 4s                  Resistencia ao Fogo; quem te bate pega fogo
 *  Aetherite  Levitacao por 1,5s                       Pulo Elevado II (as botas sozinhas anulam dano de queda)
 *  Lunar      +20% de dano a noite (+40% na lua cheia) a noite, ao ar livre: Visao Noturna, Velocidade I e Regeneracao I
 *  Florium    Veneno por 4s                            de dia, ao ar livre: Regeneracao I
 *  Espectum   Brilho (revela) + Lentidao curta         15% de chance de esquivar de qualquer golpe
 *  Rubi       cura voce em 20% do dano causado         Vida Extra I (+2 coracoes)
 *  Prata Pura (so armadura)                            -25% de dano vindo de criaturas sobrenaturais
 * </pre>
 *
 * Ferramentas (picareta, machado...) aplicam o mesmo efeito da espada. Todos
 * os numeros ficam aqui, num lugar so, para facilitar o balanceamento.
 */
@Mod.EventBusSubscriber(modid = Eclipse.MOD_ID)
public final class EquipmentEffects {

    private static final EquipmentSlotType[] ARMOR_SLOTS = {
            EquipmentSlotType.HEAD, EquipmentSlotType.CHEST, EquipmentSlotType.LEGS, EquipmentSlotType.FEET
    };

    /** Chance de o conjunto de Espectum anular um golpe. */
    private static final float SPECTRAL_DODGE_CHANCE = 0.15F;
    /** Fracao do dano devolvida como cura pelas armas de Rubi. */
    private static final float RUBY_LIFESTEAL = 0.20F;
    /** Reducao de dano do conjunto de Prata Pura contra criaturas sobrenaturais. */
    private static final float PURE_SILVER_REDUCTION = 0.25F;

    private EquipmentEffects() {
    }

    /** Material do conjunto, se as 4 pecas equipadas forem do mesmo material; senao null. */
    public static EclipseMaterial fullSet(LivingEntity entity) {
        EclipseMaterial found = null;
        for (EquipmentSlotType slot : ARMOR_SLOTS) {
            ItemStack stack = entity.getItemBySlot(slot);
            if (!(stack.getItem() instanceof EclipseArmorItem)) {
                return null;
            }
            EclipseMaterial material = ((EclipseArmorItem) stack.getItem()).getEclipseMaterial();
            if (found == null) {
                found = material;
            } else if (found != material) {
                return null;
            }
        }
        return found;
    }

    // ---- Armas e ferramentas: efeito ao acertar -----------------------------

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        LivingEntity victim = event.getEntityLiving();
        Entity owner = event.getSource().getEntity();
        // So golpe corpo a corpo (nao flechas, magia, etc.).
        if (!(owner instanceof LivingEntity) || event.getSource().getDirectEntity() != owner) {
            return;
        }
        LivingEntity attacker = (LivingEntity) owner;

        ItemStack held = attacker.getMainHandItem();
        if (held.getItem() instanceof IEclipseGear && !(held.getItem() instanceof EclipseArmorItem)) {
            applyWeaponEffect(((IEclipseGear) held.getItem()).getEclipseMaterial(), attacker, victim, event);
        }

        // Reacao do conjunto de quem apanhou.
        EclipseMaterial victimSet = fullSet(victim);
        if (victimSet == EclipseMaterial.CINDERITE) {
            attacker.setSecondsOnFire(3);
        }
        if (victimSet == EclipseMaterial.PURE_SILVER && attacker instanceof ISupernaturalMob) {
            event.setAmount(event.getAmount() * (1.0F - PURE_SILVER_REDUCTION));
        }
    }

    private static void applyWeaponEffect(EclipseMaterial material, LivingEntity attacker, LivingEntity victim,
                                          LivingHurtEvent event) {
        switch (material) {
            case TENEBRIUM:
                victim.addEffect(new EffectInstance(Effects.WITHER, 60, 1));
                break;
            case CINDERITE:
                victim.setSecondsOnFire(4);
                break;
            case AETHERITE:
                victim.addEffect(new EffectInstance(Effects.LEVITATION, 30, 0));
                break;
            case LUNAR:
                if (attacker.level.isNight()) {
                    boolean fullMoon = attacker.level.getMoonPhase() == 0;
                    event.setAmount(event.getAmount() * (fullMoon ? 1.4F : 1.2F));
                }
                break;
            case FLORIUM:
                victim.addEffect(new EffectInstance(Effects.POISON, 80, 0));
                break;
            case ESPECTUM:
                victim.addEffect(new EffectInstance(Effects.GLOWING, 120, 0));
                victim.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 40, 0));
                break;
            case RUBY:
                attacker.heal(event.getAmount() * RUBY_LIFESTEAL);
                break;
            default:
                break;
        }
    }

    // ---- Armaduras ----------------------------------------------------------

    /** Espectum: esquiva. Roda em LivingAttackEvent para o golpe nao causar nem knockback nem invulnerabilidade. */
    @SubscribeEvent
    public static void onAttack(LivingAttackEvent event) {
        LivingEntity victim = event.getEntityLiving();
        if (!(victim instanceof ServerPlayerEntity) || !(victim.level instanceof ServerWorld)) {
            return;
        }
        if (event.getSource().isBypassInvul() || fullSet(victim) != EclipseMaterial.ESPECTUM) {
            return;
        }
        if (victim.getRandom().nextFloat() >= SPECTRAL_DODGE_CHANCE) {
            return;
        }
        event.setCanceled(true);
        ((ServerWorld) victim.level).sendParticles(ParticleTypes.SMOKE,
                victim.getX(), victim.getY() + 1.0D, victim.getZ(), 12, 0.3D, 0.5D, 0.3D, 0.02D);
    }

    /** Botas de Aetherite: nao sofrem dano de queda. */
    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        ItemStack boots = event.getEntityLiving().getItemBySlot(EquipmentSlotType.FEET);
        if (boots.getItem() instanceof EclipseArmorItem
                && ((EclipseArmorItem) boots.getItem()).getEclipseMaterial() == EclipseMaterial.AETHERITE) {
            event.setDamageMultiplier(0.0F);
        }
    }

    /** Bonus de conjunto completo: reaplicado 1x por segundo com duracao curta (some sozinho ao tirar uma peca). */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        PlayerEntity player = event.player;
        if (player.level.isClientSide() || player.tickCount % 20 != 0) {
            return;
        }
        EclipseMaterial set = fullSet(player);
        if (set == null) {
            return;
        }
        boolean openSky = player.level.canSeeSky(player.blockPosition());
        switch (set) {
            case TENEBRIUM:
                if (player.level.dimension().equals(ModDimensions.ABYSS)) {
                    buff(player, Effects.NIGHT_VISION, 300, 0);
                    buff(player, Effects.DAMAGE_BOOST, 100, 0);
                } else if (!openSky) {
                    buff(player, Effects.NIGHT_VISION, 300, 0);
                }
                break;
            case CINDERITE:
                buff(player, Effects.FIRE_RESISTANCE, 100, 0);
                break;
            case AETHERITE:
                buff(player, Effects.JUMP, 100, 1);
                break;
            case LUNAR:
                if (player.level.isNight() && openSky) {
                    buff(player, Effects.NIGHT_VISION, 300, 0);
                    buff(player, Effects.MOVEMENT_SPEED, 100, 0);
                    buff(player, Effects.REGENERATION, 100, 0);
                }
                break;
            case FLORIUM:
                if (!player.level.isNight() && openSky) {
                    buff(player, Effects.REGENERATION, 100, 0);
                }
                break;
            case RUBY:
                buff(player, Effects.HEALTH_BOOST, 100, 0);
                break;
            default:
                break;
        }
    }

    private static void buff(PlayerEntity player, Effect effect, int duration, int amplifier) {
        // ambiente + sem particulas: nao polui a tela com efeito de pocao.
        player.addEffect(new EffectInstance(effect, duration, amplifier, true, false, true));
    }
}
