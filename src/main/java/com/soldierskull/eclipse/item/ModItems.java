package com.soldierskull.eclipse.item;

import com.soldierskull.eclipse.entity.supernatural.ModSupernaturalEntities;
import com.soldierskull.eclipse.item.consumable.AbyssShardItem;
import com.soldierskull.eclipse.item.grimoire.EclipseGrimoireItem;
import com.soldierskull.eclipse.item.hunter.HunterBadgeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;

public class ModItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create((IForgeRegistry<Item>) ForgeRegistries.ITEMS, "eclipse");


    //drops de mobs

    public static final RegistryObject<Item> BAT_WING = ITEMS.register("bat_wing",
            () -> new Item(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> BLOOD_BOWL = ITEMS.register("blood_bowl",
            () -> new Item(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> SANGUINE_GLAND = ITEMS.register("sanguine_gland",
            () -> new Item(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> ECTOPLASMIC_DUST = ITEMS.register("ectoplasmic_dust",
            () -> new Item(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> SPECTRAL_SHROUD =ITEMS.register("spectral_shroud",
            () -> new Item(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> CORRUPTED_LEATHER = ITEMS.register("corrupted_leather",
            () -> new Item(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> CORRUPTED_BONE = ITEMS.register("corrupted_bone",
            () -> new Item(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> MAPINGUARI_TONGUE = ITEMS.register("mapinguari_tongue",
            () -> new Item(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> WENDIGO_HORN = ITEMS.register("wendigo_horn",
            () -> new Item(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> ABYSS_DUST = ITEMS.register("abyss_dust",
            () -> new Item(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> ABYSS_CORE = ITEMS.register("abyss_core",
            () -> new AbyssShardItem(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP).stacksTo(16), 20));
    public static final RegistryObject<Item> VAMPIRE_FANG = ITEMS.register("vampire_fang",
            () -> new Item(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> VAMPIRE_HEART = ITEMS.register("vampire_heart",
            () -> new Item(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP).stacksTo(1)));
    public static final RegistryObject<Item> WEREWOLF_FANG = ITEMS.register("werewolf_fang",
            () -> new Item(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> WEREWOLF_FUR = ITEMS.register("werewolf_fur",
            () -> new Item(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    /** Fígado de Lobisomem: comido cru dá +5 Afinidade Lupina; também é oferenda (ritual Liver Offering). */
    public static final RegistryObject<Item> WEREWOLF_LIVER = ITEMS.register("werewolf_liver",
            () -> new com.soldierskull.eclipse.item.consumable.WerewolfLiverItem(new Item.Properties()
                    .tab(ModItemGroup.ECLIPSE_GROUP).stacksTo(16)
                    .food(new net.minecraft.item.Food.Builder().nutrition(4).saturationMod(0.3F).meat().alwaysEat()
                            .effect(() -> new net.minecraft.potion.EffectInstance(net.minecraft.potion.Effects.HUNGER, 200, 0), 0.6F)
                            .build())));
    /** Medalhão da Presa Alfa: carregado no inventário, 1,5x de dano em lobisomens (ver CombatEvents). */
    public static final RegistryObject<Item> ALPHA_FANG = ITEMS.register("alpha_fang",
            () -> new com.soldierskull.eclipse.item.talisman.AlphaMedallionItem(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP).stacksTo(1)));


    //craftaveis
//caçador
    public static final RegistryObject<Item> SILVER_SWORD = ITEMS.register("silver_sword",
            () -> new com.soldierskull.eclipse.item.weapon.SilverSwordItem(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP).stacksTo(1)));

    public static final RegistryObject<Item> SILVER_DAGGER = ITEMS.register("silver_dagger",
            () -> new com.soldierskull.eclipse.item.weapon.SilverDaggerItem(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP).stacksTo(1)));

    /** Frasco de Sangue: sai de mobs vivos mortos por um jogador com um Frasco de Vidro na mao secundaria (BloodBottleEvents). */
    public static final RegistryObject<Item> BLOOD_BOTTLE = ITEMS.register("blood_bottle",
            () -> new Item(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP).stacksTo(16)));

    public static final RegistryObject<Item> HOLY_WATER = ITEMS.register("holy_water",
            () -> new com.soldierskull.eclipse.item.consumable.HolyWaterItem(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP).stacksTo(16)));

    public static final RegistryObject<Item> LUNAR_ESSENCE = ITEMS.register("lunar_essence",
            () -> new com.soldierskull.eclipse.item.consumable.LunarEssenceItem(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP).stacksTo(16)));
    //minério

    public static final RegistryObject<Item> RAW_SILVER = ITEMS.register("raw_silver",
            () -> new Item(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> SILVER_INGOT = ITEMS.register("silver_ingot",
            () -> new Item(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> PURE_SILVER_INGOT = ITEMS.register("pure_silver_ingot",
            () -> new Item(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));



    // Fase 14, lote 1 - spawn eggs dos mobs do Abismo (uteis pra testar antes do spawn natural estar afinado)
    public static final RegistryObject<Item> ABYSSAL_HAND_SPAWN_EGG = ITEMS.register("abyssal_hand_spawn_egg",
            () -> new ForgeSpawnEggItem(com.soldierskull.eclipse.entity.supernatural.ModSupernaturalEntities.ABYSSAL_HAND,
                    0x1a1a1a, 0x5c0000, new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> BLOOD_WORM_SPAWN_EGG = ITEMS.register("blood_worm_spawn_egg",
            () -> new ForgeSpawnEggItem(com.soldierskull.eclipse.entity.supernatural.ModSupernaturalEntities.BLOOD_WORM,
                    0x5c0000, 0x1a1a1a, new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> AETHER_PARASITE_SPAWN_EGG = ITEMS.register("aether_parasite_spawn_egg",
            () -> new ForgeSpawnEggItem(com.soldierskull.eclipse.entity.supernatural.ModSupernaturalEntities.AETHER_PARASITE,
                    0x2e2e6e, 0x9ad1ff, new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> ASH_GHOUL_SPAWN_EGG = ITEMS.register("ash_ghoul_spawn_egg",
            () -> new ForgeSpawnEggItem(com.soldierskull.eclipse.entity.supernatural.ModSupernaturalEntities.ASH_GHOUL,
                    0x4a4a4a, 0x8c7a6b, new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> VOID_OBSERVER_SPAWN_EGG = ITEMS.register("void_observer_spawn_egg",
            () -> new ForgeSpawnEggItem(com.soldierskull.eclipse.entity.supernatural.ModSupernaturalEntities.VOID_OBSERVER,
                    0x100010, 0x7a00ff, new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> EMBER_IMP_SPAWN_EGG = ITEMS.register("ember_imp_spawn_egg",
            () -> new ForgeSpawnEggItem(com.soldierskull.eclipse.entity.supernatural.ModSupernaturalEntities.EMBER_IMP,
                    0x330000, 0xff6600, new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

    // Fase 14, lote 2 - spawn eggs dos mobs do Overworld
    public static final RegistryObject<Item> DRY_BODY_SPAWN_EGG = ITEMS.register("dry_body_spawn_egg",
            () -> new ForgeSpawnEggItem(com.soldierskull.eclipse.entity.supernatural.ModSupernaturalEntities.DRY_BODY,
                    0xc9b48f, 0x5c4a35, new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> MIST_GHOULIN_SPAWN_EGG = ITEMS.register("mist_ghoulin_spawn_egg",
            () -> new ForgeSpawnEggItem(com.soldierskull.eclipse.entity.supernatural.ModSupernaturalEntities.MIST_GHOULIN,
                    0x9aa79a, 0x4a5a4a, new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> CORRUPTED_SACI_SPAWN_EGG = ITEMS.register("corrupted_saci_spawn_egg",
            () -> new ForgeSpawnEggItem(com.soldierskull.eclipse.entity.supernatural.ModSupernaturalEntities.CORRUPTED_SACI,
                    0x8b0000, 0x1a1a1a, new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> SULFUR_HOUND_SPAWN_EGG = ITEMS.register("sulfur_hound_spawn_egg",
            () -> new ForgeSpawnEggItem(com.soldierskull.eclipse.entity.supernatural.ModSupernaturalEntities.SULFUR_HOUND,
                    0x0d0d0d, 0xff2200, new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> HISPO_WEREWOLF_SPAWN_EGG = ITEMS.register("hispo_werewolf_spawn_egg",
            () -> new ForgeSpawnEggItem(com.soldierskull.eclipse.entity.supernatural.ModSupernaturalEntities.HISPO_WEREWOLF,
                    0x2b2b30, 0xb01818, new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> FOREST_SPECTER_SPAWN_EGG = ITEMS.register("forest_specter_spawn_egg",
            () -> new ForgeSpawnEggItem(com.soldierskull.eclipse.entity.supernatural.ModSupernaturalEntities.FOREST_SPECTER,
                    0xd8f0e0, 0x2d4d3a, new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> MAPINGUARI_SPAWN_EGG = ITEMS.register("mapinguari_spawn_egg",
            () -> new ForgeSpawnEggItem(com.soldierskull.eclipse.entity.supernatural.ModSupernaturalEntities.MAPINGUARI,
                    0x4a3520, 0xd94040, new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> WENDIGO_SPAWN_EGG = ITEMS.register("wendigo_spawn_egg",
            () -> new ForgeSpawnEggItem(com.soldierskull.eclipse.entity.supernatural.ModSupernaturalEntities.WENDIGO,
                    0xe8e8e8, 0x3a3a3a, new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> GHOST_SPAWN_EGG = ITEMS.register("ghost_spawn_egg",
            () -> new ForgeSpawnEggItem(ModSupernaturalEntities.GHOST, 0x333333, 0x708090,
                    new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

    // NPCs de estrutura (Fase 13)
    public static final RegistryObject<Item> HUNTER_NPC_SPAWN_EGG = ITEMS.register("hunter_npc_spawn_egg",
            () -> new ForgeSpawnEggItem(com.soldierskull.eclipse.entity.npc.ModNPCEntities.HUNTER_NPC,
                    0x5c4a35, 0x8a6d3f, new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> CULTIST_NPC_SPAWN_EGG = ITEMS.register("cultist_npc_spawn_egg",
            () -> new ForgeSpawnEggItem(com.soldierskull.eclipse.entity.npc.ModNPCEntities.CULTIST_NPC,
                    0x2a1a2a, 0x7a1a1a, new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

    // Brasilian Werewolf (boss), Vampiro comum e NPCs de Afinidade
    public static final RegistryObject<Item> BRASILIAN_WEREWOLF_SPAWN_EGG = ITEMS.register("brasilian_werewolf_spawn_egg",
            () -> new ForgeSpawnEggItem(ModSupernaturalEntities.BRASILIAN_WEREWOLF,
                    0x3a2a1c, 0xe0c060, new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> VAMPIRE_SPAWN_EGG = ITEMS.register("vampire_spawn_egg",
            () -> new ForgeSpawnEggItem(ModSupernaturalEntities.VAMPIRE,
                    0x1c1822, 0xa01020, new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> VAMPIRE_DUKE_NPC_SPAWN_EGG = ITEMS.register("vampire_duke_npc_spawn_egg",
            () -> new ForgeSpawnEggItem(com.soldierskull.eclipse.entity.npc.ModNPCEntities.VAMPIRE_DUKE_NPC,
                    0x781220, 0xcea840, new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> WEREWOLF_NPC_SPAWN_EGG = ITEMS.register("werewolf_npc_spawn_egg",
            () -> new ForgeSpawnEggItem(com.soldierskull.eclipse.entity.npc.ModNPCEntities.WEREWOLF_NPC,
                    0x68564a, 0xf5c428, new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

    //especial
    public static final RegistryObject<Item> ABYSS_SHARD = ITEMS.register("abyss_shard",
            () -> new AbyssShardItem(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP).stacksTo(16)));

    /** Munição Especial (Caçadores): concedido ao desbloquear a skill - ver HunterSkillEffects.MUNICAO_ESPECIAL. */
    public static final RegistryObject<Item> HUNTER_SPECIAL_BOW = ITEMS.register("hunter_special_bow",
            () -> new com.soldierskull.eclipse.item.weapon.HunterSpecialBow(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP).stacksTo(1).durability(5)));

    /** Bestiário do Caçador (habilidade Conhecimento dos Monstros): ver HunterBestiaryItem. */
    public static final RegistryObject<Item> HUNTER_BESTIARY = ITEMS.register("hunter_bestiary",
            () -> new com.soldierskull.eclipse.item.bestiary.HunterBestiaryItem(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

    /** Livro de Missões: registra missões em andamento e concluídas (ver QuestBookItem). */
    public static final RegistryObject<Item> QUEST_BOOK = ITEMS.register("quest_book",
            () -> new com.soldierskull.eclipse.item.book.QuestBookItem(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

    /** Livro de Rituais: explica todos os rituais (ver RitualBookItem). */
    public static final RegistryObject<Item> RITUAL_BOOK = ITEMS.register("ritual_book",
            () -> new com.soldierskull.eclipse.item.book.RitualBookItem(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

    /** Livro de Alquimia: ensina o Caldeirão e a Destilaria e lista as receitas (ver AlchemyBookItem). */
    public static final RegistryObject<Item> ALCHEMY_BOOK = ITEMS.register("alchemy_book",
            () -> new com.soldierskull.eclipse.item.book.AlchemyBookItem(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

    /** Munição da habilidade Munição Especial (Caçadores): ver HunterSpecialArrowItem. */
    public static final RegistryObject<Item> HUNTER_SPECIAL_ARROW = ITEMS.register("hunter_special_arrow",
            () -> new com.soldierskull.eclipse.item.weapon.HunterSpecialArrowItem(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

    /** Flecha de Chifre: munição superior (feita com Chifre de Wendigo), ver HunterSpecialArrowItem. */
    public static final RegistryObject<Item> HUNTER_HORN_ARROW = ITEMS.register("hunter_horn_arrow",
            () -> new com.soldierskull.eclipse.item.weapon.HunterSpecialArrowItem(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP), true));

    /** Corneta de Chifre de Wendigo (Caçadores): assusta hostis num raio de 14 blocos. */
    public static final RegistryObject<Item> WENDIGO_HORN_TRUMPET = ITEMS.register("wendigo_horn_trumpet",
            () -> new com.soldierskull.eclipse.item.hunter.WendigoHornTrumpetItem(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP).stacksTo(1).durability(24)));

    /** Soco Inglês de Presa: arma rápida que causa Sangramento. */
    public static final RegistryObject<Item> WEREWOLF_FANG_KNUCKLES = ITEMS.register("werewolf_fang_knuckles",
            () -> new com.soldierskull.eclipse.item.weapon.WerewolfFangKnucklesItem(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP).stacksTo(1).durability(220)));

    /** Capa de Vampiro: plana como Elytra com 1/3 da durabilidade (ver VampireCapeItem). */
    public static final RegistryObject<Item> VAMPIRE_CAPE = ITEMS.register("vampire_cape",
            () -> new com.soldierskull.eclipse.item.equipment.VampireCapeItem(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP).stacksTo(1)
                    .durability(com.soldierskull.eclipse.item.equipment.VampireCapeItem.DURABILITY)));

    /** Regeneração Sanguínea/Superior (Vampiro): cura ao beber, ver VampireBloodBottleItem. */
    public static final RegistryObject<Item> VAMPIRE_BLOOD_BOTTLE = ITEMS.register("vampire_blood_bottle",
            () -> new com.soldierskull.eclipse.item.consumable.VampireBloodBottleItem(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP).stacksTo(16)));

    /** Ritual do Eclipse (Cultistas): precisa estar na mão pra iniciar o evento - ver CultistSkillEffects.RITUAL_DO_ECLIPSE. */
    public static final RegistryObject<Item> ECLIPSE_ESSENCE = ITEMS.register("eclipse_essence",
            () -> new Item(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP).stacksTo(1)));

    // ---- Fase 10: itens dos Caçadores (arma de Treinamento com Prata + consumível de Preparação Alquímica) ----


    /** Cultistas (Fase 10): capacete que aumenta o máximo de Corrupção em 15 enquanto equipado - ver CultistMaskHandler. */
    public static final RegistryObject<Item> CULTIST_MASK = ITEMS.register("cultist_mask",
            () -> new com.soldierskull.eclipse.item.cultist.CultistMaskItem(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP).stacksTo(1)));

    // ---- Fase 10: resto da lista de itens (seção 24 do documento original) ----
    // Materiais do Abismo em cadeia de raridade (Dust -> Crystal -> Core),
    // cada um restaurando mais Energia Abissal/Corrupção que o anterior.
    // Dust é só material de crafting (não tem uso direto); Crystal/Core
    // reaproveitam AbyssShardItem com quantidade maior.

    // ABYSS_CRYSTAL saiu daqui - agora é um bloco (ver ModBlocks), sem a
    // função de restaurar corrupção (removida por instrução sua). A
    // versão de item dele (BlockItem) vem automaticamente do registro do
    // bloco, não precisa de entrada separada aqui.

    // Materiais do Eclipse - cadeia similar (Fragment -> Crystal -> Relic),
    // alimentando a economia da Essência do Eclipse (Ritual do Eclipse,
    // Fase 8). Relic é o topo da cadeia - registrado como material puro,
    // sem uso definido ainda (aguardando um sistema que o consuma, ex.
    // Fase 13 - altares/estruturas).
    public static final RegistryObject<Item> ECLIPSE_FRAGMENT = ITEMS.register("eclipse_fragment",
            () -> new Item(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> ECLIPSE_CRYSTAL = ITEMS.register("eclipse_crystal",
            () -> new Item(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> ECLIPSE_RELIC = ITEMS.register("eclipse_relic",
            () -> new Item(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP).stacksTo(1)));

    /** Lobisomem (Fase 10): versão "de bolso" da Fúria Lunar, mais fraca e utilizável a qualquer hora - ver LunarEssenceItem. */


    /** Caçadores (Fase 10): versão craftável/consumível da Armadilha de Caçador, sem exigir a skill - ver HunterTrapItem. */
    public static final RegistryObject<Item> HUNTER_TRAP = ITEMS.register("hunter_trap",
            () -> new com.soldierskull.eclipse.item.hunter.HunterTrapItem(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP).stacksTo(8)));

    // ---- Materiais SEM função de jogo ainda (registrados só pra existir no
    // jogo, aguardando outras fases): Fang/Heart/Fur dependem de mobs
    // sobrenaturais que ainda não existem (Fase 14); Tome/Journal/Idol
    // dependem do sistema de livros/lore de quest (Fase 11/12); Cultist
    // Mark e Abyssal Relic não têm mecânica concreta definida no
    // documento. NÃO inventei receita, drop nem efeito pra nenhum destes -
    // isso fica pra quando a fase correspondente existir.

    // grimório do eclipse, livro guia para os jogadores
    public static final RegistryObject<Item> ECLIPSE_GRIMOIRE = ITEMS.register("eclipse_grimoire",
            () -> new EclipseGrimoireItem(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));

     /** Antes era um item sem função; agora abre uma mochila de 7 slots restrita a item de caçador - ver HunterBadgeItem. */
    public static final RegistryObject<Item> HUNTER_BADGE = ITEMS.register("hunter_badge",
            () -> new HunterBadgeItem(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP).stacksTo(1)));
    // BUGFIX: Vampire Tome, Werewolf Tome, Hunter Journal e Forbidden Tome
    // foram removidos - os 4 faziam exatamente a mesma coisa (entregar/
    // aceitar quest, listar rituais), cada um restrito a uma raca/faccao
    // fixa. Unificados no ECLIPSE_GRIMOIRE (ver EclipseGrimoireItem), que
    // le a raca/faccao ATUAL do jogador em vez de depender do item fisico.
    public static final RegistryObject<Item> CULTIST_MARK = ITEMS.register("cultist_mark",
            () -> new Item(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP)));
    public static final RegistryObject<Item> CULTIST_IDOL = ITEMS.register("cultist_idol",
            () -> new Item(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP).stacksTo(1)));
    public static final RegistryObject<Item> ABYSSAL_RELIC = ITEMS.register("abyssal_relic",
            () -> new Item(new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP).stacksTo(1)));

    // ===================== Equipamento dos minerios do Eclipse =====================
    // Ferramentas e armaduras: <material>_sword/_pickaxe/_axe/_shovel/_hoe/_helmet/_chestplate/_leggings/_boots
    // (materiais em item/equipment/EclipseMaterial). Para um novo material: nova constante la +
    // texturas/modelos/receitas/traducoes copiados de um material existente.
    public static final java.util.Map<com.soldierskull.eclipse.item.equipment.EclipseMaterial,
            java.util.Map<String, RegistryObject<Item>>> GEAR =
            new java.util.EnumMap<>(com.soldierskull.eclipse.item.equipment.EclipseMaterial.class);

    // Elixires
    public static final RegistryObject<Item> EMBER_ELIXIR = elixir("ember_elixir", com.soldierskull.eclipse.item.consumable.EclipseElixirItem.Type.EMBER);
    public static final RegistryObject<Item> AETHER_ELIXIR = elixir("aether_elixir", com.soldierskull.eclipse.item.consumable.EclipseElixirItem.Type.AETHER);
    public static final RegistryObject<Item> FLORIUM_ELIXIR = elixir("florium_elixir", com.soldierskull.eclipse.item.consumable.EclipseElixirItem.Type.FLORIUM);
    public static final RegistryObject<Item> SPECTER_ELIXIR = elixir("specter_elixir", com.soldierskull.eclipse.item.consumable.EclipseElixirItem.Type.SPECTER);
    public static final RegistryObject<Item> LUNAR_ELIXIR = elixir("lunar_elixir", com.soldierskull.eclipse.item.consumable.EclipseElixirItem.Type.LUNAR);
    public static final RegistryObject<Item> ABYSS_ELIXIR = elixir("abyss_elixir", com.soldierskull.eclipse.item.consumable.EclipseElixirItem.Type.ABYSS);

    // Talismas
    public static final RegistryObject<Item> EMBER_TALISMAN = talisman("ember_talisman", com.soldierskull.eclipse.item.talisman.EclipseTalismanItem.Type.EMBER, 64);
    public static final RegistryObject<Item> AETHER_TALISMAN = talisman("aether_talisman", com.soldierskull.eclipse.item.talisman.EclipseTalismanItem.Type.AETHER, 48);
    public static final RegistryObject<Item> SPECTER_TALISMAN = talisman("specter_talisman", com.soldierskull.eclipse.item.talisman.EclipseTalismanItem.Type.SPECTER, 32);
    public static final RegistryObject<Item> BLOOD_TALISMAN = talisman("blood_talisman", com.soldierskull.eclipse.item.talisman.EclipseTalismanItem.Type.BLOOD, 24);
    public static final RegistryObject<Item> LUNAR_TALISMAN = talisman("lunar_talisman", com.soldierskull.eclipse.item.talisman.EclipseTalismanItem.Type.LUNAR, 32);

    private static RegistryObject<Item> elixir(String name, com.soldierskull.eclipse.item.consumable.EclipseElixirItem.Type type) {
        return ITEMS.register(name, () -> new com.soldierskull.eclipse.item.consumable.EclipseElixirItem(type,
                new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP).stacksTo(16)));
    }

    private static RegistryObject<Item> talisman(String name, com.soldierskull.eclipse.item.talisman.EclipseTalismanItem.Type type, int durability) {
        return ITEMS.register(name, () -> new com.soldierskull.eclipse.item.talisman.EclipseTalismanItem(type,
                new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP).durability(durability)));
    }

    private static Item.Properties gearProps(com.soldierskull.eclipse.item.equipment.EclipseMaterial material) {
        Item.Properties properties = new Item.Properties().tab(ModItemGroup.ECLIPSE_GROUP);
        return material.isFireResistant() ? properties.fireResistant() : properties;
    }

    static {
        for (com.soldierskull.eclipse.item.equipment.EclipseMaterial m : com.soldierskull.eclipse.item.equipment.EclipseMaterial.values()) {
            java.util.Map<String, RegistryObject<Item>> set = new java.util.LinkedHashMap<>();
            String k = m.getKey();
            if (!m.isArmorOnly()) set.put("sword", ITEMS.register(k + "_sword", () -> new com.soldierskull.eclipse.item.equipment.EclipseSwordItem(m, gearProps(m))));
            if (!m.isArmorOnly()) set.put("pickaxe", ITEMS.register(k + "_pickaxe", () -> new com.soldierskull.eclipse.item.equipment.EclipsePickaxeItem(m, gearProps(m))));
            if (!m.isArmorOnly()) set.put("axe", ITEMS.register(k + "_axe", () -> new com.soldierskull.eclipse.item.equipment.EclipseAxeItem(m, gearProps(m))));
            if (!m.isArmorOnly()) set.put("shovel", ITEMS.register(k + "_shovel", () -> new com.soldierskull.eclipse.item.equipment.EclipseShovelItem(m, gearProps(m))));
            if (!m.isArmorOnly()) set.put("hoe", ITEMS.register(k + "_hoe", () -> new com.soldierskull.eclipse.item.equipment.EclipseHoeItem(m, gearProps(m))));
            set.put("helmet", ITEMS.register(k + "_helmet", () -> new com.soldierskull.eclipse.item.equipment.EclipseArmorItem(m, net.minecraft.inventory.EquipmentSlotType.HEAD, gearProps(m))));
            set.put("chestplate", ITEMS.register(k + "_chestplate", () -> new com.soldierskull.eclipse.item.equipment.EclipseArmorItem(m, net.minecraft.inventory.EquipmentSlotType.CHEST, gearProps(m))));
            set.put("leggings", ITEMS.register(k + "_leggings", () -> new com.soldierskull.eclipse.item.equipment.EclipseArmorItem(m, net.minecraft.inventory.EquipmentSlotType.LEGS, gearProps(m))));
            set.put("boots", ITEMS.register(k + "_boots", () -> new com.soldierskull.eclipse.item.equipment.EclipseArmorItem(m, net.minecraft.inventory.EquipmentSlotType.FEET, gearProps(m))));
            GEAR.put(m, set);
        }
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
