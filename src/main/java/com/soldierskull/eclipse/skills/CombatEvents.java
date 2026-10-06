package com.soldierskull.eclipse.skills;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.soldierskull.eclipse.item.SilverWeapon;
import com.soldierskull.eclipse.stats.PlayerStatsProvider;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Passivas de combate calculadas AO VIVO em cada golpe (sem precisar de
 * AttributeModifier) - mais simples e sem risco de ficar "preso" um
 * modificador por bug de remoção. Cobre só as skills fraseadas como
 * "reduz/aumenta O DANO" diretamente; skills fraseadas como "aumenta
 * RESISTÊNCIA em Nx" agora tambem sao REDUCAO DIRETA DE DANO (ver
 * DamageReduction): o jogador recebe 1/N do dano. Antes eram um
 * multiplicador na attribute ARMOR, que nao fazia nada sem armadura.
 *
 * Valores sem número exato no documento (ex.: bônus de "Golpe Preciso")
 * usam um placeholder claramente marcado - ajuste quando definir o
 * número real.
 */
@Mod.EventBusSubscriber(modid = "eclipse")
public class CombatEvents {

    /** Golpe Preciso: próximo golpe corpo a corpo bonificado. skillId -> epoch millis em que a janela expira. Não persistido (janela de 5s). */
    private static final Map<UUID, Long> GOLPE_PRECISO_WINDOW = new HashMap<>();
    /** PLACEHOLDER: bônus de dano do Golpe Preciso não tem valor numérico definido no documento. */
    private static final float GOLPE_PRECISO_BONUS_DAMAGE = 3.0F;

    private static final String MARK_OWNER_KEY = "eclipse_hunter_mark_owner";
    private static final String MARK_UNTIL_KEY = "eclipse_hunter_mark_until";
    /** PLACEHOLDER: "dano adicional" da Marca do Caçador nao tem valor definido. +25% nos golpes do Caçador que marcou. */
    private static final float MARK_DAMAGE_MULTIPLIER = 1.25F;
    /** Mestre Caçador (descricao): +1 de dano contra sobrenaturais e +1 de eficiencia de prata. */
    private static final float MASTER_SUPERNATURAL_BONUS = 1.0F;
    private static final float MASTER_SILVER_BONUS = 1.0F;

    public static void armGolpePreciso(UUID playerId, long windowMillis) {
        GOLPE_PRECISO_WINDOW.put(playerId, System.currentTimeMillis() + windowMillis);
    }

    /** Marca {@code target} para o Caçador {@code owner} por {@code durationMillis} (usado por Marca do Caçador). */
    public static void markTarget(LivingEntity target, UUID owner, long durationMillis) {
        target.getPersistentData().putUUID(MARK_OWNER_KEY, owner);
        target.getPersistentData().putLong(MARK_UNTIL_KEY, System.currentTimeMillis() + durationMillis);
    }

    private static boolean isMarkedBy(LivingEntity target, UUID owner) {
        return target.getPersistentData().hasUUID(MARK_OWNER_KEY)
                && owner.equals(target.getPersistentData().getUUID(MARK_OWNER_KEY))
                && System.currentTimeMillis() < target.getPersistentData().getLong(MARK_UNTIL_KEY);
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        LivingEntity victim = event.getEntityLiving();
        LivingEntity attacker = event.getSource().getEntity() instanceof LivingEntity ? (LivingEntity) event.getSource().getEntity() : null;

        // ---- Dano RECEBIDO pelo jogador (vitima) ----
        if (victim instanceof ServerPlayerEntity) {
            ServerPlayerEntity player = (ServerPlayerEntity) victim;
            player.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP).ifPresent(stats -> {
                float amount = event.getAmount();

                if (stats.hasUnlockedSkill("vampiro_sangue_espesso")) {
                    amount *= (2F / 3F); // "reduz 1/3 do dano recebido"
                }
                if (stats.hasUnlockedSkill("lobisomem_resistencia_bestial")) {
                    amount *= 0.75F;
                }

                // "Resistencia xN" (Pele de Ferro, Predador Alfa e as ativas Furia, Pacto, Fome de Sangue...):
                // reducao direta de dano. Queda no void / /kill nao sao reduzidos.
                if (event.getSource() != net.minecraft.util.DamageSource.OUT_OF_WORLD) {
                    amount = DamageReduction.reduce(amount, player.getUUID(), stats);
                }

                event.setAmount(amount);
            });
        }

        // ---- Flecha especial dos Caçadores (Munição Especial) - independe de quem atirou ter capability ----
        net.minecraft.entity.Entity directSource = event.getSource().getDirectEntity();
        if (directSource != null && directSource.getPersistentData().getBoolean("eclipse_hunter_special_arrow")
                && SupernaturalEntities.isSupernatural(victim)) {
            event.setAmount(event.getAmount() + 3.0F);
        }

        // ---- Dano CAUSADO pelo jogador (atacante) ----
        if (attacker instanceof ServerPlayerEntity) {
            ServerPlayerEntity player = (ServerPlayerEntity) attacker;
            player.getCapability(PlayerStatsProvider.PLAYER_STATS_CAP).ifPresent(stats -> {
                float amount = event.getAmount();

                if (stats.hasUnlockedSkill("lobisomem_garras_bestiais")) {
                    amount += 0.5F;
                }
                if (stats.hasUnlockedSkill("cacadores_treinamento_com_prata")
                        && player.getMainHandItem().getItem() instanceof SilverWeapon
                        && SupernaturalEntities.isSupernatural(victim)) {
                    amount *= 1.25F; // "aumenta a eficiencia" - valor nao especificado, placeholder +25%
                }
                if (stats.hasUnlockedSkill("cacadores_conhecimento_anatomico") && SupernaturalEntities.isSupernatural(victim)) {
                    amount *= 1.15F; // "+15% de dano contra criaturas sobrenaturais"
                }

                boolean master = stats.hasUnlockedSkill("cacadores_mestre_cacador");

                // Marca do Caçador: dano aumentado contra o alvo que este Caçador marcou
                if (isMarkedBy(victim, player.getUUID())) {
                    amount *= MARK_DAMAGE_MULTIPLIER;
                }

                // Mestre Caçador: +1 de dano contra sobrenaturais e +1 de eficiencia de prata (arma de prata na mao)
                if (master && SupernaturalEntities.isSupernatural(victim)) {
                    amount += MASTER_SUPERNATURAL_BONUS;
                    if (player.getMainHandItem().getItem() instanceof SilverWeapon) {
                        amount += MASTER_SILVER_BONUS;
                    }
                }

                // Golpe Preciso: so o proximo golpe CORPO A CORPO (antes qualquer dano do jogador, ate flecha, consumia a janela)
                Long window = GOLPE_PRECISO_WINDOW.get(player.getUUID());
                if (window != null && event.getSource().getDirectEntity() == player) {
                    if (System.currentTimeMillis() < window) {
                        amount += GOLPE_PRECISO_BONUS_DAMAGE;
                        GOLPE_PRECISO_WINDOW.remove(player.getUUID()); // consome no primeiro golpe, como descrito no documento
                    } else {
                        GOLPE_PRECISO_WINDOW.remove(player.getUUID());
                    }
                }

                event.setAmount(amount);

                // Regeneração Bestial: cura 1 HP ao acertar um golpe (aproximação de
                // "regenera 1 por segundo enquanto bate" - ver nota em WerewolfSkillEffects).
                if (stats.hasUnlockedSkill("lobisomem_regeneracao_bestial") && player.isAlive()) {
                    player.heal(1.0F);
                }
            });
        }
    }
}
