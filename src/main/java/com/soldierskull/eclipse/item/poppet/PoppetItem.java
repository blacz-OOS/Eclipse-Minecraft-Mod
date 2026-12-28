package com.soldierskull.eclipse.item.poppet;

import java.util.List;
import javax.annotation.Nullable;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

/**
 * Boneco de protecao: funciona em qualquer lugar do inventario do jogador e perde durabilidade a cada protecao
 * (ver {@link PoppetEvents}). Feito no Caldeirao do Eclipse a partir do Boneco em Branco.
 */
public class PoppetItem extends Item {

    public enum Type {
        DEATH, FIRE, DROWNING, EXPLOSION, VOID;

        public String key() {
            return this.name().toLowerCase();
        }
    }

    private final Type type;

    public PoppetItem(Type type, Properties properties) {
        super(properties);
        this.type = type;
    }

    public Type getPoppetType() {
        return this.type;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent("tooltip.eclipse.poppet." + this.type.key()).withStyle(TextFormatting.GRAY));
        tooltip.add(new TranslationTextComponent("tooltip.eclipse.poppet.inventory").withStyle(TextFormatting.DARK_GRAY));
    }
}
