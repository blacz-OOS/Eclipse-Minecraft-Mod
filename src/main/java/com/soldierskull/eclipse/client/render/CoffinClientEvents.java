package com.soldierskull.eclipse.client.render;

import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Faz o jogo carregar o modelo da tampa do caixão (não pertence a nenhum bloco/item). */
@Mod.EventBusSubscriber(modid = "eclipse", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class CoffinClientEvents {

    private CoffinClientEvents() {
    }

    @SubscribeEvent
    public static void onModelRegistry(ModelRegistryEvent event) {
        ModelLoader.addSpecialModel(CoffinRenderer.LID_MODEL);
    }
}
