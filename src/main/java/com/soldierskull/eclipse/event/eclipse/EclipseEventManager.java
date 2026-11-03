package com.soldierskull.eclipse.event.eclipse;

import com.soldierskull.eclipse.network.EclipseNetwork;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Evento mundial persistente do Eclipse. Só existe no Overworld. */
public final class EclipseEventManager {

    private static final Logger LOGGER = LogManager.getLogger();

    private EclipseEventManager() { }

    // ---- API pública --------------------------------------------------------

    /** O Eclipse só pode existir no Overworld. */
    public static boolean canStart(ServerWorld world) {
        return world.dimension().equals(World.OVERWORLD);
    }

    /** Inicia (ou renova) o Eclipse padrão de 15 minutos. Retorna false se o mundo não for o Overworld. */
    public static boolean start(ServerWorld world) {
        return startFor(world, EclipseBalance.DEFAULT_DURATION_TICKS);
    }

    /**
     * Compatibilidade com chamadores antigos que ainda passam milissegundos
     * (ex.: TriggerEclipseEffect). O valor é IGNORADO: todo Eclipse dura
     * EclipseBalance.DEFAULT_DURATION_TICKS.
     */
    @Deprecated
    public static boolean start(ServerWorld world, long ignoredDurationMillis) {
        return start(world);
    }

    /** Encerra o Eclipse agora (comando de teste/admin). Retorna false se não havia Eclipse ativo. */
    public static boolean stop(ServerWorld world) {
        if (!canStart(world)) return false;
        EclipseEventData data = getData(world);
        if (!data.isActive(world.getGameTime())) return false;
        finish(world, data);
        return true;
    }

    public static boolean isActive(ServerWorld world) {
        return canStart(world) && getData(world).isActive(world.getGameTime());
    }

    /** Game time em que o Eclipse acaba, ou 0 se não há Eclipse ativo neste mundo. */
    public static long getActiveEndsAt(ServerWorld world) {
        if (!canStart(world)) return 0L;
        EclipseEventData data = getData(world);
        return data.isActive(world.getGameTime()) ? data.getEndsAtGameTime() : 0L;
    }

    /** Chamado uma vez por tick de servidor, para cada dimensão carregada. Só trabalha 1x por segundo, só no Overworld. */
    public static void tick(ServerWorld world) {
        if (!canStart(world)) return;
        long now = world.getGameTime();
        if (now % EclipseBalance.CHECK_INTERVAL_TICKS != 0L) return;

        EclipseEventData data = getData(world);
        if (data.isActive(now)) {
            holdNight(world);
            enforceHardDifficulty(world);
            if (!(world.isRaining() && world.isThundering())) {
                enforceWeather(world, data.getEndsAtGameTime() - now);
            }
            return;
        }
        if (data.getEndsAtGameTime() != 0L) {
            finish(world, data);
            return;
        }
        tryStartNaturalEclipse(world, data);
    }

    /** Mantido porque EclipseCleanupEvents chama; o estado vive no WorldSavedData, não há nada a limpar. */
    public static void forgetWorld(ServerWorld world) { }

    public static void clearAll() { }

    // ---- Ciclo de vida ---------------------------------------------------------

    private static boolean startFor(ServerWorld world, long durationTicks) {
        if (!canStart(world)) return false;
        long now = world.getGameTime();
        long endsAt = now + durationTicks;
        EclipseEventData data = getData(world);

        if (data.isActive(now)) {
            data.extendTo(endsAt);
            enforceWeather(world, data.getEndsAtGameTime() - now);
            EclipseNetwork.syncWorld(world, data.getEndsAtGameTime());
            return true;
        }

        data.begin(endsAt, world.isRaining(), world.isThundering(), 0, 0);
        data.setPreviousDifficultyId(world.getDifficulty().getId());
        enforceHardDifficulty(world);
        jumpToNight(world);
        enforceWeather(world, durationTicks);
        EclipseCombatEvents.applyToWorld(world, true);
        EclipseNetwork.syncWorld(world, endsAt);
        LOGGER.info("[Eclipse] evento iniciado: termina no game time {} (duracao {} ticks)", endsAt, durationTicks);
        broadcast(world, "§5§lO ECLIPSE COMEÇOU§r §7— a noite caiu sobre este mundo.");
        return true;
    }

