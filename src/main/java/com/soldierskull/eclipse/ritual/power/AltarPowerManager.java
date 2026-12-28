package com.soldierskull.eclipse.ritual.power;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.soldierskull.eclipse.Eclipse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.minecraft.block.Block;
import net.minecraft.profiler.IProfiler;
import net.minecraft.resources.IResourceManager;
import net.minecraft.client.resources.JsonReloadListener;
import net.minecraft.tags.ITag;
import net.minecraft.tags.TagCollectionManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Fontes de Ritual Power dos altares, 100% data-driven (datapack):
 *
 * <pre>
 * data/eclipse/altar_power/blocks/*.json
 *   { "altars": ["altar","moon"],            // opcional; padrao = todos (altar, blood, moon, abyss)
 *     "sources": [ { "block": "minecraft:grass_block", "power": 1, "limit": 20 },
 *                  { "tag":   "minecraft:flowers",     "power": 2, "limit": 20 } ] }
 *
 * data/eclipse/altar_power/upgrades/*.json
 *   { "altars": [...],                       // opcional
 *     "values": [ { "block": "minecraft:wither_skeleton_skull",
 *                   "powerMultiplier": 1.5, "rechargeMultiplier": 1.5, "priority": 1 }, ... ] }
 * </pre>
 *
 * Fonte: cada bloco proximo soma {@code power}, ate o teto {@code limit} daquela fonte (variedade rende mais
 * que quantidade). Upgrade: cada arquivo e um "grupo"; vale so o bloco de maior {@code priority} presente
 * perto do altar, e ele multiplica o limite de poder e/ou a recarga.
 */
@Mod.EventBusSubscriber(modid = Eclipse.MOD_ID)
public final class AltarPowerManager extends JsonReloadListener {

    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new GsonBuilder().create();

    public static final AltarPowerManager INSTANCE = new AltarPowerManager();

    /** Fonte de poder: ate {@code limit} de pontos, {@code power} por bloco. */
    public static final class Source {
        public final int power;
        public final int limit;
        @Nullable
        public final Set<String> altars;
        final ResourceLocation block;
        final ResourceLocation tag;

        Source(int power, int limit, @Nullable Set<String> altars, ResourceLocation block, ResourceLocation tag) {
            this.power = power;
            this.limit = limit;
            this.altars = altars;
            this.block = block;
            this.tag = tag;
        }

        public boolean appliesTo(String altarKind) {
            return this.altars == null || this.altars.contains(altarKind);
        }
    }

    /** Um bloco de upgrade; o grupo e o arquivo de origem. */
    public static final class Upgrade {
        public final Block block;
        public final double powerMultiplier;
        public final double rechargeMultiplier;
        public final int priority;

        Upgrade(Block block, double powerMultiplier, double rechargeMultiplier, int priority) {
            this.block = block;
            this.powerMultiplier = powerMultiplier;
            this.rechargeMultiplier = rechargeMultiplier;
            this.priority = priority;
        }
    }

    public static final class UpgradeGroup {
        public final List<Upgrade> values;
        @Nullable
        public final Set<String> altars;

        UpgradeGroup(List<Upgrade> values, @Nullable Set<String> altars) {
            this.values = values;
            this.altars = altars;
        }
    }

    private volatile List<Source> sources = Collections.emptyList();
    private volatile List<UpgradeGroup> upgradeGroups = Collections.emptyList();
    /** Bloco -> fontes que o cobrem (tags resolvidas na 1a consulta apos cada reload). */
    private volatile Map<Block, List<Source>> resolved = null;

    private AltarPowerManager() {
        super(GSON, "altar_power");
    }

