package com.soldierskull.eclipse.skills;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.text.StringTextComponent;

/** Pequenos helpers compartilhados pelas habilidades. */
final class SkillUtil {

    private static final Map<String, Long> LAST_RUN = new HashMap<>();

    private SkillUtil() {
    }

    /** Avisa o jogador na action bar e devolve false (pra usar direto em canActivate). */
    static boolean fail(ServerPlayerEntity player, String message) {
        player.displayClientMessage(new StringTextComponent("\u00a7c" + message), true);
        return false;
    }

    /**
     * Limita a frequencia de um tick por chave. Existe porque os ticks do
     * sistema de skills (deteccao, armadilhas, forma de nevoa...) podem ser
     * chamados tanto pelo ServerEvents antigo quanto pelo SkillTickEvents novo;
     * com isso, chamar os dois nao duplica o efeito.
     *
     * @return true se pode rodar agora (e marca como rodado)
     */
    static boolean throttle(String key, long gameTime, long minTicks) {
        Long last = LAST_RUN.get(key);
        if (last != null && gameTime >= last && gameTime - last < minTicks) {
            return false;
        }
        LAST_RUN.put(key, gameTime);
        return true;
    }

    /** Descarta o estado de throttle de um jogador (chamar ao deslogar). */
    static void forget(UUID playerId) {
        String suffix = ":" + playerId;
        LAST_RUN.keySet().removeIf(k -> k.endsWith(suffix));
    }
}
