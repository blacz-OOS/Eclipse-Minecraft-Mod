package com.soldierskull.eclipse.item.equipment;

import net.minecraft.item.Item;
import net.minecraft.item.ShovelItem;

public class EclipseShovelItem extends ShovelItem implements IEclipseGear {

    private final EclipseMaterial material;

    public EclipseShovelItem(EclipseMaterial material, Item.Properties properties) {
        super(material, 1.5F, -3.0F, properties);
        this.material = material;
    }

    @Override
    public EclipseMaterial getEclipseMaterial() {
        return this.material;
    }
}
