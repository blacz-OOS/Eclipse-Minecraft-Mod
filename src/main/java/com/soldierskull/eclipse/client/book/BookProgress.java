package com.soldierskull.eclipse.client.book;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

import net.minecraftforge.fml.loading.FMLPaths;

/**
 * Lembra, no cliente, quais entradas de cada livro ja foram abertas (o "!" vermelho some depois de ler).
 * Arquivo: config/eclipse_book_progress.txt, uma linha "livro|caminho" por entrada lida.
 */
final class BookProgress {

    private static Set<String> read;

    private BookProgress() {
    }

    private static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve("eclipse_book_progress.txt");
    }

    private static Set<String> load() {
        if (read == null) {
            read = new HashSet<>();
            try {
                Path path = file();
                if (Files.exists(path)) {
                    try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            if (!line.trim().isEmpty()) {
                                read.add(line.trim());
                            }
                        }
                    }
                }
            } catch (Exception ignored) {
                // sem arquivo legivel: tudo aparece como novo
            }
        }
        return read;
    }

    private static String key(String bookId, String path) {
        return bookId + "|" + path;
    }

    static boolean isRead(String bookId, String path) {
        return load().contains(key(bookId, path));
    }

    static void markRead(String bookId, String path) {
        if (load().add(key(bookId, path))) {
            try {
                try (BufferedWriter writer = Files.newBufferedWriter(file(), StandardCharsets.UTF_8)) {
                    for (String line : read) {
                        writer.write(line);
                        writer.newLine();
                    }
                }
            } catch (Exception ignored) {
                // so nao persiste ate a proxima sessao
            }
        }
    }
}
