package com.soldierskull.eclipse.player.race;

import java.util.UUID;

import com.soldierskull.eclipse.player.stats.PlayerStats;
import com.soldierskull.eclipse.skills.WerewolfSkillEffects;

import net.minecraft.entity.player.ServerPlayerEntity;

/**
 * Aparência que o cliente deve desenhar sobre um jogador. A ordem (ordinal) vai pela rede.
 *  - WEREWOLF_FORM: modelo padrão de lobisomem; só enquanto a habilidade Transformação está ativa;
 *  - ALPHA_FORM: Forma Alfa; tem modelo próprio (ainda não incluído, o cliente não desenha nada);
 *  - VAMPIRE: traços permanentes do Vampiro (orelhas, presas, olhos, gola).
 */
public enum RaceVisual {
    NONE,
    WEREWOLF_FORM,
    ALPHA_FORM,
    VAMPIRE;

    public static RaceVisual of(ServerPlayerEntity player, PlayerStats stats) {
        if (!player.isAlive()) {
            return NONE;
        }
        UUID id = player.getUUID();
        switch (stats.getRace()) {
            case VAMPIRE:
                return VAMPIRE;
            case WEREWOLF:
                if (WerewolfSkillEffects.isAlphaForm(id)) {
                    return ALPHA_FORM;
                }
                return WerewolfSkillEffects.isPartialTransformed(id) ? WEREWOLF_FORM : NONE;
            default:
                return NONE;
        }
    }

    public static RaceVisual fromOrdinal(int ordinal) {
        RaceVisual[] all = values();
        return ordinal < 0 || ordinal >= all.length ? NONE : all[ordinal];
    }
}
