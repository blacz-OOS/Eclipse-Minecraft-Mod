package com.soldierskull.eclipse.skills;


import com.soldierskull.eclipse.entity.supernatural.ISupernaturalMob;
import com.soldierskull.eclipse.entity.supernatural.SupernaturalOrigin;
import com.soldierskull.eclipse.event.eclipse.EclipseEventManager;
import com.soldierskull.eclipse.player.stats.PlayerStatsProvider;
import com.soldierskull.eclipse.skills.buff.BloodRegeneration;
import com.soldierskull.eclipse.skills.buff.BuffManager;
import com.soldierskull.eclipse.skills.buff.SkillAttributeHandler;
import com.soldierskull.eclipse.skills.combat.DamageReduction;
import com.soldierskull.eclipse.skills.summon.SummonEvents;
import com.soldierskull.eclipse.skills.summon.SummonRegistry;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingSetAttackTargetEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.server.ServerLifecycleHooks;

/**
 * Liga o sistema de skills ao jogo. Varias classes dizem "chamado por
 * ServerEvents.onPlayerTick / SkillTickEvents", mas esta ultima nao existia
 * no projeto. Se o ServerEvents ja chama alguns destes ticks, NAO ha problema
 * em manter os dois: DetectionEvents, TrapRegistry, MovementEvents.tickFogForm
 * e SkillPassiveEvents se protegem contra chamada dupla (SkillUtil.throttle),
 * e BuffManager/SummonRegistry/EclipseEventManager sao idempotentes.
 *
 * Tambem reaplica no login/respawn os modificadores permanentes de atributo
 * (Velocidade Predatoria, Forca Bestial, Pele de Ferro, Predador Alfa), que
 * nao sao salvos em NBT e se perdiam ao morrer.
 */
@Mod.EventBusSubscriber(modid = "eclipse")
public final class SkillTickEvents {

    private SkillTickEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != LogicalSide.SERVER
                || !(event.player instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.player;

        // todo tick: a Forma de Nevoa precisa pegar a colisao com mobs a tempo
        MovementEvents.tickFogForm(player);
        // aparência racial: todo tick, para a forma aparecer/sumir na hora (só envia se mudou)
        player.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP).ifPresent(stats ->
                com.soldierskull.eclipse.player.race.RaceVisualSync.tick(player, stats));

        // forma de lobisomem não usa armadura (Transformação / Forma Alfa): todo tick
        com.soldierskull.eclipse.player.race.WerewolfNoArmor.tick(player);

        if (player.tickCount % 20 != 0) {
            return;
        }

        // 1x por segundo
        BuffManager.tick(player);
        player.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP).ifPresent(stats -> {
            DetectionEvents.tick(player, stats);
            SkillPassiveEvents.tickSecond(player, stats);
            BloodRegeneration.tick(player);
            com.soldierskull.eclipse.player.race.SunVulnerability.tick(player, stats);
            // lobisomem: a noite impõe a forma Glabro (orelhas e semi-focinho)
            com.soldierskull.eclipse.player.race.WerewolfNightForm.tick(player, stats);
            if (stats.hasUnlockedSkill("cultistas_ritual_de_invocacao")
                    || stats.hasUnlockedSkill("cultistas_invocacao_superior")
                    || stats.hasUnlockedSkill("cultistas_voz_do_abismo")) {
                SummonEvents.tick(player);
            }
        });
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        int tick = server.getTickCount();

        if (tick % 20 == 0) {
            SummonRegistry.tick();
        }
        if (tick % 4 == 0) {
            TrapRegistry.tick();
        }
        // EclipseEventManager.tick(world) ja roda em ServerEvents.onWorldTick: chamar aqui duplicava o trabalho
        // (e alocava uma String por mundo a cada tick).
    }

    // ---------------- login / respawn / logout ----------------

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getPlayer() instanceof ServerPlayerEntity) {
            ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
            MovementEvents.onPlayerLoggedIn(player);
            reapplyAttributes(player);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getPlayer() instanceof ServerPlayerEntity) {
            reapplyAttributes((ServerPlayerEntity) event.getPlayer());
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getPlayer() instanceof ServerPlayerEntity) {
            ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
            MovementEvents.onPlayerLoggedOut(player); // devolve o modo de jogo ANTES de salvar
            BuffManager.clearAll(player.getUUID());
            DamageReduction.clearAll(player.getUUID());
            BloodRegeneration.clear(player.getUUID());
            com.soldierskull.eclipse.player.race.VampireBlood.clear(player.getUUID());
            com.soldierskull.eclipse.player.race.WerewolfHunger.clear(player.getUUID());
            SkillUtil.forget(player.getUUID());
        }
    }

    private static void reapplyAttributes(ServerPlayerEntity player) {
        player.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP)
                .ifPresent(stats -> SkillAttributeHandler.reapplyAll(player, stats));
    }

    // ---------------- Marca do Culto ----------------

    /**
     * Marca do Culto: criaturas ABISSAIS deixam de escolher o Cultista marcado como
     * alvo, a menos que ele as tenha provocado (ferido recentemente).
     */
    @SubscribeEvent
    public static void onSetTarget(LivingSetAttackTargetEvent event) {
        LivingEntity target = event.getTarget();
        if (!(target instanceof ServerPlayerEntity) || !(event.getEntityLiving() instanceof MobEntity)) {
            return;
        }
        MobEntity mob = (MobEntity) event.getEntityLiving();
        if (!(mob instanceof ISupernaturalMob)
                || ((ISupernaturalMob) mob).getSupernaturalOrigin() != SupernaturalOrigin.ABYSSAL) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) target;
        if (mob.getLastHurtByMob() == player) {
            return; // foi provocada: ataca normalmente
        }
        player.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP).ifPresent(stats -> {
            if (stats.hasUnlockedSkill("cultistas_marca_do_culto")) {
                mob.setTarget(null);
            }
        });
    }
}
