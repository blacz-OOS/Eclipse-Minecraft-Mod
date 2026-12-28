package com.soldierskull.eclipse.client.book;

import com.soldierskull.eclipse.ritual.Ritual;
import com.soldierskull.eclipse.ritual.RitualIngredient;
import com.soldierskull.eclipse.ritual.RitualRegistry;
import com.soldierskull.eclipse.ritual.RitualRequirement;
import com.soldierskull.eclipse.ritual.requirement.AffinityRequirement;
import com.soldierskull.eclipse.ritual.requirement.FactionLevelRequirement;
import com.soldierskull.eclipse.ritual.requirement.FactionRequirement;
import com.soldierskull.eclipse.ritual.requirement.NightRequirement;
import com.soldierskull.eclipse.ritual.requirement.RaceRequirement;
import com.soldierskull.eclipse.ritual.requirement.TamedWolvesNearbyRequirement;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Monta e abre o Livro de Rituais (um capítulo por escola de rituais, uma entrada por ritual). */
@OnlyIn(Dist.CLIENT)
public final class RitualBookClient {

    private static final int INK = EclipseBookScreen.INK;

    private RitualBookClient() {
    }

    private static String t(String key, Object... args) {
        return new TranslationTextComponent(key, args).getString();
    }

    private static String nameOf(Ritual ritual) {
        return t("ritual.eclipse." + ritual.getId().getPath() + ".name");
    }

    /** 0 geral, 1 sangue, 2 lua, 3 abismo. */
    private static int groupOf(Ritual ritual) {
        switch (ritual.getCategory()) {
            case GENERAL:
            case HUNTER:
                return 0;
            case BLOOD:
            case VAMPIRE:
                return 1;
            case LUNAR:
            case WEREWOLF:
                return 2;
            default:
                return 3;
        }
    }

    public static void open() {
        List<Ritual> all = new ArrayList<>(RitualRegistry.getAll().values());
        EclipseBook book = new EclipseBook("ritual", t("item.eclipse.ritual_book"),
                t("book.eclipse.ritual.subtitle") + "\n\n§8" + t("book.eclipse.ritual.count", all.size()),
                BookIcons.of("eclipse:ritual_book"));

        EclipseBook.Node basics = book.root.category("basics", t("book.eclipse.ritual.group.basics"),
                BookIcons.of("eclipse:ritual_chalk"), t("book.eclipse.ritual.group.basics.desc"));
        basics.entry("how", t("book.eclipse.ritual.basics.title"), BookIcons.of("eclipse:ritual_book"))
                .text(t("book.eclipse.ritual.basics.body"));

        String[] ids = {"general", "blood", "moon", "abyss"};
        String[] icons = {"eclipse:ritual_chalk", "eclipse:blood_chalk", "eclipse:lunar_chalk", "eclipse:abyss_core"};
        for (int group = 0; group < ids.length; group++) {
            EclipseBook.Node category = null;
            for (Ritual ritual : all) {
                if (groupOf(ritual) != group) {
                    continue;
                }
                if (category == null) {
                    category = book.root.category(ids[group], t("book.eclipse.ritual.tab." + ids[group]),
                            BookIcons.of(icons[group]), t("book.eclipse.ritual.group." + ids[group] + ".desc"));
                }
                appendRitual(category, ritual);
            }
        }
        EclipseBookScreen.open(book);
    }

    private static ItemStack iconOf(Ritual ritual, String fallback) {
        RitualIngredient primary = ritual.getPrimaryIngredient();
        if (primary != null) {
            ItemStack[] items = primary.getIngredient().getItems();
            if (items.length > 0) {
                return items[0];
            }
        }
        return BookIcons.of(fallback);
    }

