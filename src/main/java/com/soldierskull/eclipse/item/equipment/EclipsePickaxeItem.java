package com.soldierskull.eclipse.item.equipment;

import net.minecraft.item.Item;
import net.minecraft.item.PickaxeItem;

public class EclipsePickaxeItem extends PickaxeItem implements IEclipseGear {

    private final EclipseMaterial material;

    public EclipsePickaxeItem(EclipseMaterial material, Item.Properties properties) {
        super(material, 1, -2.8F, properties);
        this.material = material;
    }

    @Override
    public EclipseMaterial getEclipseMaterial() {
        return this.material;
    }
}
