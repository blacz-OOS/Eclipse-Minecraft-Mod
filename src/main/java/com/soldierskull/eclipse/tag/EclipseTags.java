package com.soldierskull.eclipse.tag;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ITag;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ResourceLocation;

/**
 * Constantes das tags do mod (data/eclipse/tags/...). Usar {@code item.is(EclipseTags.Items.POPPETS)} em vez de
 * listas fixas no codigo; para incluir/remover itens basta editar o JSON da tag. Gerado a partir dos JSONs:
 * ao criar uma tag nova, adicione a constante aqui. Tags "forge:*" nao estao aqui (use Tags.Items do Forge).
 */
public final class EclipseTags {

    private EclipseTags() {
    }

    private static ITag.INamedTag<Item> item(String path) {
        return ItemTags.createOptional(new ResourceLocation("eclipse", path));
    }

    private static ITag.INamedTag<Block> block(String path) {
        return BlockTags.createOptional(new ResourceLocation("eclipse", path));
    }

    public static final class Items {
        public static final ITag.INamedTag<Item> ABYSS_STRUCTURE = item("abyss_structure");
        public static final ITag.INamedTag<Item> ALTARS = item("altars");
        public static final ITag.INamedTag<Item> ARMOR = item("armor");
        public static final ITag.INamedTag<Item> ARMOR_BOOTS = item("armor/boots");
        public static final ITag.INamedTag<Item> ARMOR_CHESTPLATES = item("armor/chestplates");
        public static final ITag.INamedTag<Item> ARMOR_HELMETS = item("armor/helmets");
        public static final ITag.INamedTag<Item> ARMOR_LEGGINGS = item("armor/leggings");
        public static final ITag.INamedTag<Item> ARMOR_SETS_AETHERITE = item("armor_sets/aetherite");
        public static final ITag.INamedTag<Item> ARMOR_SETS_CINDERITE = item("armor_sets/cinderite");
        public static final ITag.INamedTag<Item> ARMOR_SETS_ESPECTUM = item("armor_sets/espectum");
        public static final ITag.INamedTag<Item> ARMOR_SETS_FLORIUM = item("armor_sets/florium");
        public static final ITag.INamedTag<Item> ARMOR_SETS_LUNAR = item("armor_sets/lunar");
        public static final ITag.INamedTag<Item> ARMOR_SETS_PURE_SILVER = item("armor_sets/pure_silver");
        public static final ITag.INamedTag<Item> ARMOR_SETS_RUBY = item("armor_sets/ruby");
        public static final ITag.INamedTag<Item> ARMOR_SETS_TENEBRIUM = item("armor_sets/tenebrium");
        public static final ITag.INamedTag<Item> BOOKS = item("books");
        public static final ITag.INamedTag<Item> CHALKS = item("chalks");
        public static final ITag.INamedTag<Item> CULTIST = item("cultist");
        public static final ITag.INamedTag<Item> DEADWOOD = item("deadwood");
        public static final ITag.INamedTag<Item> ELIXIRS = item("elixirs");
        public static final ITag.INamedTag<Item> FLORA = item("flora");
        public static final ITag.INamedTag<Item> GEMS = item("gems");
        public static final ITag.INamedTag<Item> HUNTER = item("hunter");
        public static final ITag.INamedTag<Item> HUNTER_ARROWS = item("hunter/arrows");
        public static final ITag.INamedTag<Item> INGOTS = item("ingots");
        public static final ITag.INamedTag<Item> MACHINES = item("machines");
        public static final ITag.INamedTag<Item> MATERIALS = item("materials");
        public static final ITag.INamedTag<Item> MATERIALS_ABYSS = item("materials/abyss");
        public static final ITag.INamedTag<Item> MATERIALS_ECLIPSE = item("materials/eclipse");
        public static final ITag.INamedTag<Item> MATERIALS_LUNAR = item("materials/lunar");
        public static final ITag.INamedTag<Item> MATERIALS_SPECTRAL = item("materials/spectral");
        public static final ITag.INamedTag<Item> MOB_DROPS = item("mob_drops");
        public static final ITag.INamedTag<Item> MOB_DROPS_ABYSS = item("mob_drops/abyss");
        public static final ITag.INamedTag<Item> MOB_DROPS_VAMPIRE = item("mob_drops/vampire");
        public static final ITag.INamedTag<Item> MOB_DROPS_WEREWOLF = item("mob_drops/werewolf");
        public static final ITag.INamedTag<Item> ORES = item("ores");
        public static final ITag.INamedTag<Item> POPPET_BASE = item("poppet_base");
        public static final ITag.INamedTag<Item> POPPETS = item("poppets");
        public static final ITag.INamedTag<Item> POTIONS = item("potions");
        public static final ITag.INamedTag<Item> RAW_MATERIALS = item("raw_materials");
        public static final ITag.INamedTag<Item> RELICS = item("relics");
        public static final ITag.INamedTag<Item> RITUAL_BLOCKS = item("ritual_blocks");
        public static final ITag.INamedTag<Item> SILVER_WEAPONS = item("silver_weapons");
        public static final ITag.INamedTag<Item> SPAWN_EGGS = item("spawn_eggs");
        public static final ITag.INamedTag<Item> SPAWN_EGGS_MONSTERS = item("spawn_eggs/monsters");
        public static final ITag.INamedTag<Item> SPAWN_EGGS_NPCS = item("spawn_eggs/npcs");
        public static final ITag.INamedTag<Item> TALISMANS = item("talismans");
        public static final ITag.INamedTag<Item> TOOLS = item("tools");
        public static final ITag.INamedTag<Item> TOOLS_AXES = item("tools/axes");
        public static final ITag.INamedTag<Item> TOOLS_HOES = item("tools/hoes");
        public static final ITag.INamedTag<Item> TOOLS_PICKAXES = item("tools/pickaxes");
        public static final ITag.INamedTag<Item> TOOLS_SHOVELS = item("tools/shovels");
        public static final ITag.INamedTag<Item> TOOLS_SWORDS = item("tools/swords");
        public static final ITag.INamedTag<Item> WEAPONS = item("weapons");

        private Items() {
        }
    }

    public static final class Blocks {
        public static final ITag.INamedTag<Block> ABYSS_STRUCTURE = block("abyss_structure");
        public static final ITag.INamedTag<Block> ALTARS = block("altars");
        public static final ITag.INamedTag<Block> CHALKS = block("chalks");
        public static final ITag.INamedTag<Block> DEADWOOD = block("deadwood");
        public static final ITag.INamedTag<Block> FLORA = block("flora");
        public static final ITag.INamedTag<Block> MACHINES = block("machines");
        public static final ITag.INamedTag<Block> ORES = block("ores");
        public static final ITag.INamedTag<Block> RITUAL_BLOCKS = block("ritual_blocks");

        private Blocks() {
        }
    }
}
