package com.soldierskull.eclipse.item;

import net.minecraft.item.Item;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Compatibilidade com mundos salvos antes das renomeações de itens: troca os ids antigos pelos novos
 * ({@code eclipse:silver} -> {@code eclipse:silver_ingot}, {@code eclipse:pure_silver} -> {@code eclipse:pure_silver_ingot}),
 * para ninguém perder itens de inventário, baús ou entidades. Pode ser removido quando não houver mais mundos antigos.
 */
@Mod.EventBusSubscriber(modid = "eclipse")
public final class ItemRemaps {

    private ItemRemaps() {
    }

    @SubscribeEvent
    public static void onMissingItems(RegistryEvent.MissingMappings<Item> event) {
        for (RegistryEvent.MissingMappings.Mapping<Item> mapping : event.getAllMappings()) {
            if (!"eclipse".equals(mapping.key.getNamespace())) {
                continue;
            }
            switch (mapping.key.getPath()) {
                case "silver":
                    mapping.remap(ModItems.SILVER_INGOT.get());
                    break;
                case "pure_silver":
                    mapping.remap(ModItems.PURE_SILVER_INGOT.get());
                    break;
                default:
                    break;
            }
        }
    }
}
