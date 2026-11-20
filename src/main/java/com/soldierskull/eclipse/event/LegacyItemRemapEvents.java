package com.soldierskull.eclipse.event;

import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Compatibilidade com mundos antigos: os itens "silver" e "pure_silver" foram
 * renomeados para "silver_ingot" e "pure_silver_ingot". Sem este remap, o Forge
 * apagaria (ou avisaria sobre) os itens antigos em baus, inventarios e receitas
 * salvas. Aqui os IDs antigos sao redirecionados para os novos.
 */
@Mod.EventBusSubscriber(modid = "eclipse")
public class LegacyItemRemapEvents {

    @SubscribeEvent
    public static void onMissingItems(RegistryEvent.MissingMappings<Item> event) {
        for (RegistryEvent.MissingMappings.Mapping<Item> mapping : event.getAllMappings()) {
            if (!"eclipse".equals(mapping.key.getNamespace())) {
                continue;
            }
            String path = mapping.key.getPath();
            String target = null;
            if ("silver".equals(path)) {
                target = "silver_ingot";
            } else if ("pure_silver".equals(path)) {
                target = "pure_silver_ingot";
            } else if (path.startsWith("pure_silver_ingot_")) {
                // armaduras que chegaram a ser registradas com "ingot" no nome
                target = "pure_silver_" + path.substring("pure_silver_ingot_".length());
            }
            if (target == null) {
                continue;
            }
            Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation("eclipse", target));
            if (item != null && item != net.minecraft.item.Items.AIR) {
                mapping.remap(item);
            }
        }
    }
}
