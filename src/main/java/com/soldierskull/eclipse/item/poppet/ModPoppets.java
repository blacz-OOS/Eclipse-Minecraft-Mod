package com.soldierskull.eclipse.item.poppet;

import com.soldierskull.eclipse.item.ModItemGroup;

import net.minecraft.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** Registro dos Bonecos de Protecao (poppets). */
public final class ModPoppets {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "eclipse");

    /** Base de todos os bonecos; receita de bancada. Os tipos saem do Caldeirao do Eclipse. */
    public static final RegistryObject<Item> POPPET = ITEMS.register("poppet",
            () -> new Item(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

    public static final RegistryObject<Item> DEATH_POPPET = ITEMS.register("death_poppet",
            () -> new PoppetItem(PoppetItem.Type.DEATH, new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP).durability(3)));
    public static final RegistryObject<Item> FIRE_POPPET = ITEMS.register("fire_poppet",
            () -> new PoppetItem(PoppetItem.Type.FIRE, new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP).durability(30)));
    public static final RegistryObject<Item> DROWNING_POPPET = ITEMS.register("drowning_poppet",
            () -> new PoppetItem(PoppetItem.Type.DROWNING, new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP).durability(20)));
    public static final RegistryObject<Item> EXPLOSION_POPPET = ITEMS.register("explosion_poppet",
            () -> new PoppetItem(PoppetItem.Type.EXPLOSION, new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP).durability(8)));
    public static final RegistryObject<Item> VOID_POPPET = ITEMS.register("void_poppet",
            () -> new PoppetItem(PoppetItem.Type.VOID, new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP).durability(4)));

    private ModPoppets() {
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