    private static void finish(ServerWorld world, EclipseEventData data) {
        world.setWeatherParameters(0, data.getPreviousRainTime(), data.wasRaining(), data.wasThundering());
        data.finish();
        restoreDifficulty(world, data);
        EclipseCombatEvents.applyToWorld(world, false);
        EclipseNetwork.syncWorld(world, 0L);
        LOGGER.info("[Eclipse] evento encerrado");
        broadcast(world, "§6O Eclipse terminou. §7A luz volta a este mundo.");
    }

    /** Uma vez por noite há 1/28 de chance de um Eclipse natural. Só rola com jogador no mundo. */
    private static void tryStartNaturalEclipse(ServerWorld world, EclipseEventData data) {
        long dayTime = world.getDayTime();
        long timeOfDay = dayTime % 24000L;
        long day = dayTime / 24000L;
        if (timeOfDay < EclipseBalance.NIGHT_START || timeOfDay >= EclipseBalance.NIGHT_END) return;
        if (data.getLastNaturalCheckDay() == day) return;
        if (world.players().isEmpty()) return;

        data.setLastNaturalCheckDay(day);
        if (world.random.nextInt(EclipseBalance.NATURAL_ECLIPSE_CHANCE) == 0) {
            startFor(world, EclipseBalance.NATURAL_DURATION_TICKS);
        }
    }

    // ---- Relógio e clima ------------------------------------------------------

    /** Só no início: leva o relógio pra noite, SEMPRE pra frente (nunca derruba a contagem de dias do mundo). */
    private static void jumpToNight(ServerWorld world) {
        long dayTime = world.getDayTime();
        long timeOfDay = dayTime % 24000L;
        if (timeOfDay >= EclipseBalance.NIGHT_START && timeOfDay < EclipseBalance.NIGHT_HOLD_LIMIT) return;
        long dayStart = dayTime - timeOfDay;
        if (timeOfDay < EclipseBalance.NIGHT_START) {
            world.setDayTime(dayStart + EclipseBalance.NIGHT_START);
        } else {
            world.setDayTime(dayStart + 24000L + EclipseBalance.NIGHT_START);
        }
    }

    /**
     * Roda 1x por segundo (não por tick). 15 min de Eclipse (18000 ticks) são
     * mais que a janela da noite, então quando o relógio chega perto do
     * amanhecer ele volta pra NIGHT_START DENTRO DO MESMO DIA: o dia do mundo
     * não muda, então a contagem de dias da transformação continua correta.
     */
    private static void holdNight(ServerWorld world) {
        long dayTime = world.getDayTime();
        long timeOfDay = dayTime % 24000L;
        if (timeOfDay >= EclipseBalance.NIGHT_START && timeOfDay < EclipseBalance.NIGHT_HOLD_LIMIT) return;
        world.setDayTime(dayTime - timeOfDay + EclipseBalance.NIGHT_START);
    }

    /** Tempestade forçada pela duração restante do Eclipse. */
    private static void enforceWeather(ServerWorld world, long remainingTicks) {
        int weatherTicks = (int) Math.min(Integer.MAX_VALUE, Math.max(1L, remainingTicks + 20L));
        world.setWeatherParameters(0, weatherTicks, true, true);
    }

    /**
     * Durante o Eclipse a dificuldade fica travada em Dificil. Roda 1x por
     * segundo: se alguem trocar (ex.: /difficulty), volta pra Dificil.
     */
    private static void enforceHardDifficulty(ServerWorld world) {
        if (world.getServer() != null && world.getDifficulty() != Difficulty.HARD) {
            world.getServer().setDifficulty(Difficulty.HARD, true);
        }
    }

    /** Ao fim do Eclipse, devolve a dificuldade que o mundo tinha antes (se foi guardada). */
    private static void restoreDifficulty(ServerWorld world, EclipseEventData data) {
        int id = data.getPreviousDifficultyId();
        if (id >= 0 && world.getServer() != null) {
            world.getServer().setDifficulty(Difficulty.byId(id), true);
        }
        data.setPreviousDifficultyId(-1);
    }

    // ---- Util -------------------------------------------------------------------

    private static EclipseEventData getData(ServerWorld world) {
        return world.getDataStorage().computeIfAbsent(EclipseEventData::new, EclipseEventData.DATA_NAME);
    }

    private static void broadcast(ServerWorld world, String message) {
        for (ServerPlayerEntity player : world.players()) {
            player.sendMessage(new StringTextComponent(message), player.getUUID());
        }
    }
}
