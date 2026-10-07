package com.soldierskull.eclipse.skills;

import java.util.List;
import java.util.UUID;

import com.soldierskull.eclipse.entity.supernatural.ISupernaturalMob;
import com.soldierskull.eclipse.entity.supernatural.SupernaturalOrigin;
import com.soldierskull.eclipse.stats.PlayerStats;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.monster.ZombieEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.server.ServerWorld;

/**
 * Efeitos reais das habilidades da árvore de facção Cultistas.
 *
 * NOTA DE MAPEAMENTO: "corrupção" = "Energia Abissal" já existente em
 * PlayerStats (pool separado da Common Energy). Por isso o custo em corrupção
 * é checado em canActivate() e debitado em onActivate() aqui, enquanto
 * SkillManager só debita Common Energy automaticamente.
 *
 * AGORA FUNCIONAIS (antes eram sem efeito):
 *   Sussurros do Abismo, Pequeno Ritual, Ritual Maior, Voz do Abismo (abaixo);
 *   Conhecimento Proibido, Olho do Abismo (SkillPassiveEvents);
 *   Marca do Culto (SkillTickEvents).
 *
 * ATENCAO - NUMEROS PROPOSTOS: a especificacao descrevia essas habilidades de
 * forma generica ("produz um beneficio", "manipula criaturas/fenomenos"), sem
 * numeros. Os valores das constantes abaixo (custo em corrupcao, duracao, area,
 * cura) sao PROPOSTAS para ajustar - estao todos concentrados no topo.
 *
 * Invocações (zumbis/golems/criaturas controladas) agora são ALIADAS de verdade:
 * recebem a tag de dono (SummonEvents) e não atacam o invocador nem uns aos
 * outros, e escolhem alvos hostis perto do invocador.
 */
public final class CultistSkillEffects {

    // ---- custos em corrupcao (Energia Abissal) ----
    private static final int CUSTO_SUSSURROS = 3;        // PROPOSTA
    private static final int CUSTO_PEQUENO_RITUAL = 5;   // PROPOSTA
    private static final int CUSTO_RITUAL_MAIOR = 20;    // PROPOSTA
    private static final int CUSTO_VOZ_DO_ABISMO = 30;   // PROPOSTA
    private static final int CUSTO_INVOCACAO = 15;
    private static final int CUSTO_PACTO = 5;
    private static final int CUSTO_INVOCACAO_SUPERIOR = 45;

    // ---- alcances / duracoes propostas ----
    private static final double SUSSURROS_RAIO = 24.0D;             // PROPOSTA
    private static final int SUSSURROS_GLOW_TICKS = 200;            // PROPOSTA (10s)
    private static final float PEQUENO_RITUAL_CURA = 6.0F;          // PROPOSTA (3 coracoes)
    private static final int PEQUENO_RITUAL_REGEN_TICKS = 200;      // PROPOSTA (10s)
    private static final double RITUAL_MAIOR_RAIO = 8.0D;           // PROPOSTA
    private static final float RITUAL_MAIOR_CURA = 10.0F;           // PROPOSTA
    private static final int RITUAL_MAIOR_BUFF_TICKS = 300;         // PROPOSTA (15s)
    private static final double VOZ_RAIO = 16.0D;                   // PROPOSTA
    private static final long VOZ_DURACAO_MILLIS = 15_000L;         // PROPOSTA

    private CultistSkillEffects() {
    }

    private static boolean needCorruption(ServerPlayerEntity player, PlayerStats stats, int amount) {
        return stats.getCorruption() >= amount
                || SkillUtil.fail(player, "Corrupção insuficiente (precisa de " + amount + ").");
    }

    private static void say(ServerPlayerEntity player, String message) {
        player.displayClientMessage(new StringTextComponent("\u00a75" + message), true);
    }

