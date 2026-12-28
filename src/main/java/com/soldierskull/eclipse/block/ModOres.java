package com.soldierskull.eclipse.block;

import java.util.LinkedHashMap;
import java.util.Map;

import com.soldierskull.eclipse.Eclipse;
import com.soldierskull.eclipse.item.ModItemGroup;
import com.soldierskull.eclipse.item.ModItems;

import net.minecraft.block.AbstractBlock.Properties;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraftforge.common.ToolType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Minerios tematicos do Eclipse (alem da prata, que continua em ModBlocks).
 *
 * Cada minerio tem: bloco "&lt;nome&gt;_ore", item bruto "raw_&lt;nome&gt;" e
 * lingote "&lt;nome&gt;_ingot". O rubi e uma gema: dropa direto o item "ruby"
 * e nao tem lingote. A geracao no mundo fica em
 * {@link com.soldierskull.eclipse.world.OreGeneration}.
 *
 * Para criar outro minerio: acrescente uma linha em "static { ... }",
 * adicione blockstate/modelos/texturas/lang/loot_table/receitas (copie os de
 * um minerio existente) e uma entrada em OreGeneration.
 */
public final class ModOres {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, Eclipse.MOD_ID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, Eclipse.MOD_ID);

    /** Conjunto de objetos registrados de um minerio. */
    public static final class OreSet {
        public final RegistryObject<Block> ore;
        public final RegistryObject<Item> oreItem;
        /** Item que o minerio dropa (raw_x, ou a gema no caso do rubi). */
        public final RegistryObject<Item> drop;
        /** Lingote fundido; null para gemas. */
        public final RegistryObject<Item> ingot;

        OreSet(RegistryObject<Block> ore, RegistryObject<Item> oreItem,
               RegistryObject<Item> drop, RegistryObject<Item> ingot) {
            this.ore = ore;
            this.oreItem = oreItem;
            this.drop = drop;
            this.ingot = ingot;
        }
    }

    public static final Map<String, OreSet> ALL = new LinkedHashMap<>();

    public static final OreSet SILVER;
    public static final OreSet TENEBRIUM;
    public static final OreSet CINDERITE;
    public static final OreSet AETHERITE;
    public static final OreSet LUNAR;
    public static final OreSet FLORIUM;
    public static final OreSet ESPECTUM;
    public static final OreSet RUBY;

    private ModOres() {
    }

    private static OreSet define(String name, int harvestLevel, float hardness, float resistance,
                                 int light, boolean gem) {
        RegistryObject<Item> drop;
        RegistryObject<Item> ingot = null;
        if (gem) {
            drop = ITEMS.register(name, () -> new Item(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
        } else {
            drop = ITEMS.register("raw_" + name, () -> new Item(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
            ingot = ITEMS.register(name + "_ingot", () -> new Item(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
        }
        return define(name, harvestLevel, hardness, resistance, light, drop, ingot);
    }

    /** Variante para minerios cujos itens (bruto/lingote) ja estao registrados em outro lugar (ex.: prata em ModItems). */
    private static OreSet define(String name, int harvestLevel, float hardness, float resistance,
                                 int light, RegistryObject<Item> drop, RegistryObject<Item> ingot) {
        RegistryObject<Block> ore = BLOCKS.register(name + "_ore", () -> new Block(
                Properties.of(Material.STONE)
                        .strength(hardness, resistance)
                        .sound(SoundType.STONE)
                        .harvestTool(ToolType.PICKAXE)
                        .harvestLevel(harvestLevel)
                        .requiresCorrectToolForDrops()
                        .lightLevel(state -> light)));
        RegistryObject<Item> oreItem = ITEMS.register(name + "_ore", () -> new BlockItem(
                ore.get(), new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

        OreSet set = new OreSet(ore, oreItem, drop, ingot);
        ALL.put(name, set);
        return set;
    }

    static {
        //                         nome         pick  dureza resist luz  gema   (pick = nivel de ferramenta exigido; subiu +1)
        // Prata: bloco e item do minerio agora registrados aqui; raw_silver/silver ficam em ModItems.
        SILVER    = define("silver",    3, 2.5F, 2.5F, 0, ModItems.RAW_SILVER, ModItems.SILVER_INGOT);
        TENEBRIUM = define("tenebrium", 4, 5.0F, 6.0F, 0, false);
        CINDERITE = define("cinderite", 3, 3.5F, 3.5F, 6, false);
        AETHERITE = define("aetherite", 4, 4.5F, 6.0F, 8, false);
        LUNAR     = define("lunar",     3, 3.5F, 3.5F, 4, false);
        FLORIUM   = define("florium",   2, 3.0F, 3.0F, 0, false);
        ESPECTUM  = define("espectum",  3, 3.5F, 3.5F, 0, false);
        RUBY      = define("ruby",      3, 3.0F, 3.0F, 0, true);
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
        ITEMS.register(eventBus);
    }
}
