package com.soldierskull.eclipse.skills;

import java.util.List;
import java.util.UUID;

import com.soldierskull.eclipse.player.stats.PlayerStats;
import com.soldierskull.eclipse.skills.buff.BuffManager;
import com.soldierskull.eclipse.skills.combat.DamageReduction;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.math.vector.Vector3d;

/**
 * Efeitos reais das habilidades da árvore Lobisomem.
 *
 * ONDE ESTAO AS PASSIVAS (nao precisam de SkillEffect proprio):
 *   - Instinto Bestial: SkillPassiveEvents (aviso de mobs hostis mirando em voce).
 *   - Garras Bestiais, Resistência Bestial, Regeneração Bestial: CombatEvents.
 *   - Olfato Predatório: DetectionEvents (rastro de particulas).
 *   - Força Bestial, Pele de Ferro, Predador Alfa: SkillAttributeHandler.
 *   - Salto Predatório (dano ao aterrissar): MovementEvents.
 *
 * Forma Alfa: so os multiplicadores de atributo; "ataques especiais" e "rugido
 * aprimorado" nao tem mecanica definida na especificacao.
 */
public final class WerewolfSkillEffects {

    private static UUID uuid(String seed) {
        return UUID.nameUUIDFromBytes(("eclipse.skill." + seed).getBytes());
    }

    private WerewolfSkillEffects() {
    }

    /** 6. Investida: avança 3 blocos, causa 1 de dano e empurra 2,5 blocos o alvo mirado (raytrace, reaproveitando o helper do Vampiro). */
    public static final SkillEffect INVESTIDA = new SkillEffect() {
        @Override
        public void onActivate(ServerPlayerEntity player, PlayerStats stats) {
            Vector3d look = player.getLookAngle();
            player.setDeltaMovement(look.x * 1.4D, Math.max(player.getDeltaMovement().y, 0.1D), look.z * 1.4D);
            player.hurtMarked = true;

            LivingEntity target = VampireSkillEffects.raytraceEntity(player, 3.0D);
            if (target != null) {
                target.hurt(net.minecraft.util.DamageSource.playerAttack(player), 1.0F);
                target.setDeltaMovement(target.getDeltaMovement().add(look.x * 2.5D * 0.2D, 0.2D, look.z * 2.5D * 0.2D));
                target.hurtMarked = true;
            }
        }
    };

    /** 7. Fúria: 15s de força/velocidade/resistência x2. */
    public static final SkillEffect FURIA = new SkillEffect() {
        @Override
        public void onActivate(ServerPlayerEntity player, PlayerStats stats) {
            long duration = 15_000L;
            BuffManager.applyTimedMultiplier(player, Attributes.ATTACK_DAMAGE, uuid("lobisomem_furia_dano"), "eclipse.furia.dano", 2.0D, duration);
            BuffManager.applyTimedMultiplier(player, Attributes.MOVEMENT_SPEED, uuid("lobisomem_furia_vel"), "eclipse.furia.vel", 2.0D, duration);
            DamageReduction.applyTimed(player, "lobisomem_furia", 2.0D, duration);
        }
    };

