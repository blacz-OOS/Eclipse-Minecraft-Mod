package com.soldierskull.eclipse.world.biome;

import com.soldierskull.eclipse.Eclipse;

import net.minecraft.util.ResourceLocation;

import java.util.HashSet;
import java.util.Set;

/**
 * Biomas da dimensao do Abismo (ceu aberto, noite eterna):
 * - eclipse:death_lands_abyss  Floresta Morta
 * - eclipse:abyss_soul_desert  Deserto de Areia das Almas
 * - eclipse:abyss_swamp        Pantano Sombrio
 * - eclipse:abyss              Cavernas Abissais (relevo alto, cavernas e canions frequentes)
 *
 * Usado por minerios, estruturas e qualquer logica que precise saber se o bioma pertence ao Abismo.
 */
public final class AbyssBiomes {

    public static final ResourceLocation CAVERNS = new ResourceLocation(Eclipse.MOD_ID, "abyss");
    public static final ResourceLocation FOREST = DeathLands.DEATH_LANDS_ABYSS;
    public static final ResourceLocation SOUL_DESERT = new ResourceLocation(Eclipse.MOD_ID, "abyss_soul_desert");
    public static final ResourceLocation SWAMP = new ResourceLocation(Eclipse.MOD_ID, "abyss_swamp");

    private static final Set<ResourceLocation> ALL = new HashSet<>();

    static {
        ALL.add(CAVERNS);
        ALL.add(FOREST);
        ALL.add(SOUL_DESERT);
        ALL.add(SWAMP);
    }

    private AbyssBiomes() {
    }

    public static boolean isAbyssBiome(ResourceLocation name) {
        return name != null && ALL.contains(name);
    }
}
