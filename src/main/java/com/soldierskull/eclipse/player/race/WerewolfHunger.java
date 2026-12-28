package com.soldierskull.eclipse.player.race;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.soldierskull.eclipse.client.race.ClientRaceVisuals;
import com.soldierskull.eclipse.skills.WerewolfSkillEffects;

import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.item.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.potion.Effects;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Fome do Lobisomem TRANSFORMADO (Glabro da noite, Transformação ou Forma Alfa):
 *  - a fome desce o dobro da velocidade normal do jogo;
 *  - só come carnes e peixes (crus ou assados; qualquer comida que o jogo marque como carne, mais
 *    bacalhau, salmão, peixe-tropical e baiacu); o resto é recusado. A carne crua sacia como a
 *    assada e não dá o efeito de Fome;
 *  - matar um ser vivo alimenta um pouco (2 pontos de fome, 1 se for uma criatura minúscula).
 * Fora da transformação nada disto vale.
 *
 * O dobro é feito sem mexer no jogo: toda vez que a fome/saturação cai por causa do cansaço
 * (a cada 4 de exaustão), somamos outros 4 de exaustão. As quedas causadas por esse acréscimo não
 * são contadas de novo ("pendentes").
 */
@Mod.EventBusSubscriber(modid = "eclipse")
public final class WerewolfHunger {

    private static final float EXTRA_EXHAUSTION = 4.0F;

    private static final class State {
        int food;
        float saturation;
        int pending;
    }

    private static final Map<UUID, State> STATES = new HashMap<>();

    private WerewolfHunger() {
    }

    public static boolean isTransformed(PlayerEntity player) {
        if (player.level.isClientSide) {
            return player instanceof AbstractClientPlayerEntity
                    && ClientRaceVisuals.get((AbstractClientPlayerEntity) player) != RaceVisual.NONE
                    && ClientRaceVisuals.get((AbstractClientPlayerEntity) player) != RaceVisual.VAMPIRE
                    && ClientRaceVisuals.get((AbstractClientPlayerEntity) player) != RaceVisual.GLABRO;
        }
        UUID id = player.getUUID();
        return WerewolfSkillEffects.isPartialTransformed(id) || WerewolfSkillEffects.isAlphaForm(id);
    }

    /** True se a dieta restrita (só carnes e peixes) vale agora: Glabro, Transformação ou Forma Alfa. */
    public static boolean isMeatOnly(PlayerEntity player) {
        if (player.level.isClientSide) {
            return player instanceof AbstractClientPlayerEntity
                    && ClientRaceVisuals.get((AbstractClientPlayerEntity) player) != RaceVisual.NONE
                    && ClientRaceVisuals.get((AbstractClientPlayerEntity) player) != RaceVisual.VAMPIRE;
        }
        return isTransformed(player) || WerewolfSkillEffects.isGlabro(player.getUUID());
    }

    /** Carne (a que o jogo marca como carne: boi, porco, frango, carneiro, coelho, carne podre, fígado de lobisomem...) ou peixe. */
    private static boolean isMeatOrFish(Item item) {
        if (item.getFoodProperties() != null && item.getFoodProperties().isMeat()) {
            return true;
        }
        return item == Items.COD || item == Items.SALMON || item == Items.TROPICAL_FISH || item == Items.PUFFERFISH
                || item == Items.COOKED_COD || item == Items.COOKED_SALMON;
    }

    /** Carne crua permitida -> a versão assada de que ela herda a saciedade; null se não for carne crua. */
    private static Item cookedOf(Item raw) {
        if (raw == Items.BEEF) return Items.COOKED_BEEF;
        if (raw == Items.PORKCHOP) return Items.COOKED_PORKCHOP;
        if (raw == Items.MUTTON) return Items.COOKED_MUTTON;
        if (raw == Items.CHICKEN) return Items.COOKED_CHICKEN;
        if (raw == Items.RABBIT) return Items.COOKED_RABBIT;
        return null;
    }

    // ---- fome 2x ------------------------------------------------------------

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level.isClientSide
                || !(event.player instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.player;
        State state = STATES.computeIfAbsent(player.getUUID(), id -> new State());
        int food = player.getFoodData().getFoodLevel();
        float saturation = player.getFoodData().getSaturationLevel();

        // fome 2x vale também na forma Glabro (noite); só carne crua e "matar alimenta" ficam só nas formas maiores
        if ((isTransformed(player) || WerewolfSkillEffects.isGlabro(player.getUUID())) && player.isAlive()
                && (food < state.food || saturation < state.saturation - 0.001F)) {
            if (state.pending > 0) {
                state.pending--;
            } else {
                player.causeFoodExhaustion(EXTRA_EXHAUSTION);
                state.pending++;
            }
        }
        state.food = food;
        state.saturation = saturation;
    }

    public static void clear(UUID playerId) {
        STATES.remove(playerId);
    }

    // ---- só carne crua ------------------------------------------------------

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onEatStart(LivingEntityUseItemEvent.Start event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof PlayerEntity) || !event.getItem().isEdible()
                || isMeatOrFish(event.getItem().getItem()) || !isMeatOnly((PlayerEntity) entity)) {
            return;
        }
        event.setCanceled(true);
        if (entity instanceof ServerPlayerEntity) {
            ((ServerPlayerEntity) entity).displayClientMessage(new TranslationTextComponent("message.eclipse.werewolf_only_raw"), true);
        }
    }

    /** Depois de comer a carne crua, completa até a saciedade da assada e tira o efeito de Fome. */
    @SubscribeEvent
    public static void onEatFinish(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.getEntity();
        Item raw = event.getItem().getItem();
        Item cooked = cookedOf(raw);
        if (cooked == null || !isMeatOnly(player) || raw.getFoodProperties() == null || cooked.getFoodProperties() == null) {
            return;
        }
        int extraFood = cooked.getFoodProperties().getNutrition() - raw.getFoodProperties().getNutrition();
        float extraSaturation = cooked.getFoodProperties().getNutrition() * cooked.getFoodProperties().getSaturationModifier() * 2.0F
                - raw.getFoodProperties().getNutrition() * raw.getFoodProperties().getSaturationModifier() * 2.0F;
        if (extraFood > 0) {
            player.getFoodData().eat(extraFood, Math.max(0.0F, extraSaturation) / (2.0F * extraFood));
        }
        player.removeEffect(Effects.HUNGER);
    }

    // ---- matar alimenta -----------------------------------------------------

    @SubscribeEvent
    public static void onKill(LivingDeathEvent event) {
        Entity killer = event.getSource().getEntity();
        LivingEntity victim = event.getEntityLiving();
        if (!(killer instanceof ServerPlayerEntity) || victim == killer || victim instanceof ArmorStandEntity
                || !isTransformed((ServerPlayerEntity) killer)) {
            return;
        }
        int points = victim.getMaxHealth() <= 4.0F ? 1 : 2;
        ((ServerPlayerEntity) killer).getFoodData().eat(points, 0.1F);
    }
}
