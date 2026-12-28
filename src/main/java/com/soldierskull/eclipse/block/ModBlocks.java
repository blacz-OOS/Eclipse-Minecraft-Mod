package com.soldierskull.eclipse.block;

import java.util.EnumSet;

import com.soldierskull.eclipse.item.ModItemGroup;
import com.soldierskull.eclipse.ritual.RitualCategory;
import com.soldierskull.eclipse.ritual.RitualRing;
import com.soldierskull.eclipse.ritual.altar.AbyssAltarCoreBlock;
import com.soldierskull.eclipse.ritual.altar.AltarBlock;
import com.soldierskull.eclipse.ritual.altar.BloodAltarBlock;
import com.soldierskull.eclipse.ritual.altar.MoonAltarBlock;
import com.soldierskull.eclipse.world.tree.DeadwoodTree;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.block.SaplingBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraftforge.common.ToolType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** Registro de todos os blocos do mod Eclipse. */
public class ModBlocks {

    public static final DeferredRegister<Block> BLOCKS;
    public static final DeferredRegister<Item> ITEMS;

    public static final RegistryObject<Block> DEADWOOD_LOG;
    public static final RegistryObject<Item> DEADWOOD_LOG_ITEM;
    public static final RegistryObject<Block> DEADWOOD_PLANKS;
    public static final RegistryObject<Item> DEADWOOD_PLANKS_ITEM;
    public static final RegistryObject<Block> ABYSS_CRYSTAL;
    public static final RegistryObject<Item> ABYSS_CRYSTAL_ITEM;
    public static final RegistryObject<Block> CHARGED_ABYSS_CRYSTAL;
    public static final RegistryObject<Item> CHARGED_ABYSS_CRYSTAL_ITEM;

    // Altares e blocos relacionados a rituais.
    public static final RegistryObject<Block> GHOST_CAP;
    public static final RegistryObject<Item> GHOST_CAP_ITEM;
    public static final RegistryObject<Block> SOUL_BLOSSOM;
    public static final RegistryObject<Item> SOUL_BLOSSOM_ITEM;
    public static final RegistryObject<Block> MURK_REED;
    public static final RegistryObject<Item> MURK_REED_ITEM;
    public static final RegistryObject<Block> CRYSTAL_THISTLE;
    public static final RegistryObject<Item> CRYSTAL_THISTLE_ITEM;
    public static final RegistryObject<Block> ECLIPSE_DISTILLERY;
    public static final RegistryObject<Item> ECLIPSE_DISTILLERY_ITEM;
    public static final RegistryObject<Block> ECLIPSE_CAULDRON;
    public static final RegistryObject<Item> ECLIPSE_CAULDRON_ITEM;
    public static final RegistryObject<Block> ALTAR;
    public static final RegistryObject<Item> ALTAR_ITEM;
    public static final RegistryObject<Block> RITUAL_CHALK;
    public static final RegistryObject<Item> RITUAL_CHALK_ITEM;
    public static final RegistryObject<Block> BLOOD_CHALK;
    public static final RegistryObject<Item> BLOOD_CHALK_ITEM;
    public static final RegistryObject<Block> LUNAR_CHALK;
    public static final RegistryObject<Item> LUNAR_CHALK_ITEM;
    public static final RegistryObject<Block> BLOOD_ALTAR;
    public static final RegistryObject<Item> BLOOD_ALTAR_ITEM;
    public static final RegistryObject<Block> MOON_ALTAR;
    public static final RegistryObject<Item> MOON_ALTAR_ITEM;
    public static final RegistryObject<Block> MOON_ALTAR_STONE;
    public static final RegistryObject<Item> MOON_ALTAR_STONE_ITEM;
    public static final RegistryObject<Block> ABYSS_ALTAR_CORE;
    public static final RegistryObject<Item> ABYSS_ALTAR_CORE_ITEM;

    // Caixão do Vampiro: bloco, item e TileEntity são registrados separadamente.
    public static final RegistryObject<Block> COFFIN;
    public static final RegistryObject<Item> COFFIN_ITEM;

