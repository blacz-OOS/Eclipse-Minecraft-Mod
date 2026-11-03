package com.soldierskull.eclipse.skills;

import java.util.List;
import java.util.UUID;

import com.soldierskull.eclipse.entity.supernatural.SupernaturalEntities;
import com.soldierskull.eclipse.player.stats.PlayerStats;
import com.soldierskull.eclipse.skills.combat.CombatEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.entity.player.ServerPlayerEntity;

/**
 * Efeitos reais das habilidades da árvore de facção Caçadores.
 *
 * ONDE ESTAO AS PASSIVAS (nao precisam de SkillEffect proprio):
 *   - Conhecimento de Monstros, Rastreador: DetectionEvents.
 *   - Treinamento com Prata, Conhecimento Anatômico, Mestre Caçador: CombatEvents.
 *   - Marca do Caçador: aqui (efeitos) + CombatEvents (bonus de dano no alvo marcado).
 */
public final class HunterSkillEffects {

    private HunterSkillEffects() {
    }

    /** 1. Conhecimento dos Monstros: entrega o Bestiário do Caçador (ver item/bestiary). */
    public static final SkillEffect CONHECIMENTO_DE_MONSTROS = new SkillEffect() {
        @Override
        public void onUnlock(ServerPlayerEntity player, PlayerStats stats) {
            com.soldierskull.eclipse.item.bestiary.BestiaryEvents.grantBook(player);
        }
    };

    /** 6. Preparação Alquímica: ao desbloquear, concede 3 Águas Benta. A receita da Água Benta é livre para todos os jogadores. */
    public static final SkillEffect PREPARACAO_ALQUIMICA = new SkillEffect() {
        @Override
        public void onUnlock(ServerPlayerEntity player, PlayerStats stats) {
            player.addItem(new net.minecraft.item.ItemStack(com.soldierskull.eclipse.item.ModItems.HOLY_WATER.get(), 3));
        }
    };

    /**
     * 5. Armadilha de Caçador / 8. Armadilha de Prata: cria uma marca no
     * chão (partículas vermelhas) que atrai sobrenaturais num raio de 10
     * blocos e aplica Lentidão extrema por 5s quando um se aproxima -
     * ver TrapRegistry. Colocada aos pés do jogador (sem raytrace de
     * bloco, por simplicidade). As duas habilidades usam o mesmo
     * mecanismo - Armadilha de Prata era descrita com efeitos extras
     * (dano, Fraqueza) que não foram repetidos na última especificação,
     * então por ora ambas fazem a mesma coisa; avise se a de Prata deve
     * ser mais forte.
     */
    public static final SkillEffect ARMADILHA = new SkillEffect() {
        @Override
        public boolean canActivate(ServerPlayerEntity player, PlayerStats stats) {
            return TrapRegistry.canPlace((net.minecraft.world.server.ServerWorld) player.level, player.blockPosition())
                    || SkillUtil.fail(player, "Não há espaço livre aqui para a armadilha.");
        }

        @Override
        public void onActivate(ServerPlayerEntity player, PlayerStats stats) {
            TrapRegistry.place((net.minecraft.world.server.ServerWorld) player.level,
                    player.blockPosition(), 60_000L, false);
        }
    };

    /** 8. Armadilha de Prata: mesma mecanica, mais forte (Fraqueza + dano de prata ao disparar, Lentidao por mais tempo). */
    public static final SkillEffect ARMADILHA_DE_PRATA = new SkillEffect() {
        @Override
        public boolean canActivate(ServerPlayerEntity player, PlayerStats stats) {
            return TrapRegistry.canPlace((net.minecraft.world.server.ServerWorld) player.level, player.blockPosition())
                    || SkillUtil.fail(player, "Não há espaço livre aqui para a armadilha.");
        }

        @Override
        public void onActivate(ServerPlayerEntity player, PlayerStats stats) {
            TrapRegistry.place((net.minecraft.world.server.ServerWorld) player.level,
                    player.blockPosition(), 60_000L, true);
        }
    };

