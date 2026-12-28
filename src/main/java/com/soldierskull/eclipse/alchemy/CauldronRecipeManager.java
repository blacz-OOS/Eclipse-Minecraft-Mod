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
 * Carrega as receitas do Caldeirao de data/eclipse/cauldron/*.json:
 * <pre>
 * { "inputs": [ { "item": "eclipse:abyss_shard", "count": 1 }, { "tag": "forge:...", "count": 2 } ],
 *   "output": { "item": "eclipse:abyss_dust", "count": 6 },
 *   "power": 10,          // Ritual Power gasto de um altar proximo (12 blocos)
 *   "time": 200,          // ticks de cozimento
 *   "night": false }      // opcional: so a noite
 * </pre>
 */
@Mod.EventBusSubscriber(modid = Eclipse.MOD_ID)
public final class CauldronRecipeManager extends JsonReloadListener {

    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new GsonBuilder().create();

    public static final CauldronRecipeManager INSTANCE = new CauldronRecipeManager();

    private volatile List<CauldronRecipe> recipes = Collections.emptyList();

    private CauldronRecipeManager() {
        super(GSON, "cauldron");
    }

    @SubscribeEvent
    public static void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(INSTANCE);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, IResourceManager manager, IProfiler profiler) {
        List<CauldronRecipe> loaded = new ArrayList<>();
        for (Map.Entry<ResourceLocation, JsonElement> file : files.entrySet()) {
            try {
                JsonObject root = file.getValue().getAsJsonObject();
                List<CauldronRecipe.Input> inputs = CauldronRecipe.newInputList();
                for (JsonElement element : root.getAsJsonArray("inputs")) {
                    JsonObject o = element.getAsJsonObject();
                    ResourceLocation item = o.has("item") ? new ResourceLocation(o.get("item").getAsString()) : null;
                    ResourceLocation tag = o.has("tag") ? new ResourceLocation(o.get("tag").getAsString()) : null;
                    if (item == null && tag == null) {
                        throw new IllegalArgumentException("ingrediente sem item nem tag");
                    }
                    inputs.add(new CauldronRecipe.Input(item, tag, o.has("count") ? o.get("count").getAsInt() : 1));
                }
                JsonObject out = root.getAsJsonObject("output");
                loaded.add(new CauldronRecipe(file.getKey(), inputs,
                        new ResourceLocation(out.get("item").getAsString()),
                        out.has("count") ? out.get("count").getAsInt() : 1,
                        root.has("power") ? root.get("power").getAsInt() : 0,
                        root.has("time") ? root.get("time").getAsInt() : 200,
                        root.has("night") && root.get("night").getAsBoolean()));
            } catch (RuntimeException e) {
                LOGGER.error("[Eclipse] cauldron: receita invalida {}", file.getKey(), e);
            }
        }
        this.recipes = loaded;
        LOGGER.info("[Eclipse] cauldron: {} receitas", loaded.size());
    }

    /** Todas as receitas carregadas (somente leitura). */
    public List<CauldronRecipe> getAll() {
        return this.recipes;
    }

    @Nullable
    public CauldronRecipe find(List<ItemStack> contents) {
        if (contents.isEmpty()) {
            return null;
        }
        for (CauldronRecipe recipe : this.recipes) {
            if (recipe.matches(contents)) {
                return recipe;
            }
        }
        return null;
    }

    @Nullable
    public CauldronRecipe get(ResourceLocation id) {
        for (CauldronRecipe recipe : this.recipes) {
            if (recipe.getId().equals(id)) {
                return recipe;
            }
        }
        return null;
    }
}
