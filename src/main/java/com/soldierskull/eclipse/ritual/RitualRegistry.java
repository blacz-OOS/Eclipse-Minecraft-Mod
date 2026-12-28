package com.soldierskull.eclipse.ritual;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.annotation.Nullable;

import com.soldierskull.eclipse.block.ModBlocks;
import com.soldierskull.eclipse.event.eclipse.EclipseBalance;
import com.soldierskull.eclipse.item.ModItems;
import com.soldierskull.eclipse.player.faction.FactionProgression;
import com.soldierskull.eclipse.player.faction.FactionType;
import com.soldierskull.eclipse.player.race.RaceType;
import com.soldierskull.eclipse.ritual.effect.AddCorruptionEffect;
import com.soldierskull.eclipse.ritual.effect.AddFactionXpEffect;
import com.soldierskull.eclipse.player.stats.AffinityType;
import com.soldierskull.eclipse.ritual.effect.AddAffinityEffect;
import com.soldierskull.eclipse.ritual.effect.AddRacialXpEffect;
import com.soldierskull.eclipse.ritual.effect.RenounceCultEffect;
import com.soldierskull.eclipse.ritual.effect.AddRitualPowerEffect;
import com.soldierskull.eclipse.ritual.effect.ConsumeCorruptionEffect;
import com.soldierskull.eclipse.ritual.effect.ConsumeTamedWolvesEffect;
import com.soldierskull.eclipse.ritual.effect.GiveItemEffect;
import com.soldierskull.eclipse.ritual.effect.TriggerEclipseEffect;
import com.soldierskull.eclipse.ritual.requirement.AffinityRequirement;
import com.soldierskull.eclipse.ritual.requirement.FactionLevelRequirement;
import com.soldierskull.eclipse.ritual.requirement.FactionRequirement;
import com.soldierskull.eclipse.ritual.requirement.NightRequirement;
import com.soldierskull.eclipse.ritual.requirement.RaceRequirement;
import com.soldierskull.eclipse.ritual.requirement.TamedWolvesNearbyRequirement;

import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ResourceLocation;

/**
 * Registro estático dos rituais do Eclipse (Etapa 4 da ordem de
 * implementação, adiantada aqui só com o par de teste do Bloco F -
 * {@code channel_power} e {@code abyss_crystal_charging} - pra validar
 * o motor antes do {@code AltarBlock}/{@code AltarTileEntity} existirem).
 *
 * Cada {@link Ritual} é uma definição compartilhada - não confundir com
 * {@link RitualContext}, que é a execução real num altar específico.
 */
public final class RitualRegistry {

    private static final Map<ResourceLocation, Ritual> RITUALS = new LinkedHashMap<>();

    public static final ResourceLocation CHANNEL_POWER_ID = new ResourceLocation("eclipse", "channel_power");
    public static final ResourceLocation ABYSS_CRYSTAL_CHARGING_ID = new ResourceLocation("eclipse", "abyss_crystal_charging");
    public static final ResourceLocation ECLIPSE_RITUAL_ID = new ResourceLocation("eclipse", "eclipse_ritual");
    public static final ResourceLocation CULTIST_INITIATION_ID = new ResourceLocation("eclipse", "cultist_initiation");

    // --- Leva 2: rituais de Cultista/Abissais ---
    public static final ResourceLocation CULTIST_WOLF_SACRIFICE_ID = new ResourceLocation("eclipse", "cultist_wolf_sacrifice");
    public static final ResourceLocation CULTIST_BONE_OFFERING_ID = new ResourceLocation("eclipse", "cultist_bone_offering");
    public static final ResourceLocation CULTIST_LEATHER_BINDING_ID = new ResourceLocation("eclipse", "cultist_leather_binding");
    public static final ResourceLocation CULTIST_MARK_RENEWAL_ID = new ResourceLocation("eclipse", "cultist_mark_renewal");
    public static final ResourceLocation CULTIST_IDOL_CONSECRATION_ID = new ResourceLocation("eclipse", "cultist_idol_consecration");
    public static final ResourceLocation CULTIST_ESSENCE_DISTILLATION_ID = new ResourceLocation("eclipse", "cultist_essence_distillation");
    public static final ResourceLocation CULTIST_FRAGMENT_FUSION_ID = new ResourceLocation("eclipse", "cultist_fragment_fusion");
    public static final ResourceLocation CULTIST_CRYSTAL_ASCENSION_ID = new ResourceLocation("eclipse", "cultist_crystal_ascension");
    public static final ResourceLocation CULTIST_BLOOD_COVENANT_ID = new ResourceLocation("eclipse", "cultist_blood_covenant");