    /**
     * 9. Rugido Intimidador: aproximação de "paraliza por 2 segundos" -
     * não existe um estado de "paralisia" vanilla, então uso Lentidão em
     * amplificador muito alto (praticamente imóvel) por 2s. Avise se
     * quiser uma paralisia "de verdade" (bloquear ações via capability
     * própria) em vez dessa aproximação.
     */
    public static final SkillEffect RUGIDO_INTIMIDADOR = new SkillEffect() {
        @Override
        public void onActivate(ServerPlayerEntity player, PlayerStats stats) {
            List<LivingEntity> targets = player.level.getEntitiesOfClass(LivingEntity.class,
                    player.getBoundingBox().inflate(7.0D), e -> e != player && e.isAlive());
            for (LivingEntity target : targets) {
                target.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 40, 9)); // aprox. de "paralisado"
            }
        }
    };

    /** jogador -> epoch millis em que a Transformação termina (golpes causam Sangramento enquanto valer). */
    private static final java.util.Map<UUID, Long> PARTIAL_TRANSFORMATION_UNTIL = new java.util.HashMap<>();

    /** True enquanto o jogador está sob a Transformação. */
    public static boolean isPartialTransformed(UUID playerId) {
        Long until = PARTIAL_TRANSFORMATION_UNTIL.get(playerId);
        if (until == null) {
            return false;
        }
        if (System.currentTimeMillis() >= until) {
            PARTIAL_TRANSFORMATION_UNTIL.remove(playerId);
            return false;
        }
        return true;
    }

    /** jogador -> epoch millis em que a forma Glabro (transformação base da noite) termina. */
    private static final java.util.Map<UUID, Long> GLABRO_UNTIL = new java.util.HashMap<>();

    /** True enquanto o jogador está na forma Glabro. */
    public static boolean isGlabro(UUID playerId) {
        Long until = GLABRO_UNTIL.get(playerId);
        if (until == null) {
            return false;
        }
        if (System.currentTimeMillis() >= until) {
            GLABRO_UNTIL.remove(playerId);
            return false;
        }
        return true;
    }

    /** Buffs da forma Glabro: a versão fraca da Transformação (força x1,5, resistência x1,3, velocidade x1,3). */
    private static void startGlabro(ServerPlayerEntity player, long duration) {
        GLABRO_UNTIL.put(player.getUUID(), System.currentTimeMillis() + duration);
        BuffManager.applyTimedMultiplier(player, Attributes.ATTACK_DAMAGE, uuid("lobisomem_glabro_dano"), "eclipse.glabro.dano", 1.5D, duration);
        DamageReduction.applyTimed(player, "lobisomem_glabro", 1.3D, duration);
        BuffManager.applyTimedMultiplier(player, Attributes.MOVEMENT_SPEED, uuid("lobisomem_glabro_vel"), "eclipse.glabro.vel", 1.3D, duration);
    }

    /** jogador -> epoch millis em que a Forma Alfa termina (o modelo da Forma Alfa é separado do da Transformação). */
    private static final java.util.Map<UUID, Long> ALPHA_FORM_UNTIL = new java.util.HashMap<>();

    /** True enquanto o jogador está na Forma Alfa. */
    public static boolean isAlphaForm(UUID playerId) {
        Long until = ALPHA_FORM_UNTIL.get(playerId);
        if (until == null) {
            return false;
        }
        if (System.currentTimeMillis() >= until) {
            ALPHA_FORM_UNTIL.remove(playerId);
            return false;
        }
        return true;
    }

    /** 10. Transformação (id interno lobisomem_transformacao_parcial): 60s de força x3, resistência x2,5, velocidade x2,5; golpes corpo a corpo causam Sangramento II (ver CombatEvents). */
    public static final SkillEffect TRANSFORMACAO_PARCIAL = new SkillEffect() {
        @Override
        public void onActivate(ServerPlayerEntity player, PlayerStats stats) {
            startPartialTransformation(player, 60_000L);
        }
    };

    /** Liga a Transformação (modelo + buffs) por `duration` ms. Usada pela habilidade (a noite impõe a forma Glabro, ver forceNightTransformation). */
    private static void startPartialTransformation(ServerPlayerEntity player, long duration) {
        PARTIAL_TRANSFORMATION_UNTIL.put(player.getUUID(), System.currentTimeMillis() + duration);
        BuffManager.applyTimedMultiplier(player, Attributes.ATTACK_DAMAGE, uuid("lobisomem_transf_parcial_dano"), "eclipse.transf_parcial.dano", 3.0D, duration);
        DamageReduction.applyTimed(player, "lobisomem_transformacao_parcial", 2.5D, duration);
        BuffManager.applyTimedMultiplier(player, Attributes.MOVEMENT_SPEED, uuid("lobisomem_transf_parcial_vel"), "eclipse.transf_parcial.vel", 2.5D, duration);
    }

    /**
     * Transformação FORÇADA da noite (forma Glabro: orelhas e semi-focinho, buffs fracos): chamada
     * 1x/segundo enquanto for noite. Mantém a forma por ~3s a cada chamada (então ela some sozinha
     * logo após o amanhecer). Se a Transformação (habilidade) ou a Forma Alfa estiverem ativas, não
     * faz nada: elas são mais fortes e têm o próprio modelo.
     *
     * @return true se o jogador JÁ estava transformado antes desta chamada (false = acabou de transformar)
     */
    public static boolean forceNightTransformation(ServerPlayerEntity player) {
        if (isPartialTransformed(player.getUUID()) || isAlphaForm(player.getUUID())) {
            return true;
        }
        boolean already = isGlabro(player.getUUID());
        startGlabro(player, 3_000L);
        return already;
    }

    /**
     * 12. Fúria Lunar: só ativa à noite. Multiplicador de todos os status
     * (dano/velocidade/resistência) de acordo com a fase lunar, tabela
     * oficial. Duração: 30s. Ordem de fases igual à do
     * próprio Minecraft (World#getMoonPhase(): 0=Cheia, 1=Balsâmica,
     * 2=Quarto Minguante, 3=Minguante, 4=Nova, 5=Crescente, 6=Quarto
     * Crescente, 7=Gibosa).
     */
    public static final SkillEffect FURIA_LUNAR = new SkillEffect() {
        private static final long DURATION = 30_000L;

        private final double[] MOON_MULTIPLIER = {
                2.0D,  // 0 Lua Cheia
                1.5D,  // 1 Lua Balsamica
                1.0D,  // 2 Quarto Minguante
                0.75D, // 3 Lua Minguante
                0.5D,  // 4 Lua Nova
                0.75D, // 5 Lua Crescente
                1.0D,  // 6 Quarto Crescente
                1.5D,  // 7 Lua Gibosa
        };

        @Override
        public boolean canActivate(ServerPlayerEntity player, PlayerStats stats) {
            // "durante a noite": de dia nao gasta energia nem cooldown
            return !player.level.isDay() || SkillUtil.fail(player, "A Fúria Lunar só pode ser usada à noite.");
        }

        @Override
        public void onActivate(ServerPlayerEntity player, PlayerStats stats) {
            if (player.level.isDay()) {
                return;
            }
            int moonPhase = player.level.getMoonPhase();
            double multiplier = MOON_MULTIPLIER[moonPhase];

            BuffManager.applyTimedMultiplier(player, Attributes.ATTACK_DAMAGE, uuid("lobisomem_furia_lunar_dano"), "eclipse.furia_lunar.dano", multiplier, DURATION);
            BuffManager.applyTimedMultiplier(player, Attributes.MOVEMENT_SPEED, uuid("lobisomem_furia_lunar_vel"), "eclipse.furia_lunar.vel", multiplier, DURATION);
            DamageReduction.applyTimed(player, "lobisomem_furia_lunar", multiplier, DURATION);
        }
    };

    /**
     * 11. Salto Predatório: impulso de salto de até 10 blocos na direção
     * do olhar. O dano de área "ao aterrissar" é resolvido pelo
     * LivingFallEvent em MovementEvents.onFall (marca o jogador aqui,
     * MovementEvents cuida do resto e cancela o dano de queda do
     * próprio jogador).
     */
    public static final SkillEffect SALTO_PREDATORIO = new SkillEffect() {
        @Override
        public void onActivate(ServerPlayerEntity player, PlayerStats stats) {
            Vector3d look = player.getLookAngle();
            double horizontalStrength = 1.3D; // resulta em ~8-10 blocos dependendo do angulo de olhar
            player.setDeltaMovement(look.x * horizontalStrength, 0.9D, look.z * horizontalStrength);
            player.hurtMarked = true;
            MovementEvents.markPredatoryJump(player.getUUID());
        }
    };

    /** 15. Forma Alfa: força x6, resistência x5, velocidade x4 durante 60s (cooldown de 300s). */
    public static final SkillEffect FORMA_ALFA = new SkillEffect() {
        @Override
        public void onActivate(ServerPlayerEntity player, PlayerStats stats) {
            long duration = 60_000L;
            ALPHA_FORM_UNTIL.put(player.getUUID(), System.currentTimeMillis() + duration);
            BuffManager.applyTimedMultiplier(player, Attributes.ATTACK_DAMAGE, uuid("lobisomem_forma_alfa_dano"), "eclipse.forma_alfa.dano", 6.0D, duration);
            DamageReduction.applyTimed(player, "lobisomem_forma_alfa", 5.0D, duration);
            BuffManager.applyTimedMultiplier(player, Attributes.MOVEMENT_SPEED, uuid("lobisomem_forma_alfa_vel"), "eclipse.forma_alfa.vel", 4.0D, duration);
        }
    };
}
