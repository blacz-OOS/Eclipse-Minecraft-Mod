package com.soldierskull.eclipse.item.consumable;

import java.util.List;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.UseAction;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

/**
 * Elixires feitos com os lingotes dos minerios do Eclipse. Bebe-se como uma
 * pocao, devolve o frasco de vidro e concede os efeitos do {@link Type}.
 * Receitas (mesa de trabalho): frasco de agua + 2 itens, em data/eclipse/recipes/*_elixir.json.
 */
public class EclipseElixirItem extends Item {

    public enum Type {
        /** Cinderite: calor e furia. */
        EMBER,
        /** Aetherite: leveza do ar. */
        AETHER,
        /** Florium: seiva que cura. */
        FLORIUM,
        /** Espectum: forma fantasmagorica. */
        SPECTER,
        /** Lunar: bencao da lua. */
        LUNAR,
        /** Tenebrium: poder do Abismo, que cobra seu preco. */
        ABYSS;

        void apply(LivingEntity entity) {
            switch (this) {
                case EMBER:
                    entity.addEffect(new EffectInstance(Effects.FIRE_RESISTANCE, 3600, 0));
                    entity.addEffect(new EffectInstance(Effects.DAMAGE_BOOST, 1200, 0));
                    break;
                case AETHER:
                    entity.addEffect(new EffectInstance(Effects.SLOW_FALLING, 3600, 0));
                    entity.addEffect(new EffectInstance(Effects.JUMP, 1800, 1));
                    entity.addEffect(new EffectInstance(Effects.MOVEMENT_SPEED, 1800, 0));
                    break;
                case FLORIUM:
                    entity.addEffect(new EffectInstance(Effects.REGENERATION, 400, 1));
                    entity.addEffect(new EffectInstance(Effects.SATURATION, 20, 0));
                    entity.addEffect(new EffectInstance(Effects.ABSORPTION, 1200, 0));
                    break;
                case SPECTER:
                    entity.addEffect(new EffectInstance(Effects.INVISIBILITY, 3600, 0));
                    entity.addEffect(new EffectInstance(Effects.NIGHT_VISION, 3600, 0));
                    break;
                case LUNAR:
                    entity.addEffect(new EffectInstance(Effects.NIGHT_VISION, 3600, 0));
                    entity.addEffect(new EffectInstance(Effects.MOVEMENT_SPEED, 1800, 0));
                    entity.addEffect(new EffectInstance(Effects.REGENERATION, 200, 0));
                    break;
                case ABYSS:
                    entity.addEffect(new EffectInstance(Effects.DAMAGE_BOOST, 1200, 1));
                    entity.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE, 1200, 0));
                    entity.addEffect(new EffectInstance(Effects.HUNGER, 600, 1));
                    break;
                default:
                    break;
            }
        }
    }

    private final Type type;

    public EclipseElixirItem(Type type, Item.Properties properties) {
        super(properties);
        this.type = type;
    }

    @Override
    public UseAction getUseAnimation(ItemStack stack) {
        return UseAction.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        player.startUsingItem(hand);
        return ActionResult.consume(player.getItemInHand(hand));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, World world, LivingEntity entity) {
        if (!world.isClientSide) {
            this.type.apply(entity);
        }
        if (entity instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity) entity;
            if (!player.abilities.instabuild) {
                stack.shrink(1);
                ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
                if (stack.isEmpty()) {
                    return bottle;
                }
                if (!player.inventory.add(bottle)) {
                    player.drop(bottle, false);
                }
            }
        }
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent("tooltip.eclipse.elixir." + this.type.name().toLowerCase())
                .withStyle(TextFormatting.GRAY));
    }
}
