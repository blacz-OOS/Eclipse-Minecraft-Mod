package com.soldierskull.eclipse.skills.buff;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.soldierskull.eclipse.player.stats.PlayerStatsProvider;
import net.minecraft.entity.player.ServerPlayerEntity;

/**
 * Regeneração Sanguínea / Superior (Vampiro): ao beber a Garrafa de Sangue Vampírico, a regeneração
 * natural do jogador fica 2x (Sanguínea) ou 4x (Superior) por 15 segundos. A taxa natural de
 * referência é 1 HP a cada 4s (a do jogo com a fome cheia); a garrafa soma só o que falta para
 * chegar ao múltiplo (+1x ou +3x), então o total é exatamente 2x ou 4x quando a regeneração
 * natural está ativa. Beber de novo reinicia os 15s. Chamado 1x/segundo (ver SkillTickEvents).
 * Não é salvo em NBT: deslogar encerra o efeito (mesmo padrão do BuffManager).
 */
public final class BloodRegeneration {

    public static final long DURATION_MILLIS = 15_000L;
    private static final float NATURAL_HP_PER_SECOND = 0.25F;

    private static final class Active {
        final float multiplier;
        final long untilMillis;

        Active(float multiplier, long untilMillis) {
            this.multiplier = multiplier;
            this.untilMillis = untilMillis;
        }
    }

    private static final Map<UUID, Active> ACTIVE = new HashMap<>();

    private BloodRegeneration() {
    }

    public static void start(ServerPlayerEntity player, float multiplier) {
        ACTIVE.put(player.getUUID(), new Active(multiplier, System.currentTimeMillis() + DURATION_MILLIS));
    }

    /** Chamado quando o vampiro bebe sangue (presa ou garrafa): ativa a regeneração das habilidades. */
    public static void onDrink(ServerPlayerEntity player) {
        player.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP).ifPresent(stats -> {
            if (stats.hasUnlockedSkill("vampiro_regeneracao_superior")) {
                start(player, 4.0F);
            } else if (stats.hasUnlockedSkill("vampiro_regeneracao_sanguinea")) {
                start(player, 2.0F);
            }
        });
    }

    public static void tick(ServerPlayerEntity player) {
        Active active = ACTIVE.get(player.getUUID());
        if (active == null) {
            return;
        }
        if (System.currentTimeMillis() >= active.untilMillis || !player.isAlive()) {
            ACTIVE.remove(player.getUUID());
            return;
        }
        if (player.getHealth() < player.getMaxHealth()) {
            player.heal(NATURAL_HP_PER_SECOND * (active.multiplier - 1.0F));
        }
    }

    public static void clear(UUID playerId) {
        ACTIVE.remove(playerId);
    }
}