    @SubscribeEvent
    public static void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(INSTANCE);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, IResourceManager manager, IProfiler profiler) {
        List<Source> newSources = new ArrayList<>();
        List<UpgradeGroup> newGroups = new ArrayList<>();
        for (Map.Entry<ResourceLocation, JsonElement> file : files.entrySet()) {
            ResourceLocation id = file.getKey();
            try {
                JsonObject root = file.getValue().getAsJsonObject();
                Set<String> altars = readAltars(root);
                if (id.getPath().startsWith("blocks/")) {
                    JsonArray array = root.getAsJsonArray("sources");
                    for (JsonElement element : array) {
                        JsonObject o = element.getAsJsonObject();
                        ResourceLocation block = o.has("block") ? new ResourceLocation(o.get("block").getAsString()) : null;
                        ResourceLocation tag = o.has("tag") ? new ResourceLocation(o.get("tag").getAsString()) : null;
                        if (block == null && tag == null) {
                            continue;
                        }
                        int power = Math.max(0, o.get("power").getAsInt());
                        int limit = Math.max(0, o.get("limit").getAsInt());
                        newSources.add(new Source(power, limit, altars, block, tag));
                    }
                } else if (id.getPath().startsWith("upgrades/")) {
                    List<Upgrade> values = new ArrayList<>();
                    for (JsonElement element : root.getAsJsonArray("values")) {
                        JsonObject o = element.getAsJsonObject();
                        Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(o.get("block").getAsString()));
                        if (block == null || block == net.minecraft.block.Blocks.AIR) {
                            continue;
                        }
                        values.add(new Upgrade(block,
                                o.has("powerMultiplier") ? o.get("powerMultiplier").getAsDouble() : 1.0D,
                                o.has("rechargeMultiplier") ? o.get("rechargeMultiplier").getAsDouble() : 1.0D,
                                o.has("priority") ? o.get("priority").getAsInt() : 0));
                    }
                    if (!values.isEmpty()) {
                        newGroups.add(new UpgradeGroup(values, altars));
                    }
                }
            } catch (RuntimeException e) {
                LOGGER.error("[Eclipse] altar_power: arquivo invalido {}", id, e);
            }
        }
        this.sources = newSources;
        this.upgradeGroups = newGroups;
        this.resolved = null;
        LOGGER.info("[Eclipse] altar_power: {} fontes, {} grupos de upgrade", newSources.size(), newGroups.size());
    }

    @Nullable
    private static Set<String> readAltars(JsonObject root) {
        if (!root.has("altars")) {
            return null;
        }
        Set<String> out = new HashSet<>();
        for (JsonElement e : root.getAsJsonArray("altars")) {
            out.add(e.getAsString());
        }
        return out;
    }

    /** Fontes que cobrem este bloco (lista vazia se nenhuma). Resolve tags sob demanda. */
    public List<Source> sourcesFor(Block block) {
        Map<Block, List<Source>> map = this.resolved;
        if (map == null) {
            map = buildResolved();
            this.resolved = map;
        }
        List<Source> list = map.get(block);
        return list == null ? Collections.emptyList() : list;
    }

    private Map<Block, List<Source>> buildResolved() {
        Map<Block, List<Source>> map = new IdentityHashMap<>();
        for (Source source : this.sources) {
            if (source.block != null) {
                Block block = ForgeRegistries.BLOCKS.getValue(source.block);
                if (block != null && block != net.minecraft.block.Blocks.AIR) {
                    map.computeIfAbsent(block, b -> new ArrayList<>()).add(source);
                }
            }
            if (source.tag != null) {
                ITag<Block> tag = TagCollectionManager.getInstance().getBlocks().getTag(source.tag);
                if (tag != null) {
                    for (Block block : tag.getValues()) {
                        map.computeIfAbsent(block, b -> new ArrayList<>()).add(source);
                    }
                }
            }
        }
        return map;
    }

    public boolean hasSources() {
        return !this.sources.isEmpty();
    }

    public List<UpgradeGroup> getUpgradeGroups() {
        return this.upgradeGroups;
    }

    /** Resultado de uma varredura ao redor de um altar. */
    public static final class Scan {
        public final double score;
        public final double powerMultiplier;
        public final double rechargeMultiplier;

        Scan(double score, double powerMultiplier, double rechargeMultiplier) {
            this.score = score;
            this.powerMultiplier = powerMultiplier;
            this.rechargeMultiplier = rechargeMultiplier;
        }
    }

    /** Varre os blocos carregados ao redor do altar. Chamar so no servidor, esparsamente (a cada ~5 s). */
    @Nullable
    public Scan scan(net.minecraft.world.World world, net.minecraft.util.math.BlockPos center, String altarKind) {
        final int r = 8;
        net.minecraft.util.math.BlockPos min = center.offset(-r, -3, -r);
        net.minecraft.util.math.BlockPos max = center.offset(r, 6, r);
        if (!world.isAreaLoaded(center, r + 1)) {
            return null;
        }
        Map<Source, Integer> counts = new HashMap<>();
        Map<UpgradeGroup, Upgrade> best = new HashMap<>();
        final int ur = 4;
        net.minecraft.util.math.BlockPos.Mutable p = new net.minecraft.util.math.BlockPos.Mutable();
        for (int x = min.getX(); x <= max.getX(); x++) {
            for (int z = min.getZ(); z <= max.getZ(); z++) {
                boolean upgradeColumn = Math.abs(x - center.getX()) <= ur && Math.abs(z - center.getZ()) <= ur;
                for (int y = min.getY(); y <= max.getY(); y++) {
                    p.set(x, y, z);
                    Block block = world.getBlockState(p).getBlock();
                    if (block == net.minecraft.block.Blocks.AIR || block == net.minecraft.block.Blocks.CAVE_AIR) {
                        continue;
                    }
                    for (Source source : sourcesFor(block)) {
                        if (source.appliesTo(altarKind)) {
                            counts.merge(source, 1, Integer::sum);
                        }
                    }
                    if (upgradeColumn && y >= center.getY() - 1 && y <= center.getY() + 3) {
                        for (UpgradeGroup group : this.upgradeGroups) {
                            if (group.altars != null && !group.altars.contains(altarKind)) {
                                continue;
                            }
                            for (Upgrade up : group.values) {
                                if (up.block == block) {
                                    Upgrade current = best.get(group);
                                    if (current == null || up.priority > current.priority) {
                                        best.put(group, up);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        double score = 0.0D;
        for (Map.Entry<Source, Integer> e : counts.entrySet()) {
            score += Math.min(e.getKey().limit, e.getValue() * e.getKey().power);
        }
        double powerMult = 1.0D;
        double rechargeMult = 1.0D;
        for (Upgrade up : best.values()) {
            powerMult *= Math.max(0.0D, up.powerMultiplier);
            rechargeMult *= Math.max(0.0D, up.rechargeMultiplier);
        }
        // teto: empilhar muitos grupos nao pode quebrar o balanceamento
        powerMult = Math.min(4.0D, powerMult);
        rechargeMult = Math.min(4.0D, rechargeMult);
        return new Scan(score, powerMult, rechargeMult);
    }
}
