package com.soldierskull.eclipse.client;

import java.util.List;
import java.util.Set;

import com.soldierskull.eclipse.item.bestiary.BestiaryPages;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.ReadBookScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.StringNBT;
import net.minecraft.util.text.ITextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Abre o Bestiário do Caçador como um livro comum (mesmo método do Grimório). */
@OnlyIn(Dist.CLIENT)
public final class BestiaryClient {

    private BestiaryClient() {
    }

    public static void open(Set<String> unlocked) {
        List<ITextComponent> pages = BestiaryPages.build(unlocked);

        CompoundNBT tag = new CompoundNBT();
        tag.putString("title", "Hunter's Bestiary");
        tag.putString("author", "Hunters");
        ListNBT pageList = new ListNBT();
        for (ITextComponent page : pages) {
            pageList.add(StringNBT.valueOf(ITextComponent.Serializer.toJson(page)));
        }
        tag.put("pages", pageList);

        ItemStack bookStack = new ItemStack(Items.WRITTEN_BOOK);
        bookStack.setTag(tag);
        Minecraft.getInstance().setScreen(new ReadBookScreen(new ReadBookScreen.WrittenBookInfo(bookStack)));
    }
}
