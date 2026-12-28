package com.soldierskull.eclipse.ritual.altar;


import com.soldierskull.eclipse.Eclipse;
import com.soldierskull.eclipse.ritual.RitualState;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Feedback ao mirar no altar: na tela (action bar) aparece SO o poder do altar; o que falta para concluir o
 * altar/circulo vai para o chat, uma vez a cada vez que a mensagem muda.
 */
@Mod.EventBusSubscriber(modid = Eclipse.MOD_ID)
public final class AltarOverlayHandler {

    private static final double REACH = 6.0D;
    private static final int MESSAGE_INTERVAL_TICKS = 10;

    private AltarOverlayHandler() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level.isClientSide) {
            return;
        }
        if (!(event.player instanceof ServerPlayerEntity)) {
            return;
        }
        if (event.player.tickCount % MESSAGE_INTERVAL_TICKS != 0) {
            return;
        }

        ServerPlayerEntity player = (ServerPlayerEntity) event.player;
        Vector3d eye = player.getEyePosition(1.0F);
        Vector3d end = eye.add(player.getViewVector(1.0F).scale(REACH));
        RayTraceResult result = player.level.clip(new RayTraceContext(eye, end,
                RayTraceContext.BlockMode.OUTLINE, RayTraceContext.FluidMode.NONE, player));
        TileEntity tileEntity = result instanceof BlockRayTraceResult
                ? player.level.getBlockEntity(((BlockRayTraceResult) result).getBlockPos()) : null;
        if (!(tileEntity instanceof AltarTileEntity)) {
            return;
        }
        AltarTileEntity altar = (AltarTileEntity) tileEntity;

        String bar = "Poder: " + altar.getRitualPower() + "/" + altar.getRitualPowerMax();
        if (altar.getState() == RitualState.RUNNING && altar.getActiveContext() != null) {
            bar += " - " + Math.round(altar.getActiveContext().getProgressFraction() * 100.0F) + "%";
        }
        player.displayClientMessage(new StringTextComponent(bar), true);
    }
}
