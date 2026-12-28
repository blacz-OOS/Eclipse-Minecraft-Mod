package com.soldierskull.eclipse.entity.supernatural;

import com.soldierskull.eclipse.Eclipse;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Sons dos mobs hostis (exceto Fantasma e Hispo, que têm GhostSounds/HispoSounds - o mesmo
 * assets/eclipse/sounds.json cobre os três).
 *
 * Cada evento "entity.<mob>.<tipo>" aponta em sounds.json para um som do jogo em tom/volume próprios,
 * com duas variações de tom sorteadas para não repetir. Para usar áudio próprio, coloque o .ogg em
 * assets/eclipse/sounds/entity/... e troque o "name" no sounds.json por "eclipse:entity/<arquivo>"
 * (sem a extensão) - o código Java não precisa mudar.
 */
public final class ModMobSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, Eclipse.MOD_ID);

    private static RegistryObject<SoundEvent> reg(String id) {
        return SOUNDS.register(id, () -> new SoundEvent(new ResourceLocation(Eclipse.MOD_ID, id)));
    }

    public static final RegistryObject<SoundEvent> GHOST_TELEPORT = reg("entity.ghost.teleport");
    public static final RegistryObject<SoundEvent> GHOST_SUMMON = reg("entity.ghost.summon");
    public static final RegistryObject<SoundEvent> VAMPIRE_AMBIENT = reg("entity.vampire.ambient");
    public static final RegistryObject<SoundEvent> VAMPIRE_HURT = reg("entity.vampire.hurt");
    public static final RegistryObject<SoundEvent> VAMPIRE_DEATH = reg("entity.vampire.death");
    public static final RegistryObject<SoundEvent> VAMPIRE_BITE = reg("entity.vampire.bite");
    public static final RegistryObject<SoundEvent> WENDIGO_AMBIENT = reg("entity.wendigo.ambient");
    public static final RegistryObject<SoundEvent> WENDIGO_HURT = reg("entity.wendigo.hurt");
    public static final RegistryObject<SoundEvent> WENDIGO_DEATH = reg("entity.wendigo.death");
    public static final RegistryObject<SoundEvent> WENDIGO_STEP = reg("entity.wendigo.step");
    public static final RegistryObject<SoundEvent> MAPINGUARI_AMBIENT = reg("entity.mapinguari.ambient");
    public static final RegistryObject<SoundEvent> MAPINGUARI_HURT = reg("entity.mapinguari.hurt");
    public static final RegistryObject<SoundEvent> MAPINGUARI_DEATH = reg("entity.mapinguari.death");
    public static final RegistryObject<SoundEvent> MAPINGUARI_STEP = reg("entity.mapinguari.step");
    public static final RegistryObject<SoundEvent> MAPINGUARI_STOMP_WINDUP = reg("entity.mapinguari.stomp_windup");
    public static final RegistryObject<SoundEvent> MAPINGUARI_STOMP = reg("entity.mapinguari.stomp");
    public static final RegistryObject<SoundEvent> MAPINGUARI_ROAR = reg("entity.mapinguari.roar");
    public static final RegistryObject<SoundEvent> BRASILIAN_WEREWOLF_AMBIENT = reg("entity.brasilian_werewolf.ambient");
    public static final RegistryObject<SoundEvent> BRASILIAN_WEREWOLF_HURT = reg("entity.brasilian_werewolf.hurt");
    public static final RegistryObject<SoundEvent> BRASILIAN_WEREWOLF_DEATH = reg("entity.brasilian_werewolf.death");
    public static final RegistryObject<SoundEvent> BRASILIAN_WEREWOLF_STEP = reg("entity.brasilian_werewolf.step");
    public static final RegistryObject<SoundEvent> BRASILIAN_WEREWOLF_STOMP_WINDUP = reg("entity.brasilian_werewolf.stomp_windup");
    public static final RegistryObject<SoundEvent> BRASILIAN_WEREWOLF_STOMP = reg("entity.brasilian_werewolf.stomp");
    public static final RegistryObject<SoundEvent> BRASILIAN_WEREWOLF_ROAR = reg("entity.brasilian_werewolf.roar");
    public static final RegistryObject<SoundEvent> ASH_GHOUL_AMBIENT = reg("entity.ash_ghoul.ambient");
    public static final RegistryObject<SoundEvent> ASH_GHOUL_HURT = reg("entity.ash_ghoul.hurt");
    public static final RegistryObject<SoundEvent> ASH_GHOUL_DEATH = reg("entity.ash_ghoul.death");
    public static final RegistryObject<SoundEvent> ASH_GHOUL_DETECT = reg("entity.ash_ghoul.detect");
    public static final RegistryObject<SoundEvent> EMBER_IMP_AMBIENT = reg("entity.ember_imp.ambient");
    public static final RegistryObject<SoundEvent> EMBER_IMP_HURT = reg("entity.ember_imp.hurt");
    public static final RegistryObject<SoundEvent> EMBER_IMP_DEATH = reg("entity.ember_imp.death");
    public static final RegistryObject<SoundEvent> EMBER_IMP_IGNITE = reg("entity.ember_imp.ignite");
    public static final RegistryObject<SoundEvent> SULFUR_HOUND_AMBIENT = reg("entity.sulfur_hound.ambient");
    public static final RegistryObject<SoundEvent> SULFUR_HOUND_HURT = reg("entity.sulfur_hound.hurt");
    public static final RegistryObject<SoundEvent> SULFUR_HOUND_DEATH = reg("entity.sulfur_hound.death");
    public static final RegistryObject<SoundEvent> SULFUR_HOUND_ALERT = reg("entity.sulfur_hound.alert");
    public static final RegistryObject<SoundEvent> DRY_BODY_AMBIENT = reg("entity.dry_body.ambient");
    public static final RegistryObject<SoundEvent> DRY_BODY_HURT = reg("entity.dry_body.hurt");
    public static final RegistryObject<SoundEvent> DRY_BODY_DEATH = reg("entity.dry_body.death");
    public static final RegistryObject<SoundEvent> MIST_GHOULIN_AMBIENT = reg("entity.mist_ghoulin.ambient");
    public static final RegistryObject<SoundEvent> MIST_GHOULIN_HURT = reg("entity.mist_ghoulin.hurt");
    public static final RegistryObject<SoundEvent> MIST_GHOULIN_DEATH = reg("entity.mist_ghoulin.death");
    public static final RegistryObject<SoundEvent> CORRUPTED_SACI_AMBIENT = reg("entity.corrupted_saci.ambient");
    public static final RegistryObject<SoundEvent> CORRUPTED_SACI_HURT = reg("entity.corrupted_saci.hurt");
    public static final RegistryObject<SoundEvent> CORRUPTED_SACI_DEATH = reg("entity.corrupted_saci.death");
    public static final RegistryObject<SoundEvent> CORRUPTED_SACI_STEAL = reg("entity.corrupted_saci.steal");
    public static final RegistryObject<SoundEvent> BLOOD_WORM_HURT = reg("entity.blood_worm.hurt");
    public static final RegistryObject<SoundEvent> BLOOD_WORM_DEATH = reg("entity.blood_worm.death");
    public static final RegistryObject<SoundEvent> BLOOD_WORM_EMERGE = reg("entity.blood_worm.emerge");
    public static final RegistryObject<SoundEvent> BLOOD_WORM_DASH = reg("entity.blood_worm.dash");
    public static final RegistryObject<SoundEvent> ABYSSAL_HAND_HURT = reg("entity.abyssal_hand.hurt");
    public static final RegistryObject<SoundEvent> ABYSSAL_HAND_DEATH = reg("entity.abyssal_hand.death");
    public static final RegistryObject<SoundEvent> ABYSSAL_HAND_GRAB = reg("entity.abyssal_hand.grab");
    public static final RegistryObject<SoundEvent> AETHER_PARASITE_AMBIENT = reg("entity.aether_parasite.ambient");
    public static final RegistryObject<SoundEvent> AETHER_PARASITE_HURT = reg("entity.aether_parasite.hurt");
    public static final RegistryObject<SoundEvent> AETHER_PARASITE_DEATH = reg("entity.aether_parasite.death");
    public static final RegistryObject<SoundEvent> AETHER_PARASITE_ATTACH = reg("entity.aether_parasite.attach");
    public static final RegistryObject<SoundEvent> VOID_OBSERVER_AMBIENT = reg("entity.void_observer.ambient");
    public static final RegistryObject<SoundEvent> VOID_OBSERVER_HURT = reg("entity.void_observer.hurt");
    public static final RegistryObject<SoundEvent> VOID_OBSERVER_DEATH = reg("entity.void_observer.death");
    public static final RegistryObject<SoundEvent> VOID_OBSERVER_CHARGE = reg("entity.void_observer.charge");
    public static final RegistryObject<SoundEvent> VOID_OBSERVER_SHOOT = reg("entity.void_observer.shoot");
    public static final RegistryObject<SoundEvent> FOREST_SPECTER_AMBIENT = reg("entity.forest_specter.ambient");
    public static final RegistryObject<SoundEvent> FOREST_SPECTER_HURT = reg("entity.forest_specter.hurt");
    public static final RegistryObject<SoundEvent> FOREST_SPECTER_DEATH = reg("entity.forest_specter.death");
    public static final RegistryObject<SoundEvent> FOREST_SPECTER_PULSE = reg("entity.forest_specter.pulse");

    private ModMobSounds() {
    }

    public static void register(IEventBus eventBus) {
        SOUNDS.register(eventBus);
    }
}
