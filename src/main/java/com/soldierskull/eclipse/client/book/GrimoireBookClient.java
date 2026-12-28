package com.soldierskull.eclipse.client.book;

import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Abre o Grimório do Eclipse no livro do Eclipse. Os textos são chaves "grimoire.eclipse.v2.*":
 * intro, e para cada capítulo: .name, .count e, por entrada N, .N.title e .N.text.
 */
@OnlyIn(Dist.CLIENT)
public final class GrimoireBookClient {

    private static final String[] CHAPTERS = {"notes", "concepts", "vampire", "werewolf", "hunters", "cultists",
            "bestiary", "eclipse", "abyss", "alchemy", "final"};
    private static final String[] ICONS = {"eclipse:eclipse_grimoire", "eclipse:abyss_dust", "eclipse:vampire_fang",
            "eclipse:werewolf_fang", "eclipse:hunter_badge", "eclipse:cultist_mask", "eclipse:hunter_bestiary",
            "eclipse:eclipse_crystal", "eclipse:abyss_core", "eclipse:eclipse_cauldron", "eclipse:eclipse_grimoire"};

    private GrimoireBookClient() {
    }

    private static String t(String key, Object... args) {
        return new TranslationTextComponent(key, args).getString();
    }

    public static void open() {
        EclipseBook book = new EclipseBook("grimoire", t("item.eclipse.eclipse_grimoire"),
                t("grimoire.eclipse.v2.intro"), BookIcons.of("eclipse:eclipse_grimoire"));
        for (int i = 0; i < CHAPTERS.length; i++) {
            String base = "grimoire.eclipse.v2." + CHAPTERS[i];
            int count;
            try {
                count = Integer.parseInt(t(base + ".count").trim());
            } catch (NumberFormatException e) {
                continue; // capitulo ausente no lang
            }
            EclipseBook.Node chapter = book.root.category(CHAPTERS[i], t(base + ".name"), BookIcons.of(ICONS[i]),
                    "§8" + t("book.eclipse.grimoire.chapter_entries", count));
            for (int n = 1; n <= count; n++) {
                chapter.entry(CHAPTERS[i] + n, t(base + "." + n + ".title"), BookIcons.of(ICONS[i]))
                        .text(t(base + "." + n + ".text"));
            }
        }
        EclipseBookScreen.open(book);
    }
}
