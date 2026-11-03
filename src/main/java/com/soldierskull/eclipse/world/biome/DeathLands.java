package com.soldierskull.eclipse.world.biome;

import com.soldierskull.eclipse.Eclipse;
import com.soldierskull.eclipse.block.ModBlocks;

import net.minecraft.util.RegistryKey;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;
import net.minecraft.world.biome.Biome;

public final class DeathLands {

    public static final ResourceLocation DEATH_LANDS = new ResourceLocation(Eclipse.MOD_ID, "death_lands");
    public static final ResourceLocation DEATH_LANDS_ABYSS = new ResourceLocation(Eclipse.MOD_ID, "death_lands_abyss");
    public static final RegistryKey<Biome> DEATH_LANDS_KEY = RegistryKey.create(Registry.BIOME_REGISTRY, DEATH_LANDS);

    private DeathLands() {
    }

    public static boolean isDeathLandsName(ResourceLocation name) {
        return DEATH_LANDS.equals(name) || DEATH_LANDS_ABYSS.equals(name);
    }

    /** Verdadeiro se a posição está nas Death Lands (bioma ou chão de grama morta). */
    public static boolean isAt(IWorld world, BlockPos pos) {
        if (world.getBlockState(pos.below()).is(ModBlocks.DEATH_GRASS_BLOCK.get())) {
            return true;
        }
        Biome biome = world.getBiome(pos);
        return biome != null && isDeathLandsName(biome.getRegistryName());
    }
}
