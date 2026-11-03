package com.soldierskull.eclipse.event.eclipse;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

import com.soldierskull.eclipse.entity.supernatural.ModSupernaturalEntities;
import com.soldierskull.eclipse.player.faction.FactionType;
import com.soldierskull.eclipse.player.race.RaceType;
import com.soldierskull.eclipse.player.stats.PlayerStatsProvider;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.Attribute;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Regras de combate do Eclipse. Sem handler por tick: os modificadores são
 * aplicados (a) uma vez em todas as entidades quando o Eclipse começa/termina,
 * (b) quando uma entidade entra no mundo e (c) a cada 2s por jogador, só
 * enquanto o Eclipse está ativo.
 */
@Mod.EventBusSubscriber(modid = "eclipse")
public final class EclipseCombatEvents {

    public static final String DUPLICATE_TAG = "eclipse_spawn_duplicate";

    /** Marca o mob original que já gerou (ou vai gerar) a sua duplicata: nunca duplica de novo. */
    private static final String PROCESSED_TAG = "eclipse_spawn_processed";

    /** Originais aguardando a duplicata, criada no fim do tick (ver onEntityJoin). Só usada na thread do servidor. */
    private static final List<MobEntity> PENDING_DUPLICATES = new ArrayList<>();

    private static final UUID MOB_HEALTH = UUID.fromString("3d680cea-7d2f-4b56-87ce-7dd4f2220001");
    private static final UUID MOB_DAMAGE = UUID.fromString("3d680cea-7d2f-4b56-87ce-7dd4f2220002");
    private static final UUID MOB_SPEED = UUID.fromString("3d680cea-7d2f-4b56-87ce-7dd4f2220003");
    private static final UUID PLAYER_HEALTH = UUID.fromString("3d680cea-7d2f-4b56-87ce-7dd4f2220004");
    private static final UUID PLAYER_DAMAGE = UUID.fromString("3d680cea-7d2f-4b56-87ce-7dd4f2220005");
    private static final UUID PLAYER_ARMOR = UUID.fromString("3d680cea-7d2f-4b56-87ce-7dd4f2220006");
    private static final UUID PLAYER_SPEED = UUID.fromString("3d680cea-7d2f-4b56-87ce-7dd4f2220007");

    /**
     * Tipos que NÃO participam do Eclipse (não duplicam, não ganham bônus, não dropam loot especial).
     * Adicione aqui os bosses do mod, ex.: ModSupernaturalEntities.WENDIGO::get
     */
    private static final List<Supplier<? extends EntityType<?>>> EXCLUDED_TYPES =
            Arrays.<Supplier<? extends EntityType<?>>>asList(
                    ModSupernaturalEntities.MAPINGUARI::get,
                    ModSupernaturalEntities.BRASILIAN_WEREWOLF::get
            );

    private EclipseCombatEvents() { }

    // ---- Exclusão de bosses -------------------------------------------------

    public static boolean isExcluded(Entity entity) {
        if (entity instanceof WitherEntity || entity instanceof EnderDragonEntity) return true;
        if (!entity.canChangeDimensions()) return true; // marca de boss no vanilla
        EntityType<?> type = entity.getType();
        for (Supplier<? extends EntityType<?>> excluded : EXCLUDED_TYPES) {
            if (excluded.get() == type) return true;
        }
        return false;
    }

    // ---- Aplicação em massa (chamada pelo EclipseEventManager) ---------------

    /** Aplica (ou remove) os bônus em TODAS as entidades vivas do mundo, uma vez. */
    public static void applyToWorld(ServerWorld world, boolean eclipse) {
        for (Entity entity : world.getAllEntities()) {
            if (entity instanceof LivingEntity) {
                refresh((LivingEntity) entity, eclipse);
            }
        }
    }