    public static final RegistryObject<Block> ABYSSAL_PILLAR;
    public static final RegistryObject<Item> ABYSSAL_PILLAR_ITEM;
    public static final RegistryObject<Block> ABYSSAL_RUNE;
    public static final RegistryObject<Item> ABYSSAL_RUNE_ITEM;
    public static final RegistryObject<Block> ABYSSAL_RUIN_FOUNDATION;
    public static final RegistryObject<Item> ABYSSAL_RUIN_FOUNDATION_ITEM;
    public static final RegistryObject<Block> TRAP;
    public static final RegistryObject<Block> ABYSSAL_RIFT;
    public static final RegistryObject<Block> DEADWOOD_SAPLING;
    public static final RegistryObject<Item> DEADWOOD_SAPLING_ITEM;
    public static final RegistryObject<Block> DEATH_GRASS_BLOCK;
    public static final RegistryObject<Item> DEATH_GRASS_BLOCK_ITEM;

    public ModBlocks() {
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
        ITEMS.register(eventBus);
    }

    static {
        BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, "eclipse");
        ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "eclipse");

        DEADWOOD_LOG = BLOCKS.register("deadwood_log", () -> new RotatedPillarBlock(
                AbstractBlock.Properties.of(Material.WOOD)
                        .strength(1.8F)
                        .sound(SoundType.WOOD)
                        .harvestTool(ToolType.AXE)));
        DEADWOOD_LOG_ITEM = ITEMS.register("deadwood_log", () -> new BlockItem(
                DEADWOOD_LOG.get(), new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

        DEADWOOD_PLANKS = BLOCKS.register("deadwood_planks", () -> new Block(
                AbstractBlock.Properties.of(Material.WOOD)
                        .strength(1.8F)
                        .sound(SoundType.WOOD)
                        .harvestTool(ToolType.AXE)));
        DEADWOOD_PLANKS_ITEM = ITEMS.register("deadwood_planks", () -> new BlockItem(
                DEADWOOD_PLANKS.get(), new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

        DEATH_GRASS_BLOCK = BLOCKS.register("death_grass_block", () -> new Block(
                AbstractBlock.Properties.of(Material.DIRT)
                        .strength(0.6F)
                        .sound(SoundType.GRASS)
                        .harvestTool(ToolType.SHOVEL)));
        DEATH_GRASS_BLOCK_ITEM = ITEMS.register("death_grass_block", () -> new BlockItem(
                DEATH_GRASS_BLOCK.get(), new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

        DEADWOOD_SAPLING = BLOCKS.register("deadwood_sapling", () -> new SaplingBlock(
                new DeadwoodTree(), AbstractBlock.Properties.of(Material.PLANT)
                        .noCollission()
                        .randomTicks()
                        .instabreak()
                        .sound(SoundType.GRASS)));
        DEADWOOD_SAPLING_ITEM = ITEMS.register("deadwood_sapling", () -> new BlockItem(
                DEADWOOD_SAPLING.get(), new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

        // Cristal do Abismo: sem restaurar corrupção.
        ABYSS_CRYSTAL = BLOCKS.register("abyss_crystal", () -> new AbyssCrystalBlock(
                AbstractBlock.Properties.of(Material.STONE)
                        .strength(1.5F)
                        .sound(SoundType.GLASS)
                        .noOcclusion()));
        ABYSS_CRYSTAL_ITEM = ITEMS.register("abyss_crystal", () -> new BlockItem(
                ABYSS_CRYSTAL.get(), new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

        // Cristal do Abismo carregado: luminosidade 12/15.
        CHARGED_ABYSS_CRYSTAL = BLOCKS.register("charged_abyss_crystal", () -> new AbyssCrystalBlock(
                AbstractBlock.Properties.of(Material.STONE)
                        .strength(1.5F)
                        .sound(SoundType.GLASS)
                        .noOcclusion()
                        .lightLevel(state -> 12)));
        CHARGED_ABYSS_CRYSTAL_ITEM = ITEMS.register("charged_abyss_crystal", () -> new BlockItem(
                CHARGED_ABYSS_CRYSTAL.get(), new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

        // Altar comum.
        ALTAR = BLOCKS.register("altar", () -> new AltarBlock(
                AbstractBlock.Properties.of(Material.STONE)
                        .strength(3.0F)
                        .sound(SoundType.STONE)
                        .harvestTool(ToolType.PICKAXE)
                        .noOcclusion()));
        ALTAR_ITEM = ITEMS.register("altar", () -> new BlockItem(
                ALTAR.get(), new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

        // Giz ritualístico para rituais gerais e de caçadores.
        RITUAL_CHALK = BLOCKS.register("ritual_chalk", () -> new RitualChalkBlock(
                AbstractBlock.Properties.of(Material.STONE)
                        .strength(0.5F)
                        .sound(SoundType.STONE)
                        .noOcclusion()
                        .noCollission(),
                EnumSet.of(RitualCategory.GENERAL, RitualCategory.HUNTER), RitualRing.Tone.WHITE));
        RITUAL_CHALK_ITEM = ITEMS.register("ritual_chalk", () -> new BlockItem(
                RITUAL_CHALK.get(), new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

        // Giz de sangue para rituais de sangue e vampiros.
        BLOOD_CHALK = BLOCKS.register("blood_chalk", () -> new RitualChalkBlock(
                AbstractBlock.Properties.of(Material.STONE)
                        .strength(0.5F)
                        .sound(SoundType.STONE)
                        .noOcclusion()
                        .noCollission(),
                EnumSet.of(RitualCategory.BLOOD, RitualCategory.VAMPIRE), RitualRing.Tone.RED));
        BLOOD_CHALK_ITEM = ITEMS.register("blood_chalk", () -> new BlockItem(
                BLOOD_CHALK.get(), new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

        // Giz lunar (roxo): anel do meio dos círculos cumulativos e rituais lunares/abissais.
        LUNAR_CHALK = BLOCKS.register("lunar_chalk", () -> new RitualChalkBlock(
                AbstractBlock.Properties.of(Material.STONE)
                        .strength(0.5F)
                        .sound(SoundType.STONE)
                        .noOcclusion()
                        .noCollission(),
                EnumSet.of(RitualCategory.GENERAL, RitualCategory.LUNAR, RitualCategory.WEREWOLF, RitualCategory.ABYSSAL,
                        RitualCategory.CULTIST, RitualCategory.ECLIPSE, RitualCategory.ENDGAME), RitualRing.Tone.PURPLE));
        LUNAR_CHALK_ITEM = ITEMS.register("lunar_chalk", () -> new BlockItem(
                LUNAR_CHALK.get(), new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

        // Altar de sangue.
        BLOOD_ALTAR = BLOCKS.register("blood_altar", () -> new BloodAltarBlock(
                AbstractBlock.Properties.of(Material.STONE)
                        .strength(3.0F)
                        .sound(SoundType.STONE)
                        .harvestTool(ToolType.PICKAXE)
                        .noOcclusion()));
        BLOOD_ALTAR_ITEM = ITEMS.register("blood_altar", () -> new BlockItem(
                BLOOD_ALTAR.get(), new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

        // Altar lunar.
        MOON_ALTAR = BLOCKS.register("moon_altar", () -> new MoonAltarBlock(
                AbstractBlock.Properties.of(Material.STONE)
                        .strength(3.0F)
                        .sound(SoundType.STONE)
                        .harvestTool(ToolType.PICKAXE)
                        .noOcclusion()
                        .lightLevel(state -> 6)));
        MOON_ALTAR_ITEM = ITEMS.register("moon_altar", () -> new BlockItem(
                MOON_ALTAR.get(), new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

        // Pedra do anel do Moon Altar.
        MOON_ALTAR_STONE = BLOCKS.register("moon_altar_stone", () -> new Block(
                AbstractBlock.Properties.of(Material.STONE)
                        .strength(2.0F)
                        .sound(SoundType.STONE)
                        .harvestTool(ToolType.PICKAXE)
                        .noOcclusion()));
        MOON_ALTAR_STONE_ITEM = ITEMS.register("moon_altar_stone", () -> new BlockItem(
                MOON_ALTAR_STONE.get(), new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

        // Núcleo do Altar do Abismo.
        ABYSS_ALTAR_CORE = BLOCKS.register("abyss_altar_core", () -> new AbyssAltarCoreBlock(
                AbstractBlock.Properties.of(Material.STONE)
                        .strength(5.0F)
                        .sound(SoundType.STONE)
                        .harvestTool(ToolType.PICKAXE)
                        .noOcclusion()
                        .lightLevel(state -> 8)));
        ABYSS_ALTAR_CORE_ITEM = ITEMS.register("abyss_altar_core", () -> new BlockItem(
                ABYSS_ALTAR_CORE.get(), new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

        // Caixão do Vampiro: o TileEntity é registrado em ModTileEntities.
        COFFIN = BLOCKS.register("coffin", () -> new CoffinBlock(
                AbstractBlock.Properties.of(Material.WOOD)
                        .strength(2.5F)
                        .sound(SoundType.WOOD)
                        .noOcclusion()));
        COFFIN_ITEM = ITEMS.register("coffin", () -> new net.minecraft.item.BedItem(
                COFFIN.get(), new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP).stacksTo(1)));

        ABYSSAL_PILLAR = BLOCKS.register("abyssal_pillar", () -> new RotatedPillarBlock(
                AbstractBlock.Properties.of(Material.STONE)
                        .strength(4.0F)
                        .sound(SoundType.STONE)
                        .harvestTool(ToolType.PICKAXE)));
        ABYSSAL_PILLAR_ITEM = ITEMS.register("abyssal_pillar", () -> new BlockItem(
                ABYSSAL_PILLAR.get(), new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

        ABYSSAL_RUNE = BLOCKS.register("abyssal_rune", () -> new LowProfileBlock(
                AbstractBlock.Properties.of(Material.STONE)
                        .strength(3.0F)
                        .sound(SoundType.STONE)
                        .harvestTool(ToolType.PICKAXE)
                        .lightLevel(state -> 4), 4.0D));
        ABYSSAL_RUNE_ITEM = ITEMS.register("abyssal_rune", () -> new BlockItem(
                ABYSSAL_RUNE.get(), new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

        ABYSSAL_RUIN_FOUNDATION = BLOCKS.register("abyssal_ruin_foundation", () -> new LowProfileBlock(
                AbstractBlock.Properties.of(Material.STONE)
                        .strength(4.0F)
                        .sound(SoundType.STONE)
                        .harvestTool(ToolType.PICKAXE), 16.0D));
        ABYSSAL_RUIN_FOUNDATION_ITEM = ITEMS.register("abyssal_ruin_foundation", () -> new BlockItem(
                ABYSSAL_RUIN_FOUNDATION.get(), new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

        // Caldeirao do Eclipse (alquimia): receitas em data/eclipse/cauldron.
        ECLIPSE_CAULDRON = BLOCKS.register("eclipse_cauldron", () -> new com.soldierskull.eclipse.alchemy.EclipseCauldronBlock(
                AbstractBlock.Properties.of(Material.METAL)
                        .strength(2.0F)
                        .sound(SoundType.METAL)
                        .harvestTool(ToolType.PICKAXE)
                        .noOcclusion()));
        ECLIPSE_CAULDRON_ITEM = ITEMS.register("eclipse_cauldron", () -> new BlockItem(
                ECLIPSE_CAULDRON.get(), new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

        // Destilaria do Eclipse (alquimia): receitas em data/eclipse/distillery.
        ECLIPSE_DISTILLERY = BLOCKS.register("eclipse_distillery", () -> new com.soldierskull.eclipse.alchemy.EclipseDistilleryBlock(
                AbstractBlock.Properties.of(Material.METAL)
                        .strength(2.5F)
                        .sound(SoundType.METAL)
                        .harvestTool(ToolType.PICKAXE)
                        .lightLevel(state -> state.getValue(com.soldierskull.eclipse.alchemy.EclipseDistilleryBlock.LIT) ? 10 : 0)
                        .noOcclusion()));
        ECLIPSE_DISTILLERY_ITEM = ITEMS.register("eclipse_distillery", () -> new BlockItem(
                ECLIPSE_DISTILLERY.get(), new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

        // Flora do Abismo: plantas cross com chao especifico (ver AbyssFloraBlock / ModFeatures).
        GHOST_CAP = BLOCKS.register("ghost_cap", () -> new com.soldierskull.eclipse.block.AbyssFloraBlock(
                AbstractBlock.Properties.of(Material.PLANT).noCollission().instabreak().sound(SoundType.GRASS)
                        .lightLevel(s -> 5),
                s -> s.is(DEATH_GRASS_BLOCK.get()) || s.is(net.minecraft.block.Blocks.DIRT)
                        || s.is(net.minecraft.block.Blocks.COARSE_DIRT) || s.is(net.minecraft.block.Blocks.GRASS_BLOCK)
                        || s.is(net.minecraft.block.Blocks.PODZOL) || s.is(net.minecraft.block.Blocks.STONE)));
        GHOST_CAP_ITEM = ITEMS.register("ghost_cap", () -> new BlockItem(
                GHOST_CAP.get(), new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
        SOUL_BLOSSOM = BLOCKS.register("soul_blossom", () -> new com.soldierskull.eclipse.block.AbyssFloraBlock(
                AbstractBlock.Properties.of(Material.PLANT).noCollission().instabreak().sound(SoundType.GRASS)
                        .lightLevel(s -> 7),
                s -> s.is(net.minecraft.block.Blocks.SOUL_SAND) || s.is(net.minecraft.block.Blocks.SOUL_SOIL)));
        SOUL_BLOSSOM_ITEM = ITEMS.register("soul_blossom", () -> new BlockItem(
                SOUL_BLOSSOM.get(), new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
        MURK_REED = BLOCKS.register("murk_reed", () -> new com.soldierskull.eclipse.block.AbyssFloraBlock(
                AbstractBlock.Properties.of(Material.PLANT).noCollission().instabreak().sound(SoundType.GRASS),
                s -> s.is(net.minecraft.block.Blocks.DIRT) || s.is(net.minecraft.block.Blocks.COARSE_DIRT)
                        || s.is(net.minecraft.block.Blocks.GRASS_BLOCK) || s.is(net.minecraft.block.Blocks.CLAY)
                        || s.is(net.minecraft.block.Blocks.SAND) || s.is(DEATH_GRASS_BLOCK.get())));
        MURK_REED_ITEM = ITEMS.register("murk_reed", () -> new BlockItem(
                MURK_REED.get(), new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
        CRYSTAL_THISTLE = BLOCKS.register("crystal_thistle", () -> new com.soldierskull.eclipse.block.AbyssFloraBlock(
                AbstractBlock.Properties.of(Material.PLANT).noCollission().instabreak().sound(SoundType.GLASS)
                        .lightLevel(s -> 4),
                s -> s.is(net.minecraft.block.Blocks.STONE) || s.is(net.minecraft.block.Blocks.GRAVEL)
                        || s.is(net.minecraft.block.Blocks.COBBLESTONE) || s.is(net.minecraft.block.Blocks.ANDESITE)
                        || s.is(net.minecraft.block.Blocks.DIORITE) || s.is(net.minecraft.block.Blocks.GRANITE)));
        CRYSTAL_THISTLE_ITEM = ITEMS.register("crystal_thistle", () -> new BlockItem(
                CRYSTAL_THISTLE.get(), new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

        // Armadilha do caçador: colocada/removida via código, sem BlockItem.
        TRAP = BLOCKS.register("trap", () -> new TrapBlock(
                AbstractBlock.Properties.of(Material.METAL)
                        .strength(1.0F)
                        .sound(SoundType.METAL)
                        .noOcclusion()
                        .harvestTool(ToolType.PICKAXE)));

        // Fenda do Abismo: atravessável, indestrutível e sem item próprio.
        ABYSSAL_RIFT = BLOCKS.register("abyssal_rift", () -> new AbyssalRiftBlock(
                AbstractBlock.Properties.of(Material.PORTAL)
                        .noCollission()
                        .noOcclusion()
                        .strength(-1.0F, 3600000.0F)
                        .noDrops()
                        .lightLevel(state -> 11)
                        .sound(SoundType.GLASS)));
    }
}
