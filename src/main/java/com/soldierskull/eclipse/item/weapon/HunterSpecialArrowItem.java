package com.soldierskull.eclipse.item.weapon;

import com.soldierskull.eclipse.entity.projectile.HunterArrowEntity;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.ArrowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * Flecha Especial dos Caçadores: munição da habilidade "Munição Especial".
 * Funciona em qualquer arco. A flecha disparada é marcada com a mesma flag do
 * Arco do Caçador (CombatEvents.SPECIAL_ARROW_KEY), então o bônus de +3 de dano
 * contra sobrenaturais (e o bônus de munição do Arsenal do Exterminador) é
 * aplicado uma única vez, venha a marca da flecha, do arco ou dos dois.
 */
public class HunterSpecialArrowItem extends ArrowItem {

    private final boolean superior;

    public HunterSpecialArrowItem(Properties properties) {
        this(properties, false);
    }

    /** {@code superior}: Flecha de Chifre (feita com Chifre de Wendigo), com o dobro do bônus contra sobrenaturais. */
    public HunterSpecialArrowItem(Properties properties, boolean superior) {
        super(properties);
        this.superior = superior;
    }

    @Override
    public AbstractArrowEntity createArrow(World world, ItemStack stack, LivingEntity shooter) {
        HunterArrowEntity arrow = new HunterArrowEntity(world, shooter, this.superior);
        return arrow;
    }

    /** Infinity não duplica a munição especial. */
    @Override
    public boolean isInfinite(ItemStack stack, ItemStack bow, net.minecraft.entity.player.PlayerEntity player) {
        return false;
    }
}
