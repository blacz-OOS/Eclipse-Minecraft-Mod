package com.soldierskull.eclipse.client.book;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.ReadBookScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.StringNBT;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Monta páginas de livro a partir de linhas de texto. Quebra as linhas por palavra (estimativa
 * por número de caracteres, sem depender da fonte) e abre uma página nova quando a atual enche,
 * então textos longos nunca ficam cortados. Cada linha leva o próprio código de cor, por isso a
 * cor não "vaza" de uma linha ou página para a outra.
 */
@OnlyIn(Dist.CLIENT)
public final class BookPaginator {

    private static final int CHARS_PER_LINE = 19;
    private static final int CHARS_PER_BOLD_LINE = 16;
    private static final int LINES_PER_PAGE = 13;

    private final List<List<String>> pages = new ArrayList<>();
    private List<String> current = new ArrayList<>();

    /** Quebra o texto (sem códigos §) em linhas de no máximo {@code width} caracteres. */
    private static List<String> wrap(String text, int width) {
        List<String> out = new ArrayList<>();
        for (String paragraph : text.replaceAll("§.", "").split("\n", -1)) {
            StringBuilder line = new StringBuilder();
            for (String word : paragraph.split(" ")) {
                while (word.length() > width) {
                    if (line.length() > 0) {
                        out.add(line.toString());
                        line.setLength(0);
                    }
                    out.add(word.substring(0, width));
                    word = word.substring(width);
                }
                if (line.length() == 0) {
                    line.append(word);
                } else if (line.length() + 1 + word.length() <= width) {
                    line.append(' ').append(word);
                } else {
                    out.add(line.toString());
                    line.setLength(0);
                    line.append(word);
                }
            }
            out.add(line.toString());
        }
        return out;
    }

    /** Linhas livres na página atual. */
    public int remaining() {
        return LINES_PER_PAGE - this.current.size();
    }

    /** Se a página atual não tem {@code lines} linhas livres, começa outra (evita título solto no fim). */
    public BookPaginator ensureLines(int lines) {
        if (!this.current.isEmpty() && remaining() < lines) {
            newPage();
        }
        return this;
    }

    public BookPaginator newPage() {
        if (!this.current.isEmpty()) {
            this.pages.add(this.current);
            this.current = new ArrayList<>();
        }
        return this;
    }

    public BookPaginator blank() {
        if (!this.current.isEmpty() && remaining() > 0) {
            this.current.add("");
        }
        return this;
    }

    /** Texto comum; {@code prefix} são os códigos de formatação da linha (ex.: "§0", "§2§l"). */
    public BookPaginator text(String prefix, String text) {
        int width = prefix.contains("§l") ? CHARS_PER_BOLD_LINE : CHARS_PER_LINE;
        for (String line : wrap(text, width)) {
            if (this.current.size() >= LINES_PER_PAGE) {
                newPage();
            }
            // linha vazia no topo da página não serve de nada
            if (line.isEmpty() && this.current.isEmpty()) {
                continue;
            }
            this.current.add(line.isEmpty() ? "" : "§r" + prefix + line);
        }
        return this;
    }

    public BookPaginator text(String text) {
        return text("§0", text);
    }

    public List<ITextComponent> build() {
        newPage();
        List<ITextComponent> out = new ArrayList<>();
        for (List<String> page : this.pages) {
            // tira linhas vazias do fim da página
            int end = page.size();
            while (end > 0 && page.get(end - 1).isEmpty()) {
                end--;
            }
            out.add(new StringTextComponent(String.join("\n", page.subList(0, end))));
        }
        if (out.isEmpty()) {
            out.add(new StringTextComponent(""));
        }
        return out;
    }

    /** Abre as páginas como um livro assinado (mesmo método do Bestiário). */
    public static void openBook(String title, String author, List<ITextComponent> pages) {
        CompoundNBT tag = new CompoundNBT();
        tag.putString("title", title);
        tag.putString("author", author);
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
