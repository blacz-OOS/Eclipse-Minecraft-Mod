package com.soldierskull.eclipse.entity.supernatural.hispowerewolf;

import com.soldierskull.eclipse.Eclipse;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Sons do Lobisomem Hispo. Em assets/eclipse/sounds.json cada evento aponta para um som do jogo
 * (rosnado, uivo e latido de lobo em tom grave) - basta trocar por arquivos .ogg próprios lá.
 */
public class HispoSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, Eclipse.MOD_ID);

    public static final RegistryObject<SoundEvent> HISPO_AMBIENT = SOUNDS.register("entity.hispo_werewolf.ambient",
            () -> new SoundEvent(new ResourceLocation(Eclipse.MOD_ID, "entity.hispo_werewolf.ambient")));
    public static final RegistryObject<SoundEvent> HISPO_HURT = SOUNDS.register("entity.hispo_werewolf.hurt",
            () -> new SoundEvent(new ResourceLocation(Eclipse.MOD_ID, "entity.hispo_werewolf.hurt")));
    public static final RegistryObject<SoundEvent> HISPO_DEATH = SOUNDS.register("entity.hispo_werewolf.death",
            () -> new SoundEvent(new ResourceLocation(Eclipse.MOD_ID, "entity.hispo_werewolf.death")));
    public static final RegistryObject<SoundEvent> HISPO_POUNCE = SOUNDS.register("entity.hispo_werewolf.pounce",
            () -> new SoundEvent(new ResourceLocation(Eclipse.MOD_ID, "entity.hispo_werewolf.pounce")));

    public static void register(IEventBus eventBus) {
        SOUNDS.register(eventBus);
        // registra junto os sons dos demais mobs hostis (ModMobSounds), sem precisar tocar no Eclipse.java
        com.soldierskull.eclipse.entity.supernatural.ModMobSounds.register(eventBus);
    }
}
