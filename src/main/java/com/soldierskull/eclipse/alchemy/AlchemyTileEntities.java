package com.soldierskull.eclipse.alchemy;

import com.soldierskull.eclipse.block.ModBlocks;

import net.minecraft.tileentity.TileEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** TileEntityTypes da alquimia (Caldeirao do Eclipse e, nas proximas fases, destilaria/roca). */
public final class AlchemyTileEntities {

    public static final DeferredRegister<TileEntityType<?>> TILE_ENTITIES =
            DeferredRegister.create(ForgeRegistries.TILE_ENTITIES, "eclipse");

    public static final RegistryObject<TileEntityType<EclipseCauldronTileEntity>> ECLIPSE_CAULDRON =
            TILE_ENTITIES.register("eclipse_cauldron",
                    () -> TileEntityType.Builder.of(EclipseCauldronTileEntity::new, ModBlocks.ECLIPSE_CAULDRON.get()).build(null));

    public static final RegistryObject<TileEntityType<EclipseDistilleryTileEntity>> ECLIPSE_DISTILLERY =
            TILE_ENTITIES.register("eclipse_distillery",
                    () -> TileEntityType.Builder.of(EclipseDistilleryTileEntity::new, ModBlocks.ECLIPSE_DISTILLERY.get()).build(null));

    private AlchemyTileEntities() {
    }

    public static void register(IEventBus eventBus) {
        TILE_ENTITIES.register(eventBus);
    }
}
