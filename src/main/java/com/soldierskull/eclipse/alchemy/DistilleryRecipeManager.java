package com.soldierskull.eclipse.alchemy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.soldierskull.eclipse.Eclipse;

import net.minecraft.client.resources.JsonReloadListener;
import net.minecraft.item.ItemStack;
import net.minecraft.profiler.IProfiler;
import net.minecraft.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Carrega data/eclipse/distillery/*.json:
 * <pre>
 * { "inputs":  [ { "item": "eclipse:sanguine_gland", "count": 1 } ],       // 1 ou 2 entradas
 *   "jars": 1,                                                             // garrafas de vidro consumidas
 *   "outputs": [ { "item": "eclipse:vampire_blood_bottle", "count": 1 },   // 1 ou 2 saidas
 *                { "item": "minecraft:bone_meal", "count": 2 } ],
 *   "power": 10, "time": 240 }
 * </pre>
 */
@Mod.EventBusSubscriber(modid = Eclipse.MOD_ID)
public final class DistilleryRecipeManager extends JsonReloadListener {

    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new GsonBuilder().create();

    public static final DistilleryRecipeManager INSTANCE = new DistilleryRecipeManager();

    private volatile List<DistilleryRecipe> recipes = Collections.emptyList();

    private DistilleryRecipeManager() {
        super(GSON, "distillery");
    }

    @SubscribeEvent
    public static void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(INSTANCE);
    }

    private static List<DistilleryRecipe.Stack> readStacks(JsonObject root, String key, int max) {
        List<DistilleryRecipe.Stack> list = new ArrayList<>();
        for (JsonElement element : root.getAsJsonArray(key)) {
            JsonObject o = element.getAsJsonObject();
            list.add(new DistilleryRecipe.Stack(new ResourceLocation(o.get("item").getAsString()),
                    o.has("count") ? o.get("count").getAsInt() : 1));
        }
        if (list.isEmpty() || list.size() > max) {
            throw new IllegalArgumentException(key + " precisa de 1 a " + max + " entradas");
        }
        return list;
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, IResourceManager manager, IProfiler profiler) {
        List<DistilleryRecipe> loaded = new ArrayList<>();
        for (Map.Entry<ResourceLocation, JsonElement> file : files.entrySet()) {
            try {
                JsonObject root = file.getValue().getAsJsonObject();
                loaded.add(new DistilleryRecipe(file.getKey(),
                        readStacks(root, "inputs", 2),
                        root.has("jars") ? root.get("jars").getAsInt() : 0,
                        readStacks(root, "outputs", 2),
                        root.has("power") ? root.get("power").getAsInt() : 0,
                        root.has("time") ? root.get("time").getAsInt() : 200));
            } catch (RuntimeException e) {
                LOGGER.error("[Eclipse] distillery: receita invalida {}", file.getKey(), e);
            }
        }
        this.recipes = loaded;
        LOGGER.info("[Eclipse] distillery: {} receitas", loaded.size());
    }

    /** Todas as receitas carregadas (somente leitura). */
    public List<DistilleryRecipe> getAll() {
        return this.recipes;
    }

    @Nullable
    public DistilleryRecipe find(ItemStack a, ItemStack b, ItemStack jar) {
        for (DistilleryRecipe recipe : this.recipes) {
            if (recipe.matches(a, b, jar)) {
                return recipe;
            }
        }
        return null;
    }

    @Nullable
    public DistilleryRecipe get(ResourceLocation id) {
        for (DistilleryRecipe recipe : this.recipes) {
            if (recipe.getId().equals(id)) {
                return recipe;
            }
        }
        return null;
    }
}
