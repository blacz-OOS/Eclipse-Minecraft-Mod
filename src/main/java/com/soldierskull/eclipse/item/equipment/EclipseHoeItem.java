package com.soldierskull.eclipse.item.equipment;

import net.minecraft.item.Item;
import net.minecraft.item.HoeItem;

public class EclipseHoeItem extends HoeItem implements IEclipseGear {

    private final EclipseMaterial material;

    public EclipseHoeItem(EclipseMaterial material, Item.Properties properties) {
        super(material, (int) -material.getAttackDamageBonus(), Math.min(0.0F, material.getLevel() - 3.0F), properties);
        this.material = material;
    }

    @Override
    public EclipseMaterial getEclipseMaterial() {
        return this.material;
    }
}