    /** 10. Munição Especial: concede o Arco Especial (5 de durabilidade, flechas com +3 de dano vs sobrenaturais) ao desbloquear. */
    public static final SkillEffect MUNICAO_ESPECIAL = new SkillEffect() {
        @Override
        public void onUnlock(ServerPlayerEntity player, PlayerStats stats) {
            player.addItem(new net.minecraft.item.ItemStack(com.soldierskull.eclipse.item.ModItems.HUNTER_SPECIAL_BOW.get()));
            player.addItem(new net.minecraft.item.ItemStack(com.soldierskull.eclipse.item.ModItems.HUNTER_SPECIAL_ARROW.get(), 16));
        }
    };

    /** 4. Golpe Preciso: arma uma janela de 5s em que o próximo golpe corpo a corpo recebe bônus de dano (+3 de dano - ver CombatEvents). */
    public static final SkillEffect GOLPE_PRECISO = new SkillEffect() {
        @Override
        public void onActivate(ServerPlayerEntity player, PlayerStats stats) {
            CombatEvents.armGolpePreciso(player.getUUID(), 5_000L);
        }
    };

    /**
     * 7. Marca do Caçador: versão SIMPLIFICADA - aplica Fraqueza I +
     * Lentidão I por 30s no alvo mirado (reaproveita o raytrace do
     * Vampiro). NÃO implementado: ícone visual da marca e "dano
     * aumentado dos ataques do Caçador contra o alvo marcado" (precisaria
     * de um registro de "quem está marcado por quem", não só o efeito de
     * poção).
     */
    public static final SkillEffect MARCA_DO_CACADOR = new SkillEffect() {
        @Override
        public boolean canActivate(ServerPlayerEntity player, PlayerStats stats) {
            return VampireSkillEffects.raytraceEntity(player, 8.0D) != null
                    || SkillUtil.fail(player, "Nenhum alvo na mira.");
        }

        @Override
        public void onActivate(ServerPlayerEntity player, PlayerStats stats) {
            LivingEntity target = VampireSkillEffects.raytraceEntity(player, 8.0D);
            if (target == null) {
                return;
            }
            // Mestre Caçador: "faz as marcas durarem 2x mais"
            int ticks = stats.hasUnlockedSkill("cacadores_mestre_cacador") ? 1200 : 600;
            target.addEffect(new EffectInstance(Effects.WEAKNESS, ticks, 0));
            target.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, ticks, 0));
            // "dano aumentado contra o alvo marcado": quem marcou + validade. O bonus e aplicado em CombatEvents.
            CombatEvents.markTarget(target, player.getUUID(), ticks * 50L);
            // brilho so durante a marca = o "icone visual" da marca
            target.addEffect(new EffectInstance(Effects.GLOWING, ticks, 0, false, false));
        }
    };

    /** 11. Ritual de Contenção: área de 5 blocos de raio, 10s de Lentidão II + Fraqueza I em criaturas sobrenaturais próximas (sobrenatural: ver SupernaturalEntities). */
    public static final SkillEffect RITUAL_DE_CONTENCAO = new SkillEffect() {
        @Override
        public void onActivate(ServerPlayerEntity player, PlayerStats stats) {
            List<LivingEntity> targets = player.level.getEntitiesOfClass(LivingEntity.class,
                    player.getBoundingBox().inflate(5.0D), e -> e != player && e.isAlive() && SupernaturalEntities.isSupernatural(e));
            for (LivingEntity target : targets) {
                target.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 200, 1));
                target.addEffect(new EffectInstance(Effects.WEAKNESS, 200, 0));
            }
        }
    };

    /** 13. Arsenal do Exterminador: 30s de Força IV + Resistência III. Contra sobrenaturais: +1 de dano, +2 com arma de prata ou +2 com flecha especial (ver CombatEvents). */
    public static final SkillEffect ARSENAL_DO_EXTERMINADOR = new SkillEffect() {
        @Override
        public void onActivate(ServerPlayerEntity player, PlayerStats stats) {
            player.addEffect(new EffectInstance(Effects.DAMAGE_BOOST, 600, 3));
            player.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE, 600, 2));
            CombatEvents.armArsenal(player.getUUID(), 30_000L);
        }
    };
}
