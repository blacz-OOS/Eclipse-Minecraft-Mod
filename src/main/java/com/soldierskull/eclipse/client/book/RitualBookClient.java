package com.soldierskull.eclipse.client.book;

import java.util.ArrayList;
import java.util.List;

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

import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Monta e abre o Livro de Rituais. Cada ritual do {@link RitualRegistry} ganha suas páginas:
 * nome, para que serve, custos e como fazer. Os dados mecânicos (poder, ingredientes, oferendas,
 * círculo, duração, requisitos) são lidos do próprio ritual, então nunca ficam desatualizados;
 * só nome, descrição e custos extras (Corrupção, lobos...) vêm do lang:
 * {@code ritual.eclipse.<id>.name / .desc / .cost}.
 */
@OnlyIn(Dist.CLIENT)
public final class RitualBookClient {

    private static final int INDEX_PER_PAGE = 11;

    private RitualBookClient() {
    }

    private static String t(String key, Object... args) {
        return new TranslationTextComponent(key, args).getString();
    }

    private static String nameOf(Ritual ritual) {
        return t("ritual.eclipse." + ritual.getId().getPath() + ".name");
    }

    public static void open() {
        List<Ritual> rituals = new ArrayList<>(RitualRegistry.getAll().values());
        BookPaginator book = new BookPaginator();

        // Capa
        book.text("§5§l", t("book.eclipse.ritual.title"));
        book.blank();
        book.text("§0", t("book.eclipse.ritual.subtitle"));
        book.blank();
        book.text("§6", t("book.eclipse.ritual.count", rituals.size()));

        // Como funciona um ritual (vale para todos)
        book.newPage();
        book.text("§6§l", t("book.eclipse.ritual.basics.title"));
        book.blank();
        book.text("§0", t("book.eclipse.ritual.basics.body"));

        // Índice
        for (int start = 0; start < rituals.size(); start += INDEX_PER_PAGE) {
            book.newPage();
            book.text("§1§l", t("book.eclipse.ritual.index"));
            for (int i = start; i < Math.min(rituals.size(), start + INDEX_PER_PAGE); i++) {
                book.text("§0", (i + 1) + ". " + nameOf(rituals.get(i)));
            }
        }

        // Um bloco de páginas por ritual
        for (int i = 0; i < rituals.size(); i++) {
            appendRitual(book, rituals.get(i), i + 1);
        }

        BookPaginator.openBook("Book of Rituals", "Eclipse", book.build());
    }

    private static void appendRitual(BookPaginator book, Ritual ritual, int number) {
        String path = ritual.getId().getPath();
        book.newPage();
        book.text("§5§l", number + ". " + nameOf(ritual));
        book.text("§8", t("book.eclipse.ritual.altar.label") + " " + t("book.eclipse.ritual.altar." + ritual.getCategory().name().toLowerCase()));
        book.blank();

        // Para que serve
        book.text("§1§l", t("book.eclipse.ritual.purpose"));
        book.text("§0", t("ritual.eclipse." + path + ".desc"));
        book.blank();

        // Custos
        book.ensureLines(5);
        book.text("§6§l", t("book.eclipse.ritual.costs"));
        if (ritual.getRitualPowerCost() > 0) {
            book.text("§0", "- " + t("book.eclipse.ritual.cost.power", ritual.getRitualPowerCost()));
        }
        RitualIngredient primary = ritual.getPrimaryIngredient();
        if (primary != null) {
            book.text("§0", "- " + ingredientText(primary));
        }
        for (RitualIngredient offering : ritual.getOfferings()) {
            book.text("§0", "- " + ingredientText(offering));
        }
        book.text("§0", "- " + t("ritual.eclipse." + path + ".cost"));
        book.blank();

        // Como fazer
        book.ensureLines(6);
        book.text("§2§l", t("book.eclipse.ritual.how"));
        int step = 1;
        book.text("§0", (step++) + ". " + altarStep(ritual));
        if (!ritual.isCircleExempt()) {
            int size = ritual.getCircleSize().getSize();
            book.text("§0", (step++) + ". " + t("book.eclipse.ritual.step.circle", size, size));
        } else {
            book.text("§0", (step++) + ". " + t("book.eclipse.ritual.step.no_circle"));
        }
        if (ritual.getRitualPowerCost() > 0) {
            book.text("§0", (step++) + ". " + t("book.eclipse.ritual.step.power", ritual.getRitualPowerCost()));
        }
        if (primary != null) {
            book.text("§0", (step++) + ". " + t("book.eclipse.ritual.step.primary", ingredientName(primary)));
        }
        if (!ritual.getOfferings().isEmpty()) {
            book.text("§0", (step++) + ". " + t("book.eclipse.ritual.step.offerings"));
        }
        book.text("§0", (step++) + ". " + t("book.eclipse.ritual.step.start", Math.max(1, ritual.getDurationTicks() / 20)));
        if (ritual.requiresInitiatorNearby()) {
            book.text("§8", t("book.eclipse.ritual.step.stay_close"));
        }

        // Requisitos
        List<String> requirements = new ArrayList<>();
        for (RitualRequirement requirement : ritual.getRequirements()) {
            requirements.add(requirementText(requirement));
        }
        if (!requirements.isEmpty()) {
            book.blank();
            book.ensureLines(3);
            book.text("§4§l", t("book.eclipse.ritual.requirements"));
            for (String requirement : requirements) {
                book.text("§0", "- " + requirement);
            }
        }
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
