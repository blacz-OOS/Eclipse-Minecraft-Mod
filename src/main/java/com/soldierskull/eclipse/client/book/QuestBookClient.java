package com.soldierskull.eclipse.client.book;

import java.util.List;

import com.soldierskull.eclipse.quests.Quest;
import com.soldierskull.eclipse.quests.QuestRegistry;

import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Monta e abre o Livro de Missões: registro das missões concluídas. */
@OnlyIn(Dist.CLIENT)
public final class QuestBookClient {

    private QuestBookClient() {
    }

    private static String t(String key, Object... args) {
        return new TranslationTextComponent(key, args).getString();
    }

    public static void open(List<String> completed) {
        BookPaginator book = new BookPaginator();

        int completedCount = 0;
        for (Quest quest : QuestRegistry.getAll()) {
            if (completed.contains(quest.getId())) {
                completedCount++;
            }
        }

        // Capa + resumo
        book.text("§5§l", t("book.eclipse.quest.title"));
        book.blank();
        book.text("§0", t("book.eclipse.quest.subtitle"));
        book.blank();
        book.text("§2", t("book.eclipse.quest.summary.completed", completedCount));
        book.blank();
        book.text("§8", t("book.eclipse.quest.see_status"));

        // Concluídas
        book.newPage();
        book.text("§2§l", t("book.eclipse.quest.section.completed"));
        book.blank();
        if (completedCount == 0) {
            book.text("§8", t("book.eclipse.quest.none_completed"));
        }
        for (Quest quest : QuestRegistry.getAll()) {
            if (!completed.contains(quest.getId())) {
                continue;
            }
            book.text("§2", "✔ " + t(quest.getDisplayNameKey()));
        }

        BookPaginator.openBook("Quest Log", "Eclipse", book.build());
    }
}
