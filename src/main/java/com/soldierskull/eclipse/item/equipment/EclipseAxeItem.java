package com.soldierskull.eclipse.item.equipment;

import net.minecraft.item.Item;
import net.minecraft.item.AxeItem;

public class EclipseAxeItem extends AxeItem implements IEclipseGear {

    private final EclipseMaterial material;

    public EclipseAxeItem(EclipseMaterial material, Item.Properties properties) {
        super(material, material.getAttackDamageBonus() >= 3.0F ? 5.0F : 6.0F, -3.1F, properties);
        this.material = material;
    }

    @Override
    public EclipseMaterial getEclipseMaterial() {
        return this.material;
    }
}