    // --- Rituais de raça (Altar de Sangue / Altar da Lua) - ligados às missões de Vampiros e Lobisomens ---
    public static final ResourceLocation WEREWOLF_LIVER_OFFERING_ID = new ResourceLocation("eclipse", "werewolf_liver_offering");
    public static final ResourceLocation VAMPIRE_HEART_OFFERING_ID = new ResourceLocation("eclipse", "vampire_heart_offering");
    public static final ResourceLocation CULTIST_RENOUNCE_ID = new ResourceLocation("eclipse", "cultist_renounce");
    public static final ResourceLocation VAMPIRE_BLOOD_OFFERING_ID = new ResourceLocation("eclipse", "vampire_blood_offering");
    public static final ResourceLocation VAMPIRE_BLOOD_COMMUNION_ID = new ResourceLocation("eclipse", "vampire_blood_communion");
    public static final ResourceLocation WEREWOLF_MOON_OFFERING_ID = new ResourceLocation("eclipse", "werewolf_moon_offering");
    public static final ResourceLocation WEREWOLF_PACK_HOWL_ID = new ResourceLocation("eclipse", "werewolf_pack_howl");
    // --- Rituais avançados (marco de Afinidade 35) ---
    public static final ResourceLocation VAMPIRE_ANCESTRAL_FEAST_ID = new ResourceLocation("eclipse", "vampire_ancestral_feast");
    public static final ResourceLocation WEREWOLF_FULL_MOON_HUNT_ID = new ResourceLocation("eclipse", "werewolf_full_moon_hunt");

    // Rituais gerais extras (Altar comum)
    public static final ResourceLocation PURIFICATION_ID = new ResourceLocation("eclipse", "purification");
    public static final ResourceLocation HEALING_ID = new ResourceLocation("eclipse", "healing");
    public static final ResourceLocation SANCTUARY_ID = new ResourceLocation("eclipse", "sanctuary");
    public static final ResourceLocation CLEAR_SKIES_ID = new ResourceLocation("eclipse", "clear_skies");
    public static final ResourceLocation ANCHORING_ID = new ResourceLocation("eclipse", "anchoring");
    public static final ResourceLocation NIGHT_SIGHT_ID = new ResourceLocation("eclipse", "night_sight");
    public static final ResourceLocation RESTORATION_ID = new ResourceLocation("eclipse", "restoration");

    /**
     * Balanceamento do Channel Power (unico ritual que cria Ritual Power do zero). Antes: 50 de
     * Corruption -> +25 de power (2:1, e exigia a barra base INTEIRA, que e 50). Agora 1:1 com
     * limiar menor. Para voltar ao antigo: 50 e 25.
     */
    public static final int CHANNEL_POWER_CORRUPTION_COST = 25;
    public static final int CHANNEL_POWER_GAIN = 25;

    private RitualRegistry() {
    }

    public static void bootstrap() {
        register(buildChannelPower());
        register(buildAbyssCrystalCharging());
        register(buildEclipseRitual());
        register(buildCultistInitiation());
        register(buildWolfSacrifice());
        register(buildBoneOffering());
        register(buildLeatherBinding());
        register(buildMarkRenewal());
        register(buildIdolConsecration());
        register(buildEssenceDistillation());
        register(buildFragmentFusion());
        register(buildCrystalAscension());
        register(buildBloodCovenant());
        register(buildVampireBloodOffering());
        register(buildVampireBloodCommunion());
        register(buildWerewolfMoonOffering());
        register(buildWerewolfPackHowl());
        register(buildCultistRenounce());
        register(buildWerewolfLiverOffering());
        register(buildVampireHeartOffering());
        register(buildVampireAncestralFeast());
        register(buildWerewolfFullMoonHunt());
        register(buildPurification());
        register(buildHealing());
        register(buildSanctuary());
        register(buildClearSkies());
        register(buildAnchoring());
        register(buildNightSight());
        register(buildRestoration());
    }

    private static Ritual register(Ritual ritual) {
        RITUALS.put(ritual.getId(), ritual);
        return ritual;
    }

    @Nullable
    public static Ritual get(ResourceLocation id) {
        return RITUALS.get(id);
    }

    public static Map<ResourceLocation, Ritual> getAll() {
        return Collections.unmodifiableMap(RITUALS);
    }

    /**
     * Ritual 0 (Bloco F) - bootstrap de Ritual Power. Sem ingrediente,
     * sem custo de power (senão seria "preciso de power pra conseguir
     * power" - decisão confirmada). Converte Corruption do
     * jogador em Ritual Power do altar (ver CHANNEL_POWER_*).
     */
    private static Ritual buildChannelPower() {
        return Ritual.builder(CHANNEL_POWER_ID, "Channel Power", RitualCategory.GENERAL)
                .circleSize(RitualCircleSize.SMALL)
                .durationTicks(100) // 5s
                .ritualPowerCost(0)
                .requiresInitiatorNearby(true)
                .effect(new ConsumeCorruptionEffect(CHANNEL_POWER_CORRUPTION_COST))
                .effect(new AddRitualPowerEffect(CHANNEL_POWER_GAIN))
                .build();
    }

