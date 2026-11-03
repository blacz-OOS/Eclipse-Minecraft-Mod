package com.soldierskull.eclipse.skills.summon;

import java.util.List;
import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraftforge.event.entity.living.LivingSetAttackTargetEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Aliados temporarios dos Cultistas (Ritual de Invocacao, Invocacao Superior,
 * Voz do Abismo). Antes as invocacoes eram mobs vanilla comuns: o zumbi
 * invocado atacava o proprio invocador. Agora:
 *   - cada aliado carrega o UUID do dono + validade no PersistentData;
 *   - nenhum aliado escolhe o dono (nem outro aliado do mesmo dono) como alvo;
 *   - uma vez por segundo, aliado sem alvo recebe o alvo do dono (ultimo mob que
 *     ele atingiu / que o atingiu) ou o monstro hostil mais proximo.
 */
@Mod.EventBusSubscriber(modid = "eclipse")
public final class SummonEvents {

    private static final String OWNER_KEY = "eclipse_ally_owner";
    private static final String UNTIL_KEY = "eclipse_ally_until";
    /** Raio em que o aliado procura inimigos pro dono. */
    private static final double ENEMY_SEARCH_RADIUS = 14.0D;
    /** Se o aliado ficar mais longe que isso do dono, volta pra perto dele. */
    private static final double FOLLOW_DISTANCE = 18.0D;

    private SummonEvents() {
    }

    /** Marca {@code mob} como aliado de {@code owner} por {@code durationMillis}. */
    public static void tag(MobEntity mob, PlayerEntity owner, long durationMillis) {
        mob.getPersistentData().putUUID(OWNER_KEY, owner.getUUID());
        mob.getPersistentData().putLong(UNTIL_KEY, System.currentTimeMillis() + durationMillis);
    }

    /** UUID do dono se {@code e} for um aliado ainda valido; senao null. */
    private static UUID ownerOf(Entity e) {
        if (!e.getPersistentData().hasUUID(OWNER_KEY)) {
            return null;
        }
        if (System.currentTimeMillis() >= e.getPersistentData().getLong(UNTIL_KEY)) {
            return null;
        }
        return e.getPersistentData().getUUID(OWNER_KEY);
    }

    /** {@code attacker} e aliado do jogador/aliado {@code target}? (nao deve atacar) */
    private static boolean isFriendly(MobEntity attacker, LivingEntity target) {
        UUID owner = ownerOf(attacker);
        if (owner == null) {
            return false;
        }
        if (target.getUUID().equals(owner)) {
            return true;
        }
        UUID targetOwner = ownerOf(target);
        return owner.equals(targetOwner);
    }

    @SubscribeEvent
    public static void onSetTarget(LivingSetAttackTargetEvent event) {
        if (!(event.getEntityLiving() instanceof MobEntity)) {
            return;
        }
        LivingEntity target = event.getTarget();
        if (target == null) {
            return;
        }
        MobEntity mob = (MobEntity) event.getEntityLiving();
        if (isFriendly(mob, target)) {
            mob.setTarget(null);
        }
    }

    /** Chamado 1x por segundo pro Cultista (ver SkillTickEvents): da alvo e mantem os aliados por perto. */
    public static void tick(ServerPlayerEntity owner) {
        List<MobEntity> allies = owner.level.getEntitiesOfClass(MobEntity.class,
                owner.getBoundingBox().inflate(48.0D),
                m -> m.isAlive() && owner.getUUID().equals(ownerOf(m)));
        if (allies.isEmpty()) {
            return;
        }

        for (MobEntity ally : allies) {
            LivingEntity current = ally.getTarget();
            if (current != null && current.isAlive() && !isFriendly(ally, current)) {
                continue;
            }

            LivingEntity chosen = pickEnemy(owner, ally);
            if (chosen != null) {
                ally.setTarget(chosen);
            } else if (ally.distanceToSqr(owner) > FOLLOW_DISTANCE * FOLLOW_DISTANCE) {
                ally.getNavigation().moveTo(owner, 1.2D);
            }
        }
    }

    private static LivingEntity pickEnemy(ServerPlayerEntity owner, MobEntity ally) {
        LivingEntity hurt = owner.getLastHurtMob();
        if (hurt != null && hurt.isAlive() && hurt != ally && !isFriendly(ally, hurt)
                && ally.distanceToSqr(hurt) < 32.0D * 32.0D) {
            return hurt;
        }
        LivingEntity hurtBy = owner.getLastHurtByMob();
        if (hurtBy != null && hurtBy.isAlive() && hurtBy != ally && !isFriendly(ally, hurtBy)
                && ally.distanceToSqr(hurtBy) < 32.0D * 32.0D) {
            return hurtBy;
        }

        List<LivingEntity> hostile = ally.level.getEntitiesOfClass(LivingEntity.class,
                ally.getBoundingBox().inflate(ENEMY_SEARCH_RADIUS),
                e -> e != ally && e.isAlive() && e instanceof IMob && !(e instanceof PlayerEntity)
                        && !isFriendly(ally, e) && ownerOf(e) == null);
        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (LivingEntity e : hostile) {
            double d = ally.distanceToSqr(e);
            if (d < bestDist) {
                bestDist = d;
                best = e;
            }
        }
        return best;
    }
}
