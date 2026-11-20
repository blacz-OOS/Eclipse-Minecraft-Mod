package com.soldierskull.eclipse.item.equipment;

import net.minecraft.item.Item;
import net.minecraft.item.SwordItem;

public class EclipseSwordItem extends SwordItem implements IEclipseGear {

    private final EclipseMaterial material;

    public EclipseSwordItem(EclipseMaterial material, Item.Properties properties) {
        super(material, 3, -2.4F, properties);
        this.material = material;
    }

    @Override
    public EclipseMaterial getEclipseMaterial() {
        return this.material;
    }
}