    /**
     * Ritual 1 (Bloco F) - primeiro ritual "de item" de verdade.
     * Reaproveita Abyss Crystal, Abyss Dust e Charged Abyss Crystal já
     * registrados em {@link ModBlocks}/{@link ModItems} - nenhum item
     * novo precisou ser criado pra este ritual. O Charged Abyss Crystal
     * entregue nasce com NBT {@code Charges: 3} (Bloco F/#49).
     */
    private static Ritual buildAbyssCrystalCharging() {
        return Ritual.builder(ABYSS_CRYSTAL_CHARGING_ID, "Abyss Crystal Charging", RitualCategory.GENERAL)
                .circleSize(RitualCircleSize.SMALL)
                .durationTicks(100) // 5s
                .ritualPowerCost(10)
                .primaryIngredient(RitualIngredient.of(Ingredient.of(ModBlocks.ABYSS_CRYSTAL_ITEM.get()), 1))
                .offering(RitualIngredient.of(Ingredient.of(ModItems.ABYSS_DUST.get()), 2))
                .requirement(new NightRequirement())
                .effect(new GiveItemEffect(RitualRegistry::createChargedAbyssCrystal))
                .build();
    }

    private static ItemStack createChargedAbyssCrystal() {
        ItemStack stack = new ItemStack(ModBlocks.CHARGED_ABYSS_CRYSTAL_ITEM.get());
        CompoundNBT tag = stack.getOrCreateTag();
        tag.putInt("Charges", 3);
        return stack;
    }

    /**
     * Ritual exclusivo prioritário do Abyss Altar (Bloco D/#31) - dispara
     * o evento Eclipse manualmente. O círculo não é verificado por
     * chalk/anel aqui - é a flag {@code linked} do multibloco
     * (ver {@code AbyssAltarCoreTileEntity#isCircleValid}), então
     * {@link RitualCircleSize#LARGE} serve só de documentação/futuro
     * reaproveitamento, não afeta a validação neste altar.
     *
     * TRAVADO a Cultista de nível máximo (decisão confirmada: nenhum
     * ritual transforma raça, e só um Cultista no rank máximo pode
     * acessar o poder mais extremo do Abyss Altar).
     */
    private static Ritual buildEclipseRitual() {
        return Ritual.builder(ECLIPSE_RITUAL_ID, "Eclipse Ritual", RitualCategory.ECLIPSE)
                .circleSize(RitualCircleSize.LARGE)
                .durationTicks(600) // 30s - ritual climático, não instantâneo
                .ritualPowerCost(500)
                .primaryIngredient(RitualIngredient.of(Ingredient.of(ModItems.ABYSS_SHARD.get()), 3))
                .offering(RitualIngredient.of(Ingredient.of(ModItems.ABYSS_DUST.get()), 4))
                .requirement(new NightRequirement())
                .requirement(new FactionRequirement(FactionType.CULTISTS))
                .requirement(new FactionLevelRequirement(FactionProgression.MAX_FACTION_LEVEL))
                .requiresInitiatorNearby(true)
                .effect(new TriggerEclipseEffect(EclipseBalance.DEFAULT_DURATION_TICKS)) // 15 min (duração real vem do EclipseBalance)
                .build();
    }

    /**
     * Progressão de facção (Bloco E) - NÃO transforma raça (decisão
     * confirmada: só o gatilho automático do TransformationManager faz
     * isso). É um ritual de "treino"/avanço repetível pra Cultistas já
     * existentes subirem de nível rumo ao máximo, que por sua vez é
     * exigido pelo Eclipse Ritual acima.
     */
    private static Ritual buildCultistInitiation() {
        return Ritual.builder(CULTIST_INITIATION_ID, "Cultist Initiation", RitualCategory.CULTIST)
                .circleSize(RitualCircleSize.MEDIUM)
                .durationTicks(200) // 10s
                .ritualPowerCost(100)
                .primaryIngredient(RitualIngredient.of(Ingredient.of(ModItems.ABYSS_SHARD.get()), 1))
                .offering(RitualIngredient.of(Ingredient.of(ModItems.ABYSS_DUST.get()), 2))
                .requirement(new NightRequirement())
                .requirement(new FactionRequirement(FactionType.CULTISTS))
                .effect(new AddFactionXpEffect(50))
                .build();
    }

    // =====================================================================
    // LEVA 2 - rituais de Cultista/Abissais. Todos no Abyss Altar (categorias
    // CULTIST/ABYSSAL/ENDGAME). Regra usada: rituais "de entrada" (oferendas
    // e artesanato) ficam abertos a qualquer um; os que dão XP de facção ou
    // itens de progressão exigem ser Cultista.
    // =====================================================================

