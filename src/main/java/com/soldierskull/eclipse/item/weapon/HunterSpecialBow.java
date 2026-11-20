package com.soldierskull.eclipse.item.weapon;

import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * Arco do Caçador ("Munição Especial", nível 9): todas as flechas disparadas
 * por ele são marcadas como especiais - CombatEvents dá +3 de dano contra
 * criaturas sobrenaturais (uma única vez por flecha, mesmo que a flecha já
 * seja uma Flecha Especial). Concedido junto com 16 Flechas Especiais quando
 * a habilidade é desbloqueada (ver HunterSkillEffects.MUNICAO_ESPECIAL).
 */
public class HunterSpecialBow extends BowItem {

    public HunterSpecialBow(Item.Properties properties) {
        super(properties);
    }

    /**
     * Munição aceita: flechas comuns e as flechas dos Caçadores. As flechas do mod só funcionam
     * neste arco (por isso não estão na tag minecraft:arrows, que é a que o arco do jogo usa).
     */
    @Override
    public java.util.function.Predicate<ItemStack> getAllSupportedProjectiles() {
        return ARROW_ONLY.or(stack -> stack.getItem() instanceof HunterSpecialArrowItem);
    }

    @Override
    public AbstractArrowEntity customArrow(AbstractArrowEntity arrow) {
        arrow.getPersistentData().putBoolean(com.soldierskull.eclipse.skills.combat.CombatEvents.SPECIAL_ARROW_KEY, true);
        return arrow;
    }
}
