package com.soldierskull.eclipse.entity.projectile;

import com.soldierskull.eclipse.Eclipse;

import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** Projéteis próprios do mod. */
public final class ModProjectileEntities {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITIES, Eclipse.MOD_ID);

    public static final RegistryObject<EntityType<HunterArrowEntity>> HUNTER_ARROW =
            ENTITY_TYPES.register("hunter_arrow", () -> EntityType.Builder
                    .<HunterArrowEntity>of(HunterArrowEntity::new, EntityClassification.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .build(new ResourceLocation(Eclipse.MOD_ID, "hunter_arrow").toString()));

    private ModProjectileEntities() {
    }

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