    private static void appendRitual(EclipseBook.Node category, Ritual ritual) {
        String path = ritual.getId().getPath();
        EclipseBook.Node e = category.entry(path, nameOf(ritual), iconOf(ritual, "eclipse:ritual_chalk"));
        e.text(0xFF6B5A3A, t("book.eclipse.ritual.altar.label") + " "
                + t("book.eclipse.ritual.altar." + ritual.getCategory().name().toLowerCase()));
        e.blank();

        e.heading(0xFF1E3A7A, t("book.eclipse.ritual.purpose"));
        e.text(INK, t("ritual.eclipse." + path + ".desc"));
        e.blank();

        e.keepTogether(5);
        e.heading(0xFF7A4A10, t("book.eclipse.ritual.costs"));
        if (ritual.getRitualPowerCost() > 0) {
            e.text(INK, "- " + t("book.eclipse.ritual.cost.power", ritual.getRitualPowerCost()));
        }
        RitualIngredient primary = ritual.getPrimaryIngredient();
        if (primary != null) {
            e.text(INK, "- " + ingredientText(primary));
        }
        for (RitualIngredient offering : ritual.getOfferings()) {
            e.text(INK, "- " + ingredientText(offering));
        }
        e.text(INK, "- " + t("ritual.eclipse." + path + ".cost"));
        e.blank();

        e.keepTogether(6);
        e.heading(0xFF1E6A2A, t("book.eclipse.ritual.how"));
        int step = 1;
        e.text(INK, (step++) + ". " + altarStep(ritual));
        if (!ritual.isCircleExempt() && groupOf(ritual) == 3) {
            // Altar do Abismo: nao usa circulo de giz, e a estrutura 9x9 (diagrama na pagina ao lado)
            e.text(INK, (step++) + ". " + t("book.eclipse.ritual.step.abyss_structure"));
        } else if (!ritual.isCircleExempt()) {
            int size = ritual.getCircleSize().getSize();
            String key;
            if (groupOf(ritual) == 2) {
                e.text(INK, (step++) + ". " + t("book.eclipse.ritual.step.moon_structure"));
                key = null;
            } else {
                key = ritual.isCumulativeRings() ? "book.eclipse.ritual.step.circle_rings" : "book.eclipse.ritual.step.circle";
            }
            if (key != null) {
                e.text(INK, (step++) + ". " + t(key, size, size));
            }
        } else {
            e.text(INK, (step++) + ". " + t("book.eclipse.ritual.step.no_circle"));
        }
        if (ritual.getRitualPowerCost() > 0) {
            e.text(INK, (step++) + ". " + t("book.eclipse.ritual.step.power", ritual.getRitualPowerCost()));
        }
        if (primary != null) {
            e.text(INK, (step++) + ". " + t("book.eclipse.ritual.step.primary", ingredientName(primary)));
        }
        if (!ritual.getOfferings().isEmpty()) {
            e.text(INK, (step++) + ". " + t("book.eclipse.ritual.step.offerings"));
        }
        e.text(INK, (step++) + ". " + t("book.eclipse.ritual.step.start", Math.max(1, ritual.getDurationTicks() / 20)));
        if (ritual.requiresInitiatorNearby()) {
            e.text(0xFF6B5A3A, t("book.eclipse.ritual.step.stay_close"));
        }

        List<String> requirements = new ArrayList<>();
        for (RitualRequirement requirement : ritual.getRequirements()) {
            requirements.add(requirementText(requirement));
        }
        if (!requirements.isEmpty()) {
            e.blank();
            e.keepTogether(3);
            e.heading(0xFF8A1E1E, t("book.eclipse.ritual.requirements"));
            for (String requirement : requirements) {
                e.text(INK, "- " + requirement);
            }
        }
        e.pin(new RitualCirclePage(ritual));
    }

    private static String altarStep(Ritual ritual) {
        return t("book.eclipse.ritual.step.altar", t("book.eclipse.ritual.altar." + ritual.getCategory().name().toLowerCase()));
    }

    private static String ingredientName(RitualIngredient ingredient) {
        ItemStack[] items = ingredient.getIngredient().getItems();
        return items.length == 0 ? "?" : items[0].getHoverName().getString();
    }

    private static String ingredientText(RitualIngredient ingredient) {
        return ingredient.getCount() + "x " + ingredientName(ingredient);
    }

    private static String requirementText(RitualRequirement requirement) {
        if (requirement instanceof NightRequirement) {
            return t("book.eclipse.ritual.req.night");
        }
        if (requirement instanceof FactionRequirement) {
            return t("book.eclipse.ritual.req.faction", ((FactionRequirement) requirement).getRequired().getDisplayName().getString());
        }
        if (requirement instanceof FactionLevelRequirement) {
            return t("book.eclipse.ritual.req.faction_level", ((FactionLevelRequirement) requirement).getMinLevel());
        }
        if (requirement instanceof RaceRequirement) {
            return t("book.eclipse.ritual.req.race", ((RaceRequirement) requirement).getRequired().getDisplayName().getString());
        }
        if (requirement instanceof TamedWolvesNearbyRequirement) {
            return t("book.eclipse.ritual.req.wolves", ((TamedWolvesNearbyRequirement) requirement).getRequiredCount());
        }
        if (requirement instanceof AffinityRequirement) {
            AffinityRequirement affinity = (AffinityRequirement) requirement;
            return t("book.eclipse.ritual.req.affinity", affinity.getType().getDisplayName().getString(), affinity.getMinimum());
        }
        return requirement.describe();
    }
}
