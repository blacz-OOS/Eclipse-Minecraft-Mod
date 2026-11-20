package com.soldierskull.eclipse.network;

import com.soldierskull.eclipse.Eclipse;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;

/**
 * Canal próprio do Eclipse (independente do PacketHandler). Registra-se
 * sozinho no FMLCommonSetupEvent, então nenhum arquivo existente precisa mudar.
 */
public final class EclipseNetwork {

    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(Eclipse.MOD_ID, "eclipse_event"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private static boolean registered = false;

    private EclipseNetwork() { }

    public static void register() {
        if (registered) return;
        registered = true;
        CHANNEL.registerMessage(0, PacketSyncEclipse.class,
                PacketSyncEclipse::encode, PacketSyncEclipse::decode, PacketSyncEclipse::handle);
    }

    /** Avisa todos os jogadores da dimensão. endsAt = 0 significa "sem Eclipse". */
    public static void syncWorld(ServerWorld world, long endsAtGameTime) {
        CHANNEL.send(PacketDistributor.DIMENSION.with(world::dimension), new PacketSyncEclipse(endsAtGameTime));
    }

    public static void syncPlayer(ServerPlayerEntity player, long endsAtGameTime) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new PacketSyncEclipse(endsAtGameTime));
    }

    @Mod.EventBusSubscriber(modid = Eclipse.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Setup {
        @SubscribeEvent
        public static void onCommonSetup(FMLCommonSetupEvent event) {
            register();
        }
    }
}
