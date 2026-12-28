package com.soldierskull.eclipse.alchemy;

import java.util.Map;
import javax.annotation.Nullable;

import com.soldierskull.eclipse.ritual.altar.AltarTileEntity;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.server.ServerWorld;

/** Utilitarios compartilhados das maquinas de alquimia. */
public final class AlchemyUtil {

    private AlchemyUtil() {
    }

    /** Altar mais proximo (ate {@code range} blocos, nos chunks vizinhos ja carregados) com poder >= {@code needed}. */
    @Nullable
    public static AltarTileEntity findAltar(ServerWorld world, BlockPos from, int needed, int range) {
        AltarTileEntity best = null;
        double bestDist = Double.MAX_VALUE;
        int cx = from.getX() >> 4;
        int cz = from.getZ() >> 4;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                Chunk chunk = world.getChunkSource().getChunkNow(cx + dx, cz + dz);
                if (chunk == null) {
                    continue;
                }
                for (Map.Entry<BlockPos, TileEntity> entry : chunk.getBlockEntities().entrySet()) {
                    if (!(entry.getValue() instanceof AltarTileEntity)) {
                        continue;
                    }
                    AltarTileEntity altar = (AltarTileEntity) entry.getValue();
                    double dist = entry.getKey().distSqr(from);
                    if (dist <= (double) range * range && altar.getRitualPower() >= needed && dist < bestDist) {
                        best = altar;
                        bestDist = dist;
                    }
                }
            }
        }
        return best;
    }
}
