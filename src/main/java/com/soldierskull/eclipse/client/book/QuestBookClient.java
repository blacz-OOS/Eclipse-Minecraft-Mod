package com.soldierskull.eclipse.client.book;

import java.util.List;

import com.soldierskull.eclipse.quests.Quest;
import com.soldierskull.eclipse.quests.QuestObjective;
import com.soldierskull.eclipse.quests.QuestRegistry;
import com.soldierskull.eclipse.quests.QuestReward;

import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Monta e abre o Livro de Missões: um capítulo por origem (geral, raça, facção) com as missões concluídas,
 * cada uma com descrição, objetivos e recompensa.
 */
@OnlyIn(Dist.CLIENT)
public final class QuestBookClient {

    private static final int INK = EclipseBookScreen.INK;

    private QuestBookClient() {
    }

    private static String t(String key, Object... args) {
        return new TranslationTextComponent(key, args).getString();
    }

    /** Chave do capítulo da missão: "general", "race:VAMPIRE" ou "faction:HUNTERS". */
    private static String groupOf(Quest quest) {
        if (quest.getRaceRequirement() != null) {
            return "race:" + quest.getRaceRequirement().name();
        }
        if (quest.getFactionRequirement() != null && quest.getFactionRequirement().name().equals("NONE") == false) {
            return "faction:" + quest.getFactionRequirement().name();
        }
        return "general";
    }

    private static String groupName(Quest quest) {
        if (quest.getRaceRequirement() != null) {
            return quest.getRaceRequirement().getDisplayName().getString();
        }
        if (quest.getFactionRequirement() != null && quest.getFactionRequirement().name().equals("NONE") == false) {
            return quest.getFactionRequirement().getDisplayName().getString();
        }
        return t("book.eclipse.quest.chapter.general");
    }

    private static String groupIcon(String key) {
        if (key.endsWith("VAMPIRE")) {
            return "eclipse:vampire_fang";
        }
        if (key.endsWith("WEREWOLF")) {
            return "eclipse:werewolf_fang";
        }
        if (key.endsWith("HUNTERS")) {
            return "eclipse:hunter_badge";
        }
        if (key.endsWith("CULTISTS")) {
            return "eclipse:cultist_mask";
        }
        return "eclipse:quest_book";
    }

    public static void open(List<String> completed) {
        int done = 0;
        for (Quest quest : QuestRegistry.getAll()) {
            if (completed.contains(quest.getId())) {
                done++;
            }
        }
        String landing = t("book.eclipse.quest.subtitle") + "\n\n§2" + t("book.eclipse.quest.summary.completed", done);
        if (done == 0) {
            landing += "\n\n§8" + t("book.eclipse.quest.none_completed");
        }
        landing += "\n\n§8" + t("book.eclipse.quest.see_status");
        EclipseBook book = new EclipseBook("quest", t("item.eclipse.quest_book"), landing, BookIcons.of("eclipse:quest_book"));

        // capitulos na ordem: geral, raças, facções (so os que tem missao concluida)
        String[] order = {"general", "race:HUMAN", "race:VAMPIRE", "race:WEREWOLF", "faction:HUNTERS", "faction:CULTISTS"};
        java.util.Set<String> seen = new java.util.LinkedHashSet<>();
        for (String key : order) {
            seen.add(key);
        }
        for (Quest quest : QuestRegistry.getAll()) {
            seen.add(groupOf(quest));
        }
        for (String key : seen) {
            EclipseBook.Node chapter = null;
            for (Quest quest : QuestRegistry.getAll()) {
                if (!completed.contains(quest.getId()) || !groupOf(quest).equals(key)) {
                    continue;
                }
                if (chapter == null) {
                    String name = groupName(quest);
                    chapter = book.root.category(key.replace(':', '_').toLowerCase(), name, BookIcons.of(groupIcon(key)),
                            key.equals("general") ? t("book.eclipse.quest.chapter.general.desc")
                                    : t("book.eclipse.quest.chapter.desc", name));
                }
                appendQuest(chapter, quest);
            }
        }
        EclipseBookScreen.open(book);
    }

    private static void appendQuest(EclipseBook.Node chapter, Quest quest) {
        QuestReward reward = quest.getReward();
        String icon = "eclipse:quest_book";
        if (reward != null && !reward.getItems().isEmpty()) {
            icon = reward.getItems().get(0).itemId;
        }
        EclipseBook.Node e = chapter.entry(quest.getId(), t(quest.getDisplayNameKey()), BookIcons.of(icon));
        e.text(INK, t(quest.getDescriptionKey()));
        if (!quest.getObjectives().isEmpty()) {
            e.blank();
            e.keepTogether(3);
            e.heading(0xFF1E3A7A, t("book.eclipse.quest.objectives"));
            for (QuestObjective objective : quest.getObjectives()) {
                e.text(INK, "- " + t(objective.getDescriptionKey()));
            }
        }
        if (reward != null) {
            e.blank();
            e.keepTogether(3);
            e.heading(0xFF7A4A10, t("book.eclipse.quest.reward"));
            if (reward.getGeneralXp() > 0) {
                e.text(INK, "- " + t("book.eclipse.quest.reward.xp", reward.getGeneralXp()));
            }
            if (reward.getRacialXp() > 0) {
                e.text(INK, "- " + t("book.eclipse.quest.reward.racial_xp", reward.getRacialXp()));
            }
            if (reward.getFactionXp() > 0) {
                e.text(INK, "- " + t("book.eclipse.quest.reward.faction_xp", reward.getFactionXp()));
            }
            if (reward.getSkillPoints() > 0) {
                e.text(INK, "- " + t("book.eclipse.quest.reward.skill_points", reward.getSkillPoints()));
            }
            if (reward.getFactionSkillPoints() > 0) {
                e.text(INK, "- " + t("book.eclipse.quest.reward.faction_skill_points", reward.getFactionSkillPoints()));
            }
            for (QuestReward.ItemReward item : reward.getItems()) {
                e.text(INK, "- " + item.count + "x " + BookIcons.of(item.itemId).getHoverName().getString());
            }
            if (!reward.getRitualsUnlocked().isEmpty()) {
                e.text(INK, "- " + t("book.eclipse.quest.reward.ritual", reward.getRitualsUnlocked().size()));
            }
        }
    }
}