    /**
     * Exemplo 1 do design: 5 lobos domesticados sacrificados dentro do
     * círculo viram uma Cultist Mark ("por enquanto" - a recompensa pode
     * mudar depois). Sem ingrediente de item: o "ingrediente" são os
     * lobos vivos (TamedWolvesNearbyRequirement + ConsumeTamedWolvesEffect).
     * Círculo SMALL (7x7) - o menor que o motor tem; o pedido original
     * era 5x5, que não existe em RitualCircleSize.
     */
    private static Ritual buildWolfSacrifice() {
        return Ritual.builder(CULTIST_WOLF_SACRIFICE_ID, "Wolf Sacrifice", RitualCategory.CULTIST)
                .circleSize(RitualCircleSize.SMALL)
                .durationTicks(200) // 10s
                .ritualPowerCost(40)
                .requirement(new TamedWolvesNearbyRequirement(5))
                .requiresInitiatorNearby(true)
                .effect(new ConsumeTamedWolvesEffect(5))
                .effect(new GiveItemEffect(() -> new ItemStack(ModItems.CULTIST_MARK.get())))
                .build();
    }

    /** Oferenda de ossos ao Abismo: recarrega Corruption. Aberto a qualquer um. */
    private static Ritual buildBoneOffering() {
        return Ritual.builder(CULTIST_BONE_OFFERING_ID, "Bone Offering", RitualCategory.CULTIST)
                .circleSize(RitualCircleSize.SMALL)
                .durationTicks(100) // 5s
                .ritualPowerCost(0) // recarrega Corruption; nao pode custar o recurso que ajuda a gerar
                .offering(RitualIngredient.of(Ingredient.of(ModItems.CORRUPTED_BONE.get()), 3))
                .requiresInitiatorNearby(true)
                .effect(new AddCorruptionEffect(30))
                .build();
    }

    /** Couro corrompido + pó do Abismo viram um Ídolo Cultista (alternativa ritual ao crafting). Aberto, só à noite. */
    private static Ritual buildLeatherBinding() {
        return Ritual.builder(CULTIST_LEATHER_BINDING_ID, "Leather Binding", RitualCategory.CULTIST)
                .circleSize(RitualCircleSize.SMALL)
                .durationTicks(120) // 6s
                .ritualPowerCost(25)
                .primaryIngredient(RitualIngredient.of(Ingredient.of(ModItems.CORRUPTED_LEATHER.get()), 2))
                .offering(RitualIngredient.of(Ingredient.of(ModItems.ABYSS_DUST.get()), 3))
                .requirement(new NightRequirement())
                .requiresInitiatorNearby(true)
                .effect(new GiveItemEffect(() -> new ItemStack(ModItems.CULTIST_IDOL.get())))
                .build();
    }

    /**
     * Renovação da Marca: gasta uma Cultist Mark (que o Wolf Sacrifice
     * produz) em troca de XP de facção. Repetível. Só Cultistas.
     */
    private static Ritual buildMarkRenewal() {
        return Ritual.builder(CULTIST_MARK_RENEWAL_ID, "Mark Renewal", RitualCategory.CULTIST)
                .circleSize(RitualCircleSize.MEDIUM)
                .durationTicks(160) // 8s
                .ritualPowerCost(40)
                .primaryIngredient(RitualIngredient.of(Ingredient.of(ModItems.CULTIST_MARK.get()), 1))
                .offering(RitualIngredient.of(Ingredient.of(ModItems.ABYSS_DUST.get()), 2))
                .requirement(new FactionRequirement(FactionType.CULTISTS))
                .requiresInitiatorNearby(true)
                .effect(new AddFactionXpEffect(40))
                .build();
    }

    /** Consagração do Ídolo: Ídolo + Núcleo do Abismo viram uma Relíquia Abissal. Cultistas, à noite. */
    private static Ritual buildIdolConsecration() {
        return Ritual.builder(CULTIST_IDOL_CONSECRATION_ID, "Idol Consecration", RitualCategory.ABYSSAL)
                .circleSize(RitualCircleSize.MEDIUM)
                .durationTicks(200) // 10s
                .ritualPowerCost(120)
                .primaryIngredient(RitualIngredient.of(Ingredient.of(ModItems.CULTIST_IDOL.get()), 1))
                .offering(RitualIngredient.of(Ingredient.of(ModItems.ABYSS_CORE.get()), 1))
                .requirement(new NightRequirement())
                .requirement(new FactionRequirement(FactionType.CULTISTS))
                .requiresInitiatorNearby(true)
                .effect(new GiveItemEffect(() -> new ItemStack(ModItems.ABYSSAL_RELIC.get())))
                .build();
    }

    /** Destilação de Essência do Eclipse em Ritual Power puro. Custo 0 (dá poder, como o channel_power). Só à noite. */
    private static Ritual buildEssenceDistillation() {
        return Ritual.builder(CULTIST_ESSENCE_DISTILLATION_ID, "Essence Distillation", RitualCategory.ABYSSAL)
                .circleSize(RitualCircleSize.MEDIUM)
                .durationTicks(160) // 8s
                .ritualPowerCost(0)
                .primaryIngredient(RitualIngredient.of(Ingredient.of(ModItems.ECLIPSE_ESSENCE.get()), 2))
                .offering(RitualIngredient.of(Ingredient.of(ModItems.ABYSS_DUST.get()), 4))
                .requirement(new NightRequirement())
                .requiresInitiatorNearby(true)
                .effect(new AddRitualPowerEffect(150))
                .build();
    }

