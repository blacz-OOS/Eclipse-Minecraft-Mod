package com.soldierskull.eclipse.player.affinity;

import com.soldierskull.eclipse.network.PacketHandler;
import com.soldierskull.eclipse.network.PacketSyncStats;
import com.soldierskull.eclipse.player.race.RaceType;
import com.soldierskull.eclipse.player.stats.AffinityType;
import com.soldierskull.eclipse.player.stats.PlayerStats;
import com.soldierskull.eclipse.player.stats.PlayerStatsProvider;
import com.soldierskull.eclipse.world.structures.ModStructures;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.feature.structure.Structure;
import net.minecraft.world.gen.feature.structure.StructureStart;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.network.PacketDistributor;

/**
 * Fontes ÚNICAS de afinidade (cada uma vale uma vez por jogador), para o caminho até a transformação
 * não depender só de itens raros:
 * <ul>
 *   <li>Descobertas sobrenaturais (+2 a +3): Vampírica - Cemitério (+2) e Altar de Sangue (+3);
 *       Lupina - Cabana do Lobisomem (+3) e uma noite numa floresta (+2). Total 5 de cada lado.</li>
 *   <li>Primeira derrota de uma espécie (+1 a +2): Vampírica - Vampiro (+2) e Verme de Sangue (+1);
 *       Lupina - Hispo (+2) e Cão de Enxofre (+1). Total 3 de cada lado.</li>
 * </ul>
 * Só conta para humanos ou para quem já é da raça correspondente - um vampiro que derrota um Hispo
 * não perde afinidade vampírica por isso. Os ganhos passam por {@link PlayerStats#addAffinity}, então
 * a inversão de afinidades é aplicada automaticamente. Os marcadores ficam nos dados persistentes do jogador.
 */
@Mod.EventBusSubscriber(modid = "eclipse")
public final class AffinityDiscoveries {

    private static final String ROOT_KEY = "EclipseAffinityDiscoveries";
    private static final int CHECK_INTERVAL_TICKS = 100;

    private AffinityDiscoveries() {
    }

    /** Marca {@code id} como reivindicado; false se já tinha sido. */
    private static boolean claim(ServerPlayerEntity player, String id) {
        CompoundNBT root = player.getPersistentData();
        CompoundNBT claimed = root.getCompound(ROOT_KEY);
        if (claimed.getBoolean(id)) {
            return false;
        }
        claimed.putBoolean(id, true);
        root.put(ROOT_KEY, claimed);
        return true;
    }

    static boolean eligible(PlayerStats stats, AffinityType type) {
        RaceType own = type == AffinityType.VAMPIRIC ? RaceType.VAMPIRE : RaceType.WEREWOLF;
        return stats.getRace() == RaceType.HUMAN || stats.getRace() == own;
    }

    private static void grant(ServerPlayerEntity player, AffinityType type, int amount, String id, String messageKey) {
        player.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP).ifPresent(stats -> {
            if (!eligible(stats, type) || !claim(player, id)) {
                return;
            }
            stats.addAffinity(type, amount);
            player.displayClientMessage(new TranslationTextComponent(messageKey, amount, type.getDisplayName()), false);
            PacketHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), new PacketSyncStats(stats));
        });
    }

    // ---- descobertas ---------------------------------------------------------

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level.isClientSide
                || !(event.player instanceof ServerPlayerEntity)
                || event.player.tickCount % CHECK_INTERVAL_TICKS != 0) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.player;
        ServerWorld world = (ServerWorld) player.level;

        if (inside(world, player, ModStructures.CEMETERY.get())) {
            grant(player, AffinityType.VAMPIRIC, 2, "discover_cemetery", "message.eclipse.affinity.discovery.cemetery");
        }
        if (inside(world, player, ModStructures.BLOOD_ALTAR.get())) {
            grant(player, AffinityType.VAMPIRIC, 3, "discover_blood_altar", "message.eclipse.affinity.discovery.blood_altar");
        }
        if (inside(world, player, ModStructures.WEREWOLF_HUT.get())) {
            grant(player, AffinityType.LUPINE, 3, "discover_werewolf_hut", "message.eclipse.affinity.discovery.werewolf_hut");
        }
        long timeOfDay = world.getDayTime() % 24000L;
        if (timeOfDay >= 13000L && timeOfDay <= 23000L && inForest(world, player)) {
            grant(player, AffinityType.LUPINE, 2, "discover_night_forest", "message.eclipse.affinity.discovery.night_forest");
        }
    }

    private static boolean inside(ServerWorld world, ServerPlayerEntity player, Structure<?> structure) {
        StructureStart<?> start = world.structureFeatureManager().getStructureAt(player.blockPosition(), false, structure);
        return start != null && start.isValid();
    }

    private static boolean inForest(ServerWorld world, ServerPlayerEntity player) {
        Biome biome = world.getBiome(player.blockPosition());
        if (biome.getRegistryName() == null) {
            return false;
        }
        RegistryKey<Biome> key = RegistryKey.create(Registry.BIOME_REGISTRY, biome.getRegistryName());
        return BiomeDictionary.hasType(key, BiomeDictionary.Type.FOREST);
    }

    // ---- primeira derrota ----------------------------------------------------

    @SubscribeEvent
    public static void onKill(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.getSource().getEntity();
        String type = Registry.ENTITY_TYPE.getKey(event.getEntityLiving().getType()).toString();
        switch (type) {
            case "eclipse:vampire":
                grant(player, AffinityType.VAMPIRIC, 2, "first_vampire", "message.eclipse.affinity.first_kill");
                break;
            case "eclipse:blood_worm":
                grant(player, AffinityType.VAMPIRIC, 1, "first_blood_worm", "message.eclipse.affinity.first_kill");
                break;
            case "eclipse:hispo_werewolf":
                grant(player, AffinityType.LUPINE, 2, "first_hispo", "message.eclipse.affinity.first_kill");
                break;
            case "eclipse:sulfur_hound":
                grant(player, AffinityType.LUPINE, 1, "first_sulfur_hound", "message.eclipse.affinity.first_kill");
                break;
            default:
                break;
        }
    }
}
