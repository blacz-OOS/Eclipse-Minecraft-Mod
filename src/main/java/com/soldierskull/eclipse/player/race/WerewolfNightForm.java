package com.soldierskull.eclipse.player.race;

import com.soldierskull.eclipse.event.eclipse.EclipseBalance;
import com.soldierskull.eclipse.event.eclipse.EclipseEventManager;
import com.soldierskull.eclipse.player.stats.PlayerStats;
import com.soldierskull.eclipse.skills.WerewolfSkillEffects;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.server.ServerWorld;

/**
 * Lobisomens (jogador) se transformam À FORÇA durante a noite: não depende da habilidade
 * Transformação, não tem como recusar e não gasta energia nem cooldown.
 *  - "noite" = tempo do dia entre NIGHT_START e NIGHT_END (EclipseBalance), ou Eclipse ativo;
 *  - só em dimensões com céu (Overworld); Abismo, Nether e End não contam;
 *  - a forma tem os mesmos efeitos da habilidade Transformação (modelo, buffs, Sangramento);
 *  - some sozinha logo depois do amanhecer;
 *  - só espectador fica de fora.
 * Chamado 1x/segundo por jogador (ver SkillTickEvents).
 */
public final class WerewolfNightForm {

    private WerewolfNightForm() {
    }

    public static void tick(ServerPlayerEntity player, PlayerStats stats) {
        if (stats.getRace() != RaceType.WEREWOLF || !player.isAlive() || player.isSpectator()) {
            return;
        }
        if (!(player.level instanceof ServerWorld) || !isForcedFormTime((ServerWorld) player.level)) {
            return;
        }
        boolean already = WerewolfSkillEffects.forceNightTransformation(player);
        if (!already) {
            player.displayClientMessage(new TranslationTextComponent("message.eclipse.werewolf_night_form"), true);
        }
    }

    /** True se, neste mundo, a transformação forçada deve estar ligada agora. */
    public static boolean isForcedFormTime(ServerWorld world) {
        if (!world.dimensionType().hasSkyLight()) {
            return false;
        }
        if (EclipseEventManager.isActive(world)) {
            return true;
        }
        long timeOfDay = world.getDayTime() % 24000L;
        return timeOfDay >= EclipseBalance.NIGHT_START && timeOfDay < EclipseBalance.NIGHT_END;
    }
}
