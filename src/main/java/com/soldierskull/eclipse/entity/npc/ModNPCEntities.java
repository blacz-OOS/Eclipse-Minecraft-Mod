package com.soldierskull.eclipse.entity.npc;

import com.soldierskull.eclipse.Eclipse;
import com.soldierskull.eclipse.entity.npc.cultist.CultistNPCEntity;
import com.soldierskull.eclipse.entity.npc.hunter.HunterNPCEntity;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** Registro dos NPCs atmosféricos das estruturas (Fase 13 - Hunter Camp e Abyssal Shrine). */
@Mod.EventBusSubscriber(modid = Eclipse.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModNPCEntities {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITIES, Eclipse.MOD_ID);

    public static final RegistryObject<EntityType<HunterNPCEntity>> HUNTER_NPC =
            ENTITY_TYPES.register("hunter_npc", () -> EntityType.Builder
                    .of(HunterNPCEntity::new, EntityClassification.CREATURE)
                    .sized(0.6F, 1.95F)
                    .build(new ResourceLocation(Eclipse.MOD_ID, "hunter_npc").toString()));

    public static final RegistryObject<EntityType<CultistNPCEntity>> CULTIST_NPC =
            ENTITY_TYPES.register("cultist_npc", () -> EntityType.Builder
                    .of(CultistNPCEntity::new, EntityClassification.CREATURE)
                    .sized(0.6F, 1.95F)
                    .build(new ResourceLocation(Eclipse.MOD_ID, "cultist_npc").toString()));

    /** Duque Vampiro: so conversa com Afinidade Vampirica >= 15. */
    public static final RegistryObject<EntityType<com.soldierskull.eclipse.entity.npc.vampire.VampireDukeNPCEntity>> VAMPIRE_DUKE_NPC =
            ENTITY_TYPES.register("vampire_duke_npc", () -> EntityType.Builder
                    .of(com.soldierskull.eclipse.entity.npc.vampire.VampireDukeNPCEntity::new, EntityClassification.CREATURE)
                    .sized(0.6F, 1.95F)
                    .build(new ResourceLocation(Eclipse.MOD_ID, "vampire_duke_npc").toString()));

    /**
     * O NPC Lobisomem foi APOSENTADO (as missões de lobisomem agora chegam por memória, ver WerewolfMemory).
     * Entidade, modelo, renderer, diálogo e ovo ficam guardados para uso futuro; com {@code false} ele não
     * nasce mais nas cabanas e os já existentes em mundos salvos somem ao carregar.
     * Para reativar: troque para {@code true}.
     */
    public static final boolean WEREWOLF_NPC_ENABLED = false;

    /** Lobisomem humanoide (aposentado - ver WEREWOLF_NPC_ENABLED): so conversa com Afinidade Lupina >= 15. */
    public static final RegistryObject<EntityType<com.soldierskull.eclipse.entity.npc.werewolf.WerewolfNPCEntity>> WEREWOLF_NPC =
            ENTITY_TYPES.register("werewolf_npc", () -> EntityType.Builder
                    .of(com.soldierskull.eclipse.entity.npc.werewolf.WerewolfNPCEntity::new, EntityClassification.CREATURE)
                    .sized(0.6F, 1.95F)
                    .build(new ResourceLocation(Eclipse.MOD_ID, "werewolf_npc").toString()));

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }

    @SubscribeEvent
    public static void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
        event.put(HUNTER_NPC.get(), HunterNPCEntity.createAttributes().build());
        event.put(CULTIST_NPC.get(), CultistNPCEntity.createAttributes().build());
        event.put(VAMPIRE_DUKE_NPC.get(), com.soldierskull.eclipse.entity.npc.vampire.VampireDukeNPCEntity.createAttributes().build());
        event.put(WEREWOLF_NPC.get(), com.soldierskull.eclipse.entity.npc.werewolf.WerewolfNPCEntity.createAttributes().build());
    }
}