    /** Fusão de 3 Fragmentos do Eclipse num Cristal do Eclipse. Só Cultistas, à noite. */
    private static Ritual buildFragmentFusion() {
        return Ritual.builder(CULTIST_FRAGMENT_FUSION_ID, "Fragment Fusion", RitualCategory.ABYSSAL)
                .circleSize(RitualCircleSize.MEDIUM)
                .durationTicks(200) // 10s
                .ritualPowerCost(80)
                .primaryIngredient(RitualIngredient.of(Ingredient.of(ModItems.ECLIPSE_FRAGMENT.get()), 3))
                .offering(RitualIngredient.of(Ingredient.of(ModItems.ABYSS_SHARD.get()), 2))
                .requirement(new NightRequirement())
                .requirement(new FactionRequirement(FactionType.CULTISTS))
                .requiresInitiatorNearby(true)
                .effect(new GiveItemEffect(() -> new ItemStack(ModItems.ECLIPSE_CRYSTAL.get())))
                .build();
    }

    /**
     * Ascensão do Cristal: topo da linha de artesanato ritual. Cristal do
     * Eclipse + Relíquia Abissal + 2 Núcleos viram uma Relíquia do Eclipse.
     * Cultista nível 8+ (o Eclipse Ritual continua exigindo o nível máximo).
     */
    private static Ritual buildCrystalAscension() {
        return Ritual.builder(CULTIST_CRYSTAL_ASCENSION_ID, "Crystal Ascension", RitualCategory.ENDGAME)
                .circleSize(RitualCircleSize.LARGE)
                .durationTicks(400) // 20s
                .ritualPowerCost(250)
                .primaryIngredient(RitualIngredient.of(Ingredient.of(ModItems.ECLIPSE_CRYSTAL.get()), 1))
                .offering(RitualIngredient.of(Ingredient.of(ModItems.ABYSSAL_RELIC.get()), 1))
                .offering(RitualIngredient.of(Ingredient.of(ModItems.ABYSS_CORE.get()), 2))
                .requirement(new NightRequirement())
                .requirement(new FactionRequirement(FactionType.CULTISTS))
                .requirement(new FactionLevelRequirement(8))
                .requiresInitiatorNearby(true)
                .effect(new GiveItemEffect(() -> new ItemStack(ModItems.ECLIPSE_RELIC.get())))
                .build();
    }

    /** Pacto de Sangue: ossos, couro e uma tigela de sangue em troca de Corruption e XP de facção. Só Cultistas, à noite. */
    private static Ritual buildBloodCovenant() {
        return Ritual.builder(CULTIST_BLOOD_COVENANT_ID, "Blood Covenant", RitualCategory.CULTIST)
                .circleSize(RitualCircleSize.MEDIUM)
                .durationTicks(200) // 10s
                .ritualPowerCost(30)
                .offering(RitualIngredient.of(Ingredient.of(ModItems.CORRUPTED_BONE.get()), 2))
                .offering(RitualIngredient.of(Ingredient.of(ModItems.CORRUPTED_LEATHER.get()), 2))
                .offering(RitualIngredient.of(Ingredient.of(ModItems.BLOOD_BOWL.get()), 1))
                .requirement(new NightRequirement())
                .requirement(new FactionRequirement(FactionType.CULTISTS))
                .requiresInitiatorNearby(true)
                .effect(new AddCorruptionEffect(50)) // enche a barra base
                .effect(new AddFactionXpEffect(150))
                .build();
    }

    // =====================================================================
    // RITUAIS DE RAÇA. As "oferendas" (Blood Offering / Moon Offering) são
    // abertas a qualquer um (humanos com afinidade as usam nas primeiras
    // missões, ritual power 0); os de "comunhão/uivo" exigem a raça e custam
    // 25 de Ritual Power (= 1 Channel Power). Todos só à noite.
    // =====================================================================

    /** Oferenda de Sangue (Altar de Sangue): Tigela de Sangue + 2 Olhos de Aranha viram uma Garrafa de Sangue de Vampiro. Aberto a todos. */
    private static Ritual buildVampireBloodOffering() {
        return Ritual.builder(VAMPIRE_BLOOD_OFFERING_ID, "Blood Offering", RitualCategory.BLOOD)
                .circleSize(RitualCircleSize.SMALL)
                .durationTicks(100) // 5s
                .ritualPowerCost(0)
                .offering(RitualIngredient.of(Ingredient.of(ModItems.BLOOD_BOWL.get()), 1))
                .offering(RitualIngredient.of(Ingredient.of(Items.SPIDER_EYE), 2))
                .requirement(new NightRequirement())
                .requiresInitiatorNearby(true)
                .effect(new GiveItemEffect(() -> new ItemStack(ModItems.VAMPIRE_BLOOD_BOTTLE.get())))
                .build();
    }