    /** Criaturas sobrenaturais (qualquer origem) perto do jogador, exceto bosses/elites muito fortes. */
    private static List<LivingEntity> nearbySupernatural(ServerPlayerEntity player, double radius) {
        return player.level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius),
                e -> e != player && e.isAlive() && SupernaturalEntities.isSupernatural(e));
    }

    private static List<LivingEntity> nearbyAbyssal(ServerPlayerEntity player, double radius) {
        return player.level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius),
                e -> e != player && e.isAlive() && e instanceof MobEntity && e instanceof ISupernaturalMob
                        && ((ISupernaturalMob) e).getSupernaturalOrigin() == SupernaturalOrigin.ABYSSAL
                        && e.getMaxHealth() < 100.0F);
    }

    /** 3. Sussurros do Abismo: revela (brilho) todas as criaturas sobrenaturais num raio de 24 blocos. */
    public static final SkillEffect SUSSURROS_DO_ABISMO = new SkillEffect() {
        @Override
        public boolean canActivate(ServerPlayerEntity player, PlayerStats stats) {
            if (nearbySupernatural(player, SUSSURROS_RAIO).isEmpty()) {
                return SkillUtil.fail(player, "Os sussurros não encontram nada por perto.");
            }
            return needCorruption(player, stats, CUSTO_SUSSURROS);
        }

        @Override
        public void onActivate(ServerPlayerEntity player, PlayerStats stats) {
            stats.removeCorruption(CUSTO_SUSSURROS);
            List<LivingEntity> found = nearbySupernatural(player, SUSSURROS_RAIO);
            for (LivingEntity e : found) {
                e.addEffect(new EffectInstance(Effects.GLOWING, SUSSURROS_GLOW_TICKS, 0, false, false));
            }
            say(player, "Os sussurros revelam " + found.size() + " criatura(s) sobrenatural(is).");
        }
    };

    /** 4. Pequeno Ritual: cura imediata + Regeneração I por 10s. */
    public static final SkillEffect PEQUENO_RITUAL = new SkillEffect() {
        @Override
        public boolean canActivate(ServerPlayerEntity player, PlayerStats stats) {
            if (player.getHealth() >= player.getMaxHealth()) {
                return SkillUtil.fail(player, "Você já está com a vida cheia.");
            }
            return needCorruption(player, stats, CUSTO_PEQUENO_RITUAL);
        }

        @Override
        public void onActivate(ServerPlayerEntity player, PlayerStats stats) {
            stats.removeCorruption(CUSTO_PEQUENO_RITUAL);
            player.heal(PEQUENO_RITUAL_CURA);
            player.addEffect(new EffectInstance(Effects.REGENERATION, PEQUENO_RITUAL_REGEN_TICKS, 0));
            say(player, "O pequeno ritual restaura suas forças.");
        }
    };

    /** 5. Sacrifício: perde 5 de vida (se tiver mais que isso), recupera 100% da Energia Abissal/Corrupção. */
    public static final SkillEffect SACRIFICIO = new SkillEffect() {
        @Override
        public boolean canActivate(ServerPlayerEntity player, PlayerStats stats) {
            return player.getHealth() > 5.0F || SkillUtil.fail(player, "Vida baixa demais para o sacrifício.");
        }

        @Override
        public void onActivate(ServerPlayerEntity player, PlayerStats stats) {
            if (player.getHealth() <= 5.0F) {
                return; // nao deixa o sacrificio matar o jogador
            }
            player.hurt(DamageSource.MAGIC, 5.0F);
            stats.setCorruption(stats.getCorruptionMax());
        }
    };

    /** 6. Corrupção Controlada: aumenta permanentemente o máximo de Energia Abissal/Corrupção em 10. */
    public static final SkillEffect CORRUPCAO_CONTROLADA = new SkillEffect() {
        @Override
        public void onUnlock(ServerPlayerEntity player, PlayerStats stats) {
            stats.addCorruptionMax(10);
        }
    };

    /**
     * 7. Ritual de Invocação: custa 15 de corrupção. Invoca 3 zumbis com 1,5x de
     * vida máxima, imunes a queimar no sol (boné de couro) e removidos após 15s.
     * Os zumbis são ALIADOS (SummonEvents): não atacam o invocador.
     */
    public static final SkillEffect RITUAL_DE_INVOCACAO = new SkillEffect() {
        @Override
        public boolean canActivate(ServerPlayerEntity player, PlayerStats stats) {
            return needCorruption(player, stats, CUSTO_INVOCACAO);
        }

        @Override
        public void onActivate(ServerPlayerEntity player, PlayerStats stats) {
            if (stats.getCorruption() < CUSTO_INVOCACAO) {
                return;
            }
            stats.removeCorruption(CUSTO_INVOCACAO);

            ServerWorld world = (ServerWorld) player.level;
            for (int i = 0; i < 3; i++) {
                ZombieEntity zombie = new ZombieEntity(world);
                zombie.moveTo(player.getX() + (i - 1), player.getY(), player.getZ() + 1, player.yRot, 0);
                ModifiableAttributeInstance health = zombie.getAttribute(Attributes.MAX_HEALTH);
                if (health != null) {
                    health.addPermanentModifier(new AttributeModifier(uuid("ritual_invocacao_vida"), "eclipse.ritual_invocacao", 0.5D, AttributeModifier.Operation.MULTIPLY_TOTAL));
                    zombie.setHealth((float) health.getValue());
                }
                zombie.setItemSlot(net.minecraft.inventory.EquipmentSlotType.HEAD, new ItemStack(Items.LEATHER_HELMET));
                SummonEvents.tag(zombie, player, 15_000L);
                world.addFreshEntity(zombie);
                SummonRegistry.schedule(zombie, System.currentTimeMillis() + 15_000L);
            }
        }
    };

    /** 8. Pacto Abissal: custa 5 de corrupção. 20s de dano/velocidade/resistência x3. */
    public static final SkillEffect PACTO_ABISSAL = new SkillEffect() {
        @Override
        public boolean canActivate(ServerPlayerEntity player, PlayerStats stats) {
            return needCorruption(player, stats, CUSTO_PACTO);
        }

        @Override
        public void onActivate(ServerPlayerEntity player, PlayerStats stats) {
            if (stats.getCorruption() < CUSTO_PACTO) {
                return;
            }
            stats.removeCorruption(CUSTO_PACTO);

            long duration = 20_000L;
            BuffManager.applyTimedMultiplier(player, Attributes.ATTACK_DAMAGE, uuid("cultistas_pacto_dano"), "eclipse.pacto.dano", 3.0D, duration);
            BuffManager.applyTimedMultiplier(player, Attributes.MOVEMENT_SPEED, uuid("cultistas_pacto_vel"), "eclipse.pacto.vel", 3.0D, duration);
            DamageReduction.applyTimed(player, "cultistas_pacto_abissal", 3.0D, duration);
        }
    };

    /**
     * 9. Ritual Maior: cura e fortalece todos os jogadores num raio de 8 blocos
     * (inclusive o próprio) - Regeneração II, Força I e Resistência I por 15s.
     */
    public static final SkillEffect RITUAL_MAIOR = new SkillEffect() {
        @Override
        public boolean canActivate(ServerPlayerEntity player, PlayerStats stats) {
            return needCorruption(player, stats, CUSTO_RITUAL_MAIOR);
        }

        @Override
        public void onActivate(ServerPlayerEntity player, PlayerStats stats) {
            if (stats.getCorruption() < CUSTO_RITUAL_MAIOR) {
                return;
            }
            stats.removeCorruption(CUSTO_RITUAL_MAIOR);

            List<PlayerEntity> allies = player.level.getEntitiesOfClass(PlayerEntity.class,
                    player.getBoundingBox().inflate(RITUAL_MAIOR_RAIO), p -> p.isAlive() && !p.isSpectator());
            for (PlayerEntity ally : allies) {
                ally.heal(RITUAL_MAIOR_CURA);
                ally.addEffect(new EffectInstance(Effects.REGENERATION, RITUAL_MAIOR_BUFF_TICKS, 1));
                ally.addEffect(new EffectInstance(Effects.DAMAGE_BOOST, RITUAL_MAIOR_BUFF_TICKS, 0));
                ally.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE, RITUAL_MAIOR_BUFF_TICKS, 0));
            }
            say(player, "O ritual maior abençoa " + allies.size() + " jogador(es).");
        }
    };

    /** 11. Invocação Superior: custa 45 de corrupção. Invoca 2 Iron Golems aliados removidos após 10s. */
    public static final SkillEffect INVOCACAO_SUPERIOR = new SkillEffect() {
        @Override
        public boolean canActivate(ServerPlayerEntity player, PlayerStats stats) {
            return needCorruption(player, stats, CUSTO_INVOCACAO_SUPERIOR);
        }

        @Override
        public void onActivate(ServerPlayerEntity player, PlayerStats stats) {
            if (stats.getCorruption() < CUSTO_INVOCACAO_SUPERIOR) {
                return;
            }
            stats.removeCorruption(CUSTO_INVOCACAO_SUPERIOR);

            ServerWorld world = (ServerWorld) player.level;
            for (int i = 0; i < 2; i++) {
                IronGolemEntity golem = new IronGolemEntity(net.minecraft.entity.EntityType.IRON_GOLEM, world);
                golem.moveTo(player.getX() + (i == 0 ? -1 : 1), player.getY(), player.getZ() + 1, player.yRot, 0);
                SummonEvents.tag(golem, player, 10_000L);
                world.addFreshEntity(golem);
                SummonRegistry.schedule(golem, System.currentTimeMillis() + 10_000L);
            }
        }
    };

    /**
     * 12. Voz do Abismo: criaturas ABISSAIS (não-boss) num raio de 16 blocos passam
     * a obedecer o Cultista por 15s: não o atacam e lutam contra os hostis próximos.
     */
    public static final SkillEffect VOZ_DO_ABISMO = new SkillEffect() {
        @Override
        public boolean canActivate(ServerPlayerEntity player, PlayerStats stats) {
            if (nearbyAbyssal(player, VOZ_RAIO).isEmpty()) {
                return SkillUtil.fail(player, "Nenhuma criatura abissal responde à sua voz.");
            }
            return needCorruption(player, stats, CUSTO_VOZ_DO_ABISMO);
        }

        @Override
        public void onActivate(ServerPlayerEntity player, PlayerStats stats) {
            if (stats.getCorruption() < CUSTO_VOZ_DO_ABISMO) {
                return;
            }
            stats.removeCorruption(CUSTO_VOZ_DO_ABISMO);

            List<LivingEntity> obedient = nearbyAbyssal(player, VOZ_RAIO);
            for (LivingEntity e : obedient) {
                SummonEvents.tag((MobEntity) e, player, VOZ_DURACAO_MILLIS);
                ((MobEntity) e).setTarget(null);
            }
            say(player, "A voz do abismo domina " + obedient.size() + " criatura(s).");
        }
    };

    /**
     * 13. Ritual do Eclipse: exige Essência do Eclipse na mão (consumida), custa
     * TODA a Corrupção e inicia o Eclipse padrão (duração definida dentro do
     * EclipseEventManager). Só funciona onde EclipseEventManager.canStart permitir
     * (Overworld).
     */
    public static final SkillEffect RITUAL_DO_ECLIPSE = new SkillEffect() {
        private ItemStack findEssence(ServerPlayerEntity player) {
            ItemStack mainHand = player.getMainHandItem();
            ItemStack offHand = player.getOffhandItem();
            if (mainHand.getItem() == com.soldierskull.eclipse.item.ModItems.ECLIPSE_ESSENCE.get()) {
                return mainHand;
            }
            if (offHand.getItem() == com.soldierskull.eclipse.item.ModItems.ECLIPSE_ESSENCE.get()) {
                return offHand;
            }
            return null;
        }

        @Override
        public boolean canActivate(ServerPlayerEntity player, PlayerStats stats) {
            if (findEssence(player) == null) {
                return SkillUtil.fail(player, "Segure a Essência do Eclipse em uma das mãos.");
            }
            if (stats.getCorruption() <= 0) {
                return SkillUtil.fail(player, "Você não tem corrupção para oferecer.");
            }
            if (!(player.level instanceof ServerWorld) || !EclipseEventManager.canStart((ServerWorld) player.level)) {
                return SkillUtil.fail(player, "O Eclipse só pode ser invocado no Overworld.");
            }
            return true;
        }

        @Override
        public void onActivate(ServerPlayerEntity player, PlayerStats stats) {
            ItemStack essenceStack = findEssence(player);
            if (essenceStack == null || stats.getCorruption() <= 0) {
                return;
            }

            essenceStack.shrink(1);
            stats.setCorruption(0); // "todos os pontos de corrupcao"

            EclipseEventManager.start((ServerWorld) player.level);
        }
    };

    private static UUID uuid(String seed) {
        return UUID.nameUUIDFromBytes(("eclipse.skill." + seed).getBytes());
    }
}