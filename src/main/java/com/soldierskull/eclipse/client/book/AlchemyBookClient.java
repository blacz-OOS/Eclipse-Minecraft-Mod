package com.soldierskull.eclipse.client.book;

import java.util.List;

import com.soldierskull.eclipse.alchemy.AlchemyRecipeSummary;

import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Monta e abre o Livro de Alquimia: guia de uso das máquinas + uma entrada por receita. */
@OnlyIn(Dist.CLIENT)
public final class AlchemyBookClient {

    private static final int INK = EclipseBookScreen.INK;

    private AlchemyBookClient() {
    }

    private static String t(String key, Object... args) {
        return new TranslationTextComponent(key, args).getString();
    }

    private static String nameOf(String idOrTag) {
        if (idOrTag.startsWith("#")) {
            return idOrTag;
        }
        return BookIcons.of(idOrTag).getHoverName().getString();
    }

    public static void open(List<AlchemyRecipeSummary> recipes) {
        EclipseBook book = new EclipseBook("alchemy", t("item.eclipse.alchemy_book"), t("book.eclipse.alchemy.landing"),
                BookIcons.of("eclipse:eclipse_cauldron"));

        EclipseBook.Node guide = book.root.category("guide", t("book.eclipse.alchemy.group.guide"),
                BookIcons.of("minecraft:book"), t("book.eclipse.alchemy.group.guide.desc"));
        guide.entry("cauldron", t("book.eclipse.alchemy.guide.cauldron.title"), BookIcons.of("eclipse:eclipse_cauldron"))
                .text(t("book.eclipse.alchemy.guide.cauldron.text"));
        guide.entry("distillery", t("book.eclipse.alchemy.guide.distillery.title"), BookIcons.of("eclipse:eclipse_distillery"))
                .text(t("book.eclipse.alchemy.guide.distillery.text"));
        guide.entry("power", t("book.eclipse.alchemy.guide.power.title"), BookIcons.of("eclipse:ritual_chalk"))
                .text(t("book.eclipse.alchemy.guide.power.text"));

        EclipseBook.Node cauldron = null;
        EclipseBook.Node distillery = null;
        for (AlchemyRecipeSummary r : recipes) {
            boolean isCauldron = r.kind.equals(AlchemyRecipeSummary.CAULDRON);
            EclipseBook.Node category;
            if (isCauldron) {
                if (cauldron == null) {
                    cauldron = book.root.category("cauldron", t("book.eclipse.alchemy.group.cauldron"),
                            BookIcons.of("eclipse:eclipse_cauldron"), t("book.eclipse.alchemy.group.cauldron.desc"));
                }
                category = cauldron;
            } else {
                if (distillery == null) {
                    distillery = book.root.category("distillery", t("book.eclipse.alchemy.group.distillery"),
                            BookIcons.of("eclipse:eclipse_distillery"), t("book.eclipse.alchemy.group.distillery.desc"));
                }
                category = distillery;
            }
            if (r.outputs.isEmpty()) {
                continue;
            }
            String[] first = r.outputs.get(0);
            String title = (!"1".equals(first[1]) ? first[1] + "x " : "") + nameOf(first[0]);
            EclipseBook.Node e = category.entry(r.kind + "_" + r.id, title, BookIcons.of(first[0]));

            e.heading(0xFF1E3A7A, t("book.eclipse.alchemy.ingredients"));
            for (String[] in : r.inputs) {
                e.text(INK, "- " + in[1] + "x " + nameOf(in[0]));
            }
            if (r.jars > 0) {
                e.text(INK, "- " + t("book.eclipse.alchemy.jars", r.jars));
            }
            e.blank();
            e.heading(0xFF1E6A2A, t("book.eclipse.alchemy.results"));
            for (String[] out : r.outputs) {
                e.text(INK, "- " + out[1] + "x " + nameOf(out[0]));
            }
            e.blank();
            e.heading(0xFF7A4A10, t("book.eclipse.alchemy.requirements"));
            e.text(INK, "- " + t("book.eclipse.alchemy.power", r.power));
            e.text(INK, "- " + t("book.eclipse.alchemy.time", Math.max(1, r.time / 20)));
            if (r.night) {
                e.text(0xFF8A1E1E, "- " + t("book.eclipse.alchemy.night"));
            }
        }
        EclipseBookScreen.open(book);
    }
}