    /** Comunhão de Sangue (Altar de Sangue): 2 Presas + Garrafa de Sangue + 2 Glândulas em troca de XP racial. Só Vampiros. */
    private static Ritual buildVampireBloodCommunion() {
        return Ritual.builder(VAMPIRE_BLOOD_COMMUNION_ID, "Blood Communion", RitualCategory.VAMPIRE)
                .circleSize(RitualCircleSize.MEDIUM)
                .durationTicks(160) // 8s
                .ritualPowerCost(25)
                .primaryIngredient(RitualIngredient.of(Ingredient.of(ModItems.VAMPIRE_FANG.get()), 2))
                .offering(RitualIngredient.of(Ingredient.of(ModItems.VAMPIRE_BLOOD_BOTTLE.get()), 1))
                .offering(RitualIngredient.of(Ingredient.of(ModItems.SANGUINE_GLAND.get()), 2))
                .requirement(new NightRequirement())
                .requirement(new RaceRequirement(RaceType.VAMPIRE))
                .requiresInitiatorNearby(true)
                .effect(new AddRacialXpEffect(40))
                .build();
    }

    /** Oferenda à Lua (Altar da Lua): 3 Ossos + 2 Couros viram uma Essência Lunar. Aberto a todos. */
    private static Ritual buildWerewolfMoonOffering() {
        return Ritual.builder(WEREWOLF_MOON_OFFERING_ID, "Moon Offering", RitualCategory.LUNAR)
                .circleSize(RitualCircleSize.SMALL)
                .durationTicks(100) // 5s
                .ritualPowerCost(0)
                .offering(RitualIngredient.of(Ingredient.of(Items.BONE), 3))
                .offering(RitualIngredient.of(Ingredient.of(Items.LEATHER), 2))
                .requirement(new NightRequirement())
                .requiresInitiatorNearby(true)
                .effect(new GiveItemEffect(() -> new ItemStack(ModItems.LUNAR_ESSENCE.get())))
                .build();
    }

    /** Uivo da Matilha (Altar da Lua): Essência Lunar + 2 Lingotes Lunares + 4 Ossos em troca de XP racial. Só Lobisomens. */
    private static Ritual buildWerewolfPackHowl() {
        return Ritual.builder(WEREWOLF_PACK_HOWL_ID, "Pack Howl", RitualCategory.WEREWOLF)
                .circleSize(RitualCircleSize.MEDIUM)
                .durationTicks(160) // 8s
                .ritualPowerCost(25)
                .primaryIngredient(RitualIngredient.of(Ingredient.of(ModItems.LUNAR_ESSENCE.get()), 1))
                .offering(RitualIngredient.of(Ingredient.of(com.soldierskull.eclipse.block.ModOres.LUNAR.ingot.get()), 2))
                .offering(RitualIngredient.of(Ingredient.of(Items.BONE), 4))
                .requirement(new NightRequirement())
                .requirement(new RaceRequirement(RaceType.WEREWOLF))
                .requiresInitiatorNearby(true)
                .effect(new AddRacialXpEffect(40))
                .build();
    }

    /**
     * Renúncia ao Culto (GENERAL - qualquer altar): jogar 1 Prata Pura perto do altar e iniciar.
     * Sem círculo, sem Ritual Power, sem hora marcada. Só Cultistas. O iniciador deixa de ser
     * Cultista e perde todos os ganhos ligados ao culto (ver {@link RenounceCultEffect}).
     */
    private static Ritual buildCultistRenounce() {
        return Ritual.builder(CULTIST_RENOUNCE_ID, "Renounce the Cult", RitualCategory.GENERAL)
                .circleSize(RitualCircleSize.SMALL) // so define o raio (3 blocos) em que a Prata Pura e procurada
                .noCircle(true)
                .durationTicks(60) // 3s
                .ritualPowerCost(0)
                .offering(RitualIngredient.of(Ingredient.of(ModItems.PURE_SILVER_INGOT.get()), 1))
                .requirement(new FactionRequirement(FactionType.CULTISTS))
                .requiresInitiatorNearby(true)
                .effect(new RenounceCultEffect())
                .build();
    }

    /** Oferenda de Fígado (Altar da Lua): 1 Fígado de Lobisomem em troca de +5 de Afinidade Lupina. Qualquer um pode fazer. */
    private static Ritual buildWerewolfLiverOffering() {
        return Ritual.builder(WEREWOLF_LIVER_OFFERING_ID, "Liver Offering", RitualCategory.WEREWOLF)
                .circleSize(RitualCircleSize.SMALL)
                .durationTicks(100) // 5s
                .ritualPowerCost(0)
                .offering(RitualIngredient.of(Ingredient.of(ModItems.WEREWOLF_LIVER.get()), 1))
                .requiresInitiatorNearby(true)
                .effect(new AddAffinityEffect(AffinityType.LUPINE, 5))
                .build();
    }

