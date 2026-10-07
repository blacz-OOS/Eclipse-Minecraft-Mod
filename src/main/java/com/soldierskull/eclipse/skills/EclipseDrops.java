package com.soldierskull.eclipse.skills;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;
import java.util.function.Supplier;

import com.soldierskull.eclipse.item.ModItems;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * Lista de drops especiais do Eclipse (TODOS PLACEHOLDER - valores e itens
 * provisórios, só pra estrutura funcionar).
 *
 * Pra adicionar um drop novo: uma linha em {@link #registerDefaults()}.
 *
 *   register("id", ModItems.ALGUM_ITEM::get, chance(0..1), min, max, filtro);
 *
 * Filtros prontos: {@link #ANY}, {@link #MOD_MOBS_ONLY}, {@link #VANILLA_MOBS_ONLY}
 * e {@link #forType(Supplier)} (um mob específico). Bosses e o Mapinguari nunca
 * entram aqui (ver EclipseCombatEvents.isExcluded).
 */
public final class EclipseDrops {

    /** Um drop possível. */
    public static final class Entry {
        public final String id;
        private final Supplier<? extends Item> item;
        public final float chance;
        public final int min;
        public final int max;
        private final Predicate<LivingEntity> filter;

        private Entry(String id, Supplier<? extends Item> item, float chance, int min, int max,
                      Predicate<LivingEntity> filter) {
            this.id = id;
            this.item = item;
            this.chance = chance;
            this.min = min;
            this.max = Math.max(min, max);
            this.filter = filter;
        }
    }

    // ---- Filtros -------------------------------------------------------------------

    public static final Predicate<LivingEntity> ANY = victim -> true;

    public static final Predicate<LivingEntity> MOD_MOBS_ONLY = victim -> {
        net.minecraft.util.ResourceLocation key = victim.getType().getRegistryName();
        return key != null && "eclipse".equals(key.getNamespace());
    };

    public static final Predicate<LivingEntity> VANILLA_MOBS_ONLY = victim -> {
        net.minecraft.util.ResourceLocation key = victim.getType().getRegistryName();
        return key != null && "minecraft".equals(key.getNamespace());
    };

    public static Predicate<LivingEntity> forType(Supplier<? extends EntityType<?>> type) {
        return victim -> victim.getType() == type.get();
    }

    // ---- Registro ----------------------------------------------------------------------

    private static final List<Entry> ENTRIES = new ArrayList<>();
    private static boolean defaultsLoaded = false;

    public static void register(String id, Supplier<? extends Item> item, float chance, int min, int max,
                                Predicate<LivingEntity> filter) {
        ENTRIES.add(new Entry(id, item, chance, min, max, filter));
    }

    public static List<Entry> all() {
        loadDefaults();
        return Collections.unmodifiableList(ENTRIES);
    }

    private static void loadDefaults() {
        if (defaultsLoaded) return;
        defaultsLoaded = true;
        registerDefaults();
    }

    /** PLACEHOLDERS - ajuste chances e itens depois. Só usa itens que já existem no mod. */
    private static void registerDefaults() {
        register("abyss_dust",        ModItems.ABYSS_DUST::get,        0.30F, 1, 2, ANY);
        register("corrupted_bone",    ModItems.CORRUPTED_BONE::get,    0.25F, 1, 2, ANY);
        register("corrupted_leather", ModItems.CORRUPTED_LEATHER::get, 0.12F, 1, 1, ANY);
        register("abyss_shard",       ModItems.ABYSS_SHARD::get,       0.08F, 1, 1, ANY);
        register("eclipse_fragment",  ModItems.ECLIPSE_FRAGMENT::get,  0.05F, 1, 1, ANY);
        register("eclipse_essence",   ModItems.ECLIPSE_ESSENCE::get,   0.01F, 1, 1, ANY);
        register("abyss_core",        ModItems.ABYSS_CORE::get,        0.005F, 1, 1, MOD_MOBS_ONLY);
    }

    // ---- Sorteio -------------------------------------------------------------------------

    /** Sorteia os drops especiais para uma vítima. lootingLevel vem do LivingDropsEvent. */
    public static void roll(LivingEntity victim, int lootingLevel, Random random, List<ItemStack> out) {
        float lootingBonus = 1.0F + Math.max(0, lootingLevel) * EclipseBalance.LOOTING_CHANCE_BONUS_PER_LEVEL;
        for (Entry entry : all()) {
            if (!entry.filter.test(victim)) continue;
            if (random.nextFloat() >= entry.chance * lootingBonus) continue;
            int count = entry.min + (entry.max > entry.min ? random.nextInt(entry.max - entry.min + 1) : 0);
            if (count > 0) {
                out.add(new ItemStack(entry.item.get(), count));
            }
        }
    }

    private EclipseDrops() {
    }
}
