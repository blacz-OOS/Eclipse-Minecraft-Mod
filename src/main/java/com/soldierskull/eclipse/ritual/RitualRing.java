package com.soldierskull.eclipse.ritual;

import java.util.ArrayList;
import java.util.List;

/**
 * Geometria dos círculos de giz: anéis redondos (não quadrados) em torno do altar.
 *
 * Cada tamanho de círculo corresponde a um raio (7x7 = 3, 11x11 = 5, 15x15 = 7). Um anel é o conjunto
 * de posições (dx, dz) cuja distância ao centro, arredondada, é igual ao raio - assim os cantos do
 * quadrado ficam vazios e o desenho fica circular, como nos círculos de Witchcraft.
 *
 * Cor do giz por anel (quando o ritual é "cumulativo", todos os anéis até o seu tamanho são exigidos):
 * anel de raio 3 = Giz Ritualístico (branco), raio 5 = Giz Lunar (roxo), raio 7 = Giz de Sangue (vermelho).
 */
public final class RitualRing {

    /** Cor/tipo de giz de cada anel. */
    public enum Tone {
        WHITE(3),
        PURPLE(5),
        RED(7);

        private final int radius;

        Tone(int radius) {
            this.radius = radius;
        }

        public int getRadius() {
            return this.radius;
        }
    }

    private static final int[][][] CACHE = new int[9][][];

    private RitualRing() {
    }

    /** Posições (dx, dz) do anel de raio {@code radius}, sem o centro. Resultado em cache - não modificar. */
    public static int[][] positions(int radius) {
        if (radius < 1 || radius >= CACHE.length) {
            return new int[0][];
        }
        int[][] cached = CACHE[radius];
        if (cached == null) {
            List<int[]> list = new ArrayList<>();
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.round(Math.sqrt((double) dx * dx + (double) dz * dz)) == radius) {
                        list.add(new int[] {dx, dz});
                    }
                }
            }
            cached = list.toArray(new int[0][]);
            CACHE[radius] = cached;
        }
        return cached;
    }

    /** Anéis exigidos por um círculo cumulativo desse tamanho: SMALL = [3], MEDIUM = [3, 5], LARGE = [3, 5, 7]. */
    public static List<Tone> tonesUpTo(RitualCircleSize size) {
        List<Tone> tones = new ArrayList<>();
        for (Tone tone : Tone.values()) {
            if (tone.getRadius() <= size.getRadius()) {
                tones.add(tone);
            }
        }
        return tones;
    }

    /** Cor do giz usada no anel único de um ritual não cumulativo (segue a escola do ritual). */
    public static Tone outerTone(RitualCategory category) {
        switch (category) {
            case BLOOD:
            case VAMPIRE:
                return Tone.RED;
            case GENERAL:
            case HUNTER:
                return Tone.WHITE;
            default:
                return Tone.PURPLE;
        }
    }
}
