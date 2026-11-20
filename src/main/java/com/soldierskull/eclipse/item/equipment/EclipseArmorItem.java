package com.soldierskull.eclipse.item.equipment;

import net.minecraft.entity.Entity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class EclipseArmorItem extends ArmorItem implements IEclipseGear {

    private final EclipseMaterial material;

    public EclipseArmorItem(EclipseMaterial material, EquipmentSlotType slot, Item.Properties properties) {
        super(material, slot, properties);
        this.material = material;
    }

    /**
     * Define a textura usada quando esta armadura esta equipada no corpo.
     * Os arquivos ficam em assets/eclipse/textures/models/armor/ e seguem o padrao
     * vanilla: <material>_layer_1.png (capacete, peitoral e botas) e
     * <material>_layer_2.png (calcas). Cada arquivo tem 64x32, que e o tamanho que
     * o modelo de armadura do 1.16.5 espera (uma imagem 64x64 sai esticada).
     */
    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
        int layer = slot == EquipmentSlotType.LEGS ? 2 : 1;
        String overlay = type == null ? "" : "_" + type;
        return "eclipse:textures/armor/" + this.material.getKey() + "_layer_" + layer + overlay + ".png";
    }

    @Override
    public EclipseMaterial getEclipseMaterial() {
        return this.material;
    }
}
