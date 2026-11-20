package com.soldierskull.eclipse.player.transformation;

import com.soldierskull.eclipse.player.race.RaceType;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.server.ServerWorld;

/**
 * Os cinco estágios dos 5 dias de transformação (um por dia de jogo decorrido). Cada estágio é anunciado
 * uma vez, e os sintomas de cada raça aumentam a imersão sem penalidades pesadas:
 * <ol>
 *   <li>Início da corrupção: mensagem misteriosa e partículas;</li>
 *   <li>Instabilidade: partículas discretas da raça;</li>
 *   <li>Sintomas - vampiro: batimentos cardíacos e sensibilidade à luz do sol (Fraqueza curta);
 *       lobisomem: percepção (visão noturna à noite) e uivos distantes;</li>
 *   <li>Metamorfose iminente: trovão distante e partículas intensas;</li>
 *   <li>Transformação: a raça definitiva (ver TransformationManager#complete).</li>
 * </ol>
 * Chamado 1x/segundo por TransformationManager enquanto a transformação está em curso.
 */
final class TransformationSymptoms {

    private static final String STAGE_KEY = "EclipseTransformationStage";

    private TransformationSymptoms() {
    }

    /** Zera o último estágio anunciado (ao iniciar uma nova transformação). */
    static void reset(ServerPlayerEntity player) {
        player.getPersistentData().remove(STAGE_KEY);
    }

    /** {@code elapsedDays}: dias de jogo desde o início (0 = primeiro dia). */
    static void tick(ServerPlayerEntity player, RaceType race, long elapsedDays) {
        if (race == RaceType.HUMAN || !(player.level instanceof ServerWorld)) {
            return;
        }
        ServerWorld world = (ServerWorld) player.level;
        int stage = (int) Math.max(1L, Math.min(5L, elapsedDays + 1L));
        boolean vampire = race == RaceType.VAMPIRE;
        String raceKey = vampire ? "vampire" : "werewolf";

        CompoundNBT data = player.getPersistentData();
        if (data.getInt(STAGE_KEY) < stage) {
            data.putInt(STAGE_KEY, stage);
            player.displayClientMessage(new TranslationTextComponent(
                    "message.eclipse.transformation.stage." + raceKey + "." + stage), false);
            if (stage == 4) {
                world.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.LIGHTNING_BOLT_THUNDER, SoundCategory.AMBIENT, 0.6F, 1.4F);
            }
        }

        int second = player.tickCount / 20;
        IParticleData particle = vampire ? ParticleTypes.CRIMSON_SPORE : ParticleTypes.SOUL;

        // partículas: raras no estágio 1, mais frequentes depois
        int particleEvery = stage == 1 ? 8 : (stage == 2 ? 5 : (stage == 3 ? 3 : 1));
        if (second % particleEvery == 0) {
            int count = stage >= 4 ? 12 : 4;
            world.sendParticles(particle, player.getX(), player.getY() + 1.0D, player.getZ(), count, 0.4D, 0.6D, 0.4D, 0.02D);
        }

        if (stage < 3) {
            return;
        }
        long timeOfDay = world.getDayTime() % 24000L;
        boolean night = timeOfDay >= 13000L && timeOfDay <= 23000L;

        if (vampire) {
            // batimentos cardíacos (dois toques graves) a cada ~8 s
            if (second % 8 == 0) {
                playPitch(world, player, SoundEvents.NOTE_BLOCK_BASEDRUM, 0.7F, 0.5F);
            }
            // sensibilidade à luz: fraqueza curta sob o sol direto
            if (!night && world.canSeeSky(player.blockPosition()) && second % 5 == 0) {
                player.addEffect(new EffectInstance(Effects.WEAKNESS, 120, 0, true, false));
            }
        } else {
            // percepção aguçada à noite e uivos distantes
            if (night && second % 10 == 0) {
                player.addEffect(new EffectInstance(Effects.NIGHT_VISION, 260, 0, true, false));
            }
            if (second % 25 == 0) {
                playPitch(world, player, SoundEvents.WOLF_HOWL, 0.4F, 0.7F);
            }
        }
    }

    private static void playPitch(ServerWorld world, ServerPlayerEntity player, SoundEvent sound, float volume, float pitch) {
        world.playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundCategory.PLAYERS, volume, pitch);
    }
}