    /** Oferenda de Coração (Altar de Sangue): 1 Coração de Vampiro em troca de +5 de Afinidade Vampírica. Qualquer um pode fazer. */
    private static Ritual buildVampireHeartOffering() {
        return Ritual.builder(VAMPIRE_HEART_OFFERING_ID, "Heart Offering", RitualCategory.VAMPIRE)
                .circleSize(RitualCircleSize.SMALL)
                .durationTicks(100) // 5s
                .ritualPowerCost(0)
                .offering(RitualIngredient.of(Ingredient.of(ModItems.VAMPIRE_HEART.get()), 1))
                .requiresInitiatorNearby(true)
                .effect(new AddAffinityEffect(AffinityType.VAMPIRIC, 5))
                .build();
    }

    // =====================================================================
    // RITUAIS AVANÇADOS (marco de Afinidade 35) - um por raça, espelhados:
    // mesmo círculo, mesmo custo de Poder, mesma recompensa. Só à noite, só da raça.
    // =====================================================================

    /** Banquete Ancestral (Altar de Sangue): Coração + Garrafas + Glândulas em troca de 120 de XP racial. Vampiros com Afinidade Vampírica 35+. */
    private static Ritual buildVampireAncestralFeast() {
        return Ritual.builder(VAMPIRE_ANCESTRAL_FEAST_ID, "Ancestral Feast", RitualCategory.VAMPIRE)
                .circleSize(RitualCircleSize.MEDIUM)
                .cumulativeRings(true) // ritual maior: exige o anel branco (7x7) E o roxo (11x11)
                .durationTicks(200) // 10s
                .ritualPowerCost(60)
                .primaryIngredient(RitualIngredient.of(Ingredient.of(ModItems.VAMPIRE_HEART.get()), 1))
                .offering(RitualIngredient.of(Ingredient.of(ModItems.VAMPIRE_BLOOD_BOTTLE.get()), 2))
                .offering(RitualIngredient.of(Ingredient.of(ModItems.SANGUINE_GLAND.get()), 3))
                .requirement(new NightRequirement())
                .requirement(new RaceRequirement(RaceType.VAMPIRE))
                .requirement(new AffinityRequirement(AffinityType.VAMPIRIC, 35))
                .requiresInitiatorNearby(true)
                .effect(new AddRacialXpEffect(120))
                .build();
    }

    /** Caçada da Lua Cheia (Altar da Lua): Essência Lunar + Presas + Lingotes em troca de 120 de XP racial. Lobisomens com Afinidade Lupina 35+. */
    private static Ritual buildWerewolfFullMoonHunt() {
        return Ritual.builder(WEREWOLF_FULL_MOON_HUNT_ID, "Full Moon Hunt", RitualCategory.WEREWOLF)
                .circleSize(RitualCircleSize.MEDIUM)
                .cumulativeRings(true) // ritual maior: anel de pedra 7x7 E 11x11
                .durationTicks(200) // 10s
                .ritualPowerCost(60)
                .primaryIngredient(RitualIngredient.of(Ingredient.of(ModItems.LUNAR_ESSENCE.get()), 1))
                .offering(RitualIngredient.of(Ingredient.of(ModItems.WEREWOLF_FANG.get()), 2))
                .offering(RitualIngredient.of(Ingredient.of(com.soldierskull.eclipse.block.ModOres.LUNAR.ingot.get()), 3))
                .requirement(new NightRequirement())
                .requirement(new RaceRequirement(RaceType.WEREWOLF))
                .requirement(new AffinityRequirement(AffinityType.LUPINE, 35))
                .requiresInitiatorNearby(true)
                .effect(new AddRacialXpEffect(120))
                .build();
    }

    // ---------------------------------------------------------------------------------------------
    // Rituais gerais extras: qualquer um faz, no Altar comum, em circulo 7x7. Utilidades do dia a dia.
    // ---------------------------------------------------------------------------------------------

    /** Purificacao: 1 Agua Benta remove 25 de Corrupcao do iniciador. */
    private static Ritual buildPurification() {
        return Ritual.builder(PURIFICATION_ID, "Purification", RitualCategory.GENERAL)
                .circleSize(RitualCircleSize.SMALL)
                .durationTicks(100)
                .ritualPowerCost(15)
                .primaryIngredient(RitualIngredient.of(Ingredient.of(ModItems.HOLY_WATER.get()), 1))
                .requiresInitiatorNearby(true)
                .effect(new ConsumeCorruptionEffect(25))
                .build();
    }

