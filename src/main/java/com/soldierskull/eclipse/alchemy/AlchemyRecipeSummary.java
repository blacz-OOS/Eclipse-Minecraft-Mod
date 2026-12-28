package com.soldierskull.eclipse.alchemy;

import java.util.ArrayList;
import java.util.List;

/** Resumo de uma receita (caldeirao ou destilaria) para enviar ao cliente montar o Livro de Alquimia. */
public final class AlchemyRecipeSummary {

    public static final String CAULDRON = "cauldron";
    public static final String DISTILLERY = "distillery";

    public final String kind;
    public final String id;
    /** Pares {item ou "#tag", quantidade}. */
    public final List<String[]> inputs = new ArrayList<>();
    public final List<String[]> outputs = new ArrayList<>();
    public final int power;
    public final int time;
    public final int jars;
    public final boolean night;

    public AlchemyRecipeSummary(String kind, String id, int power, int time, int jars, boolean night) {
        this.kind = kind;
        this.id = id;
        this.power = power;
        this.time = time;
        this.jars = jars;
        this.night = night;
    }
}
