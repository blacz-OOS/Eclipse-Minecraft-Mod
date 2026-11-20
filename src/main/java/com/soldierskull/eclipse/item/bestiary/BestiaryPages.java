package com.soldierskull.eclipse.item.bestiary;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;

/**
 * Monta as páginas do Bestiário do Caçador para um conjunto de espécies já descobertas.
 * Capa, índice (nomes só das espécies descobertas), e então, na ordem de BestiarySpecies,
 * 3 páginas por espécie descoberta (história, habilidades, fraquezas) ou 1 página selada.
 */
public final class BestiaryPages {

    private static final int INDEX_PER_PAGE = 9;

    private BestiaryPages() {
    }

    public static List<ITextComponent> build(Set<String> unlocked) {
        List<ITextComponent> pages = new ArrayList<>();
        int total = BestiarySpecies.ALL.size();
        int found = 0;
        for (String key : BestiarySpecies.ALL) {
            if (unlocked.contains(key)) {
                found++;
            }
        }

        pages.add(new TranslationTextComponent("bestiary.eclipse.cover", found, total));

        // Índice: espécies descobertas pelo nome, as demais como "???"
        for (int start = 0; start < total; start += INDEX_PER_PAGE) {
            StringTextComponent page = new StringTextComponent("");
            page.append(new TranslationTextComponent("bestiary.eclipse.index.title"));
            for (int i = start; i < Math.min(total, start + INDEX_PER_PAGE); i++) {
                String key = BestiarySpecies.ALL.get(i);
                page.append(new StringTextComponent("\n§2✦ §0"));
                if (unlocked.contains(key)) {
                    page.append(new TranslationTextComponent("entity.eclipse." + key));
                } else {
                    page.append(new StringTextComponent("???"));
                }
            }
            pages.add(page);
        }

        for (String key : BestiarySpecies.ALL) {
            if (unlocked.contains(key)) {
                pages.add(new TranslationTextComponent("bestiary.eclipse." + key + ".history"));
                pages.add(new TranslationTextComponent("bestiary.eclipse." + key + ".abilities"));
                pages.add(new TranslationTextComponent("bestiary.eclipse." + key + ".weakness"));
            } else {
                pages.add(new TranslationTextComponent("bestiary.eclipse.locked"));
            }
        }
        return pages;
    }
}
