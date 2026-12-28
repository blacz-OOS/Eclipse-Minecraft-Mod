package com.soldierskull.eclipse.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import com.soldierskull.eclipse.client.book.BookIcons;
import com.soldierskull.eclipse.client.book.EclipseBook;
import com.soldierskull.eclipse.client.book.EclipseBookScreen;
import com.soldierskull.eclipse.client.book.EntityBookPage;
import com.soldierskull.eclipse.item.bestiary.BestiarySpecies;

import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Abre o Bestiário do Caçador no livro do Eclipse: um capítulo por grupo de criaturas; cada espécie descoberta
 * vira uma entrada (criatura em 3D + história, habilidades e fraquezas) e as demais aparecem seladas.
 */
@OnlyIn(Dist.CLIENT)
public final class BestiaryClient {

    private static final String[][] GROUPS = {
            {"terrestrial", "ash_ghoul", "blood_worm", "dry_body", "mapinguari", "mist_ghoulin", "sulfur_hound", "wendigo"},
            {"blood_moon", "vampire", "hispo_werewolf", "brasilian_werewolf"},
            {"ethereal", "forest_specter", "ghost"},
            {"abyssal", "abyssal_hand", "aether_parasite", "corrupted_saci", "ember_imp", "void_observer"}};

    private BestiaryClient() {
    }

    private static String t(String key, Object... args) {
        return new TranslationTextComponent(key, args).getString();
    }

    public static void open(Set<String> unlocked) {
        int found = 0;
        for (String key : BestiarySpecies.ALL) {
            if (unlocked.contains(key)) {
                found++;
            }
        }
        EclipseBook book = new EclipseBook("bestiary", t("item.eclipse.hunter_bestiary"),
                t("bestiary.eclipse.landing") + "\n\n§2" + t("bestiary.eclipse.found", found, BestiarySpecies.ALL.size()),
                BookIcons.of("eclipse:hunter_bestiary"));

        List<String[]> groups = new ArrayList<>(Arrays.asList(GROUPS));
        List<String> rest = new ArrayList<>(BestiarySpecies.ALL);
        for (String[] group : GROUPS) {
            rest.removeAll(Arrays.asList(group).subList(1, group.length));
        }
        if (!rest.isEmpty()) {
            List<String> other = new ArrayList<>();
            other.add("other");
            other.addAll(rest);
            groups.add(other.toArray(new String[0]));
        }

        for (String[] group : groups) {
            EclipseBook.Node category = null;
            for (int i = 1; i < group.length; i++) {
                String key = group[i];
                if (!BestiarySpecies.contains(key)) {
                    continue;
                }
                if (category == null) {
                    category = book.root.category(group[0], t("bestiary.eclipse.group." + group[0]),
                            BookIcons.of("eclipse:" + group[1] + "_spawn_egg"), t("bestiary.eclipse.group." + group[0] + ".desc"));
                }
                if (unlocked.contains(key)) {
                    category.entry(key, t("entity.eclipse." + key), BookIcons.of("eclipse:" + key + "_spawn_egg"))
                            .text(t("bestiary.eclipse." + key + ".history")).blank()
                            .text(t("bestiary.eclipse." + key + ".abilities")).blank()
                            .text(t("bestiary.eclipse." + key + ".weakness"))
                            .pin(new EntityBookPage(key));
                } else {
                    category.entry(key, "???", BookIcons.of("minecraft:barrier")).lock(t("bestiary.eclipse.locked"));
                }
            }
        }
        EclipseBookScreen.open(book);
    }
}