    /** Cura Ritual: Maca Dourada restaura toda a vida e remove efeitos nocivos. */
    private static Ritual buildHealing() {
        return Ritual.builder(HEALING_ID, "Healing Rite", RitualCategory.GENERAL)
                .circleSize(RitualCircleSize.SMALL)
                .durationTicks(100)
                .ritualPowerCost(30)
                .primaryIngredient(RitualIngredient.of(Ingredient.of(net.minecraft.item.Items.GOLDEN_APPLE), 1))
                .requiresInitiatorNearby(true)
                .effect(new com.soldierskull.eclipse.ritual.effect.HealInitiatorEffect())
                .build();
    }

    /** Bencao do Santuario: Resistencia, Regeneracao e Absorcao por 5 min para quem esta a 8 blocos do altar. */
    private static Ritual buildSanctuary() {
        return Ritual.builder(SANCTUARY_ID, "Sanctuary Blessing", RitualCategory.GENERAL)
                .circleSize(RitualCircleSize.SMALL)
                .durationTicks(100)
                .ritualPowerCost(40)
                .primaryIngredient(RitualIngredient.of(Ingredient.of(ModItems.SILVER_INGOT.get()), 1))
                .offering(RitualIngredient.of(Ingredient.of(ModItems.HOLY_WATER.get()), 1))
                .requiresInitiatorNearby(true)
                .effect(new com.soldierskull.eclipse.ritual.effect.BlessingEffect(8, 6000,
                        new com.soldierskull.eclipse.ritual.effect.BlessingEffect.Spec(net.minecraft.potion.Effects.DAMAGE_RESISTANCE, 0),
                        new com.soldierskull.eclipse.ritual.effect.BlessingEffect.Spec(net.minecraft.potion.Effects.REGENERATION, 0),
                        new com.soldierskull.eclipse.ritual.effect.BlessingEffect.Spec(net.minecraft.potion.Effects.ABSORPTION, 1)))
                .build();
    }

    /** Ceu Limpo: Pena + 2 Lapis afastam chuva e tempestade. */
    private static Ritual buildClearSkies() {
        return Ritual.builder(CLEAR_SKIES_ID, "Clear Skies", RitualCategory.GENERAL)
                .circleSize(RitualCircleSize.SMALL)
                .durationTicks(60)
                .ritualPowerCost(20)
                .primaryIngredient(RitualIngredient.of(Ingredient.of(net.minecraft.item.Items.FEATHER), 1))
                .offering(RitualIngredient.of(Ingredient.of(net.minecraft.item.Items.LAPIS_LAZULI), 2))
                .effect(new com.soldierskull.eclipse.ritual.effect.ClearWeatherEffect())
                .build();
    }

    /** Ancoragem: Perola do Ender + Prata definem o renascimento no altar. */
    private static Ritual buildAnchoring() {
        return Ritual.builder(ANCHORING_ID, "Anchoring", RitualCategory.GENERAL)
                .circleSize(RitualCircleSize.SMALL)
                .durationTicks(100)
                .ritualPowerCost(30)
                .primaryIngredient(RitualIngredient.of(Ingredient.of(net.minecraft.item.Items.ENDER_PEARL), 1))
                .offering(RitualIngredient.of(Ingredient.of(ModItems.SILVER_INGOT.get()), 1))
                .requiresInitiatorNearby(true)
                .effect(new com.soldierskull.eclipse.ritual.effect.SetRespawnEffect())
                .build();
    }

    /** Olhos da Noite: Cenoura Dourada concede Visao Noturna por 10 min. */
    private static Ritual buildNightSight() {
        return Ritual.builder(NIGHT_SIGHT_ID, "Night Sight", RitualCategory.GENERAL)
                .circleSize(RitualCircleSize.SMALL)
                .durationTicks(60)
                .ritualPowerCost(10)
                .primaryIngredient(RitualIngredient.of(Ingredient.of(net.minecraft.item.Items.GOLDEN_CARROT), 1))
                .requiresInitiatorNearby(true)
                .effect(new com.soldierskull.eclipse.ritual.effect.BlessingEffect(0, 12000,
                        new com.soldierskull.eclipse.ritual.effect.BlessingEffect.Spec(net.minecraft.potion.Effects.NIGHT_VISION, 0)))
                .build();
    }

    /** Restauracao: Garrafa de Experiencia + 4 Lapis reparam por completo o item da mao principal. */
    private static Ritual buildRestoration() {
        return Ritual.builder(RESTORATION_ID, "Restoration", RitualCategory.GENERAL)
                .circleSize(RitualCircleSize.SMALL)
                .durationTicks(100)
                .ritualPowerCost(40)
                .primaryIngredient(RitualIngredient.of(Ingredient.of(net.minecraft.item.Items.EXPERIENCE_BOTTLE), 1))
                .offering(RitualIngredient.of(Ingredient.of(net.minecraft.item.Items.LAPIS_LAZULI), 4))
                .requiresInitiatorNearby(true)
                .effect(new com.soldierskull.eclipse.ritual.effect.RepairHeldItemEffect())
                .build();
    }
}
