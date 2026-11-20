package com.soldierskull.eclipse.item.bestiary;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Espécies do Bestiário do Caçador, na ordem em que as seções aparecem no livro.
 * Cada chave é o registry path da entidade em "eclipse:" (e também o sufixo das
 * traduções entity.eclipse.&lt;chave&gt; e bestiary.eclipse.&lt;chave&gt;.*).
 */
public final class BestiarySpecies {

    /** Habilidade dos Caçadores que concede o livro e libera o registro das espécies. */
    public static final String REQUIRED_SKILL = "cacadores_conhecimento_de_monstros";

    public static final List<String> ALL = Collections.unmodifiableList(Arrays.asList(
            // Terrestres
            "ash_ghoul", "blood_worm", "dry_body", "mapinguari", "mist_ghoulin", "sulfur_hound", "wendigo",
            // Sangue e Lua
            "vampire", "hispo_werewolf", "brasilian_werewolf",
            // Etéreos
            "forest_specter", "ghost",
            // Abissais
            "abyssal_hand", "aether_parasite", "corrupted_saci", "ember_imp", "void_observer"));

    private BestiarySpecies() {
    }

    public static boolean contains(String key) {
        return ALL.contains(key);
    }
}