    private static void refresh(LivingEntity entity, boolean eclipse) {
        if (entity instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity) entity;
            double multiplier = eclipse ? playerMultiplier(player) : 1.0D;
            setModifier(player, Attributes.MAX_HEALTH, PLAYER_HEALTH, multiplier, true);
            setModifier(player, Attributes.ATTACK_DAMAGE, PLAYER_DAMAGE, multiplier, false);
            setModifier(player, Attributes.ARMOR, PLAYER_ARMOR, multiplier, false);
            setModifier(player, Attributes.MOVEMENT_SPEED, PLAYER_SPEED, multiplier, false);
        } else if (entity instanceof IMob && !isExcluded(entity)) {
            setModifier(entity, Attributes.MAX_HEALTH, MOB_HEALTH, eclipse ? EclipseBalance.MOB_HEALTH_MULTIPLIER : 1.0D, true);
            setModifier(entity, Attributes.ATTACK_DAMAGE, MOB_DAMAGE, eclipse ? EclipseBalance.MOB_DAMAGE_MULTIPLIER : 1.0D, false);
            setModifier(entity, Attributes.MOVEMENT_SPEED, MOB_SPEED, eclipse ? EclipseBalance.MOB_SPEED_MULTIPLIER : 1.0D, false);
        }
    }

    /** Sobrenatural 1.5x; Caçadores/Cultistas 1.3x; o maior vale (não acumula). */
    private static double playerMultiplier(PlayerEntity player) {
        return player.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP).map(stats -> {
            if (stats.getRace() != RaceType.HUMAN) {
                return EclipseBalance.SUPERNATURAL_PLAYER_MULTIPLIER;
            }
            FactionType faction = stats.getFaction();
            if (faction == FactionType.HUNTERS || faction == FactionType.CULTISTS) {
                return EclipseBalance.FACTION_PLAYER_MULTIPLIER;
            }
            return 1.0D;
        }).orElse(1.0D);
    }

    // ---- Eventos ---------------------------------------------------------------

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinWorldEvent event) {
        if (!(event.getWorld() instanceof ServerWorld)) return;
        Entity entity = event.getEntity();
        if (!(entity instanceof LivingEntity)) return;

        ServerWorld world = (ServerWorld) event.getWorld();
        boolean eclipse = EclipseEventManager.isActive(world);

        // Jogador mantém o mesmo objeto ao trocar de dimensão: precisa limpar o bônus ao sair do Overworld.
        if (entity instanceof PlayerEntity) {
            refresh((LivingEntity) entity, eclipse);
            return;
        }
        if (!eclipse || !(entity instanceof MobEntity) || !(entity instanceof IMob) || isExcluded(entity)) return;

        refresh((LivingEntity) entity, true);

        if (entity.getPersistentData().getBoolean(DUPLICATE_TAG)
                || entity.getPersistentData().getBoolean(PROCESSED_TAG)
                || entity.tickCount > 1) return;

        // NUNCA criar entidade aqui dentro: quando o mob vem de um chunk sendo carregado, o Minecraft
        // está iterando a lista de entidades desse chunk e adicionar outra causa ConcurrentModificationException
        // (crash "Ticking memory connection"). Marca o original (1 duplicata por mob, mesmo que o chunk recarregue)
        // e cria a cópia no fim do tick.
        entity.getPersistentData().putBoolean(PROCESSED_TAG, true);
        PENDING_DUPLICATES.add((MobEntity) entity);
    }

    /** Cria, fora de qualquer iteração de chunk, as duplicatas pedidas durante o tick. */
    @SubscribeEvent
    public static void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || PENDING_DUPLICATES.isEmpty()) return;
        if (!(event.world instanceof ServerWorld)) return;
        ServerWorld world = (ServerWorld) event.world;

        List<MobEntity> batch = new ArrayList<>(PENDING_DUPLICATES);
        PENDING_DUPLICATES.clear(); // limpa antes: addFreshEntity dispara onEntityJoin de novo
        for (MobEntity original : batch) {
            if (original.level == world && original.isAlive() && EclipseEventManager.isActive(world)) {
                spawnDuplicate(original, world);
            }
        }
    }

    /** Reavalia o bônus do jogador a cada 2s, só durante o Eclipse (pega mudança de raça/facção). */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        PlayerEntity player = event.player;
        if (!(player.level instanceof ServerWorld)) return;
        if (player.tickCount % EclipseBalance.PLAYER_REFRESH_INTERVAL_TICKS != 0) return;
        if (!EclipseEventManager.isActive((ServerWorld) player.level)) return;
        refresh(player, true);
    }

    // ---- Duplicação --------------------------------------------------------------

    private static void spawnDuplicate(MobEntity original, ServerWorld world) {
        Entity created = original.getType().create(world);
        if (!(created instanceof MobEntity)) return;
        MobEntity duplicate = (MobEntity) created;
        duplicate.getPersistentData().putBoolean(DUPLICATE_TAG, true);

        duplicate.moveTo(original.getX() + original.getRandom().nextInt(5) - 2, original.getY(),
                original.getZ() + original.getRandom().nextInt(5) - 2, original.yRot, original.xRot);
        if (!world.noCollision(duplicate)) {
            duplicate.moveTo(original.getX(), original.getY(), original.getZ(), original.yRot, original.xRot);
        }

        duplicate.finalizeSpawn(world, world.getCurrentDifficultyAt(duplicate.blockPosition()), SpawnReason.EVENT, null, null);
        world.addFreshEntity(duplicate);
    }

    // ---- Modificadores -------------------------------------------------------------

    /**
     * Garante que o atributo tenha exatamente o multiplicador pedido (1.0 = sem modificador).
     * Só mexe se algo mudou. Com keepHealthRatio, a vida atual acompanha o novo máximo na mesma
     * proporção: mob novo (vida cheia) continua com vida cheia no máximo novo.
     */
    private static void setModifier(LivingEntity entity, Attribute attribute, UUID id, double multiplier,
                                    boolean keepHealthRatio) {
        ModifiableAttributeInstance instance = entity.getAttribute(attribute);
        if (instance == null) return;

        AttributeModifier current = instance.getModifier(id);
        double wanted = multiplier - 1.0D;
        if (current == null ? wanted == 0.0D : current.getAmount() == wanted) return;

        float oldMax = entity.getMaxHealth();
        float oldHealth = entity.getHealth();

        if (current != null) instance.removeModifier(current);
        if (wanted != 0.0D) {
            instance.addTransientModifier(new AttributeModifier(id, "eclipse.event", wanted,
                    AttributeModifier.Operation.MULTIPLY_TOTAL));
        }

        if (keepHealthRatio && oldMax > 0.0F && oldHealth > 0.0F) {
            float newMax = entity.getMaxHealth();
            entity.setHealth(Math.min(newMax, oldHealth / oldMax * newMax));
        }
    }
}