package com.soldierskull.eclipse.ritual;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.annotation.Nullable;

import com.soldierskull.eclipse.block.ModBlocks;
import com.soldierskull.eclipse.faction.FactionProgression;
import com.soldierskull.eclipse.faction.FactionType;
import com.soldierskull.eclipse.item.ModItems;
import com.soldierskull.eclipse.ritual.effect.AddCorruptionEffect;
import com.soldierskull.eclipse.ritual.effect.AddFactionXpEffect;
import com.soldierskull.eclipse.ritual.effect.AddRitualPowerEffect;
import com.soldierskull.eclipse.ritual.effect.ConsumeCorruptionEffect;
import com.soldierskull.eclipse.ritual.effect.ConsumeTamedWolvesEffect;
import com.soldierskull.eclipse.ritual.effect.GiveItemEffect;
import com.soldierskull.eclipse.ritual.effect.TriggerEclipseEffect;
import com.soldierskull.eclipse.ritual.requirement.FactionLevelRequirement;
import com.soldierskull.eclipse.ritual.requirement.FactionRequirement;
import com.soldierskull.eclipse.ritual.requirement.NightRequirement;
import com.soldierskull.eclipse.ritual.requirement.TamedWolvesNearbyRequirement;
import com.soldierskull.eclipse.skills.EclipseBalance;

import net.minecraft.item.ItemStack;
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
    public static final ResourceLocation CULTIST_BLOOD_LIBATION_ID = new ResourceLocation("eclipse", "cultist_blood_libation");
    public static final ResourceLocation CULTIST_LEATHER_BINDING_ID = new ResourceLocation("eclipse", "cultist_leather_binding");
    public static final ResourceLocation CULTIST_MARK_RENEWAL_ID = new ResourceLocation("eclipse", "cultist_mark_renewal");
    public static final ResourceLocation CULTIST_IDOL_CONSECRATION_ID = new ResourceLocation("eclipse", "cultist_idol_consecration");
    public static final ResourceLocation CULTIST_ESSENCE_DISTILLATION_ID = new ResourceLocation("eclipse", "cultist_essence_distillation");
    public static final ResourceLocation CULTIST_FRAGMENT_FUSION_ID = new ResourceLocation("eclipse", "cultist_fragment_fusion");
    public static final ResourceLocation CULTIST_CRYSTAL_ASCENSION_ID = new ResourceLocation("eclipse", "cultist_crystal_ascension");
    public static final ResourceLocation CULTIST_BLOOD_COVENANT_ID = new ResourceLocation("eclipse", "cultist_blood_covenant");

    private RitualRegistry() {
    }

    public static void bootstrap() {
        register(buildChannelPower());
        register(buildAbyssCrystalCharging());
        register(buildEclipseRitual());
        register(buildCultistInitiation());
        register(buildWolfSacrifice());
        register(buildBoneOffering());
        register(buildBloodLibation());
        register(buildLeatherBinding());
        register(buildMarkRenewal());
        register(buildIdolConsecration());
        register(buildEssenceDistillation());
        register(buildFragmentFusion());
        register(buildCrystalAscension());
        register(buildBloodCovenant());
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
     * power" - decisão confirmada). Converte 50 Corruption do
     * jogador em +25 Ritual Power do altar (2:1, com perda).
     */
    private static Ritual buildChannelPower() {
        return Ritual.builder(CHANNEL_POWER_ID, "Channel Power", RitualCategory.GENERAL)
                .circleSize(RitualCircleSize.SMALL)
                .durationTicks(100) // 5s
                .ritualPowerCost(0)
                .requiresInitiatorNearby(true)
                .effect(new ConsumeCorruptionEffect(50))
                .effect(new AddRitualPowerEffect(25))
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
                .ritualPowerCost(20)
                .offering(RitualIngredient.of(Ingredient.of(ModItems.CORRUPTED_BONE.get()), 5))
                .requiresInitiatorNearby(true)
                .effect(new AddCorruptionEffect(15))
                .build();
    }

    /**
     * Libação de sangue: as tigelas de sangue (blood_bowl) alimentam o
     * altar com Ritual Power. Custo 0 (como o channel_power: um ritual que
     * DÁ poder não pode custar poder). ATENÇÃO: o ingrediente casa com
     * qualquer blood_bowl, cheia ou não - se o item distinguir isso por
     * NBT, falta um filtro aqui.
     */
    private static Ritual buildBloodLibation() {
        return Ritual.builder(CULTIST_BLOOD_LIBATION_ID, "Blood Libation", RitualCategory.CULTIST)
                .circleSize(RitualCircleSize.SMALL)
                .durationTicks(100) // 5s
                .ritualPowerCost(0)
                .offering(RitualIngredient.of(Ingredient.of(ModItems.BLOOD_BOWL.get()), 2))
                .requiresInitiatorNearby(true)
                .effect(new AddRitualPowerEffect(60))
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
                .ritualPowerCost(60)
                .offering(RitualIngredient.of(Ingredient.of(ModItems.CORRUPTED_BONE.get()), 3))
                .offering(RitualIngredient.of(Ingredient.of(ModItems.CORRUPTED_LEATHER.get()), 3))
                .offering(RitualIngredient.of(Ingredient.of(ModItems.BLOOD_BOWL.get()), 1))
                .requirement(new NightRequirement())
                .requirement(new FactionRequirement(FactionType.CULTISTS))
                .requiresInitiatorNearby(true)
                .effect(new AddCorruptionEffect(25))
                .effect(new AddFactionXpEffect(25))
                .build();
    }
}
