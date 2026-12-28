package com.soldierskull.eclipse.entity.supernatural.ai;

import com.soldierskull.eclipse.entity.supernatural.ISupernaturalMob;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.PlayerEntity;

/** Regras compartilhadas pelos ataques em área dos mobs sobrenaturais. */
public final class SupernaturalAi {

    private SupernaturalAi() {
    }

    /**
     * Quem pode ser atingido por um ataque em área: nunca o próprio atacante, nunca outros monstros
     * (sem fogo amigo entre mobs sobrenaturais) e nunca jogadores em criativo/espectador.
     */
    public static boolean isValidAoeTarget(LivingEntity source, LivingEntity target) {
        if (target == source || target instanceof ISupernaturalMob || target instanceof IMob) {
            return false;
        }
        if (target instanceof PlayerEntity) {
            PlayerEntity p = (PlayerEntity) target;
            return !p.isCreative() && !p.isSpectator();
        }
        return true;
    }

    /** Contra-jogada das pisadas: quem está no ar, acima do chão do atacante, pulou a onda de choque. */
    public static boolean jumpedOver(LivingEntity source, LivingEntity target) {
        return !target.isOnGround() && target.getY() > source.getY() + 0.7D;
    }
}
