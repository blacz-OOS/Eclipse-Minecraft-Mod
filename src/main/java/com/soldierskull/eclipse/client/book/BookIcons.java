package com.soldierskull.eclipse.client.book;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;

/** Icones de livro por id de registro ("eclipse:vampire_fang"); item que nao existe vira um livro vanilla. */
public final class BookIcons {

    private BookIcons() {
    }

    public static ItemStack of(String id) {
        try {
            Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
            if (item != null && item != Items.AIR) {
                return new ItemStack(item);
            }
        } catch (RuntimeException ignored) {
            // id invalido
        }
        return new ItemStack(Items.BOOK);
    }
}
