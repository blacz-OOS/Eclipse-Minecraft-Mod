package com.soldierskull.eclipse.block;

import com.soldierskull.eclipse.ritual.altar.ModTileEntities;

import net.minecraft.state.properties.BedPart;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.AxisAlignedBB;

/**
 * Só existe no bloco do PÉ do caixão e serve apenas à animação da tampa (no cliente): o progresso
 * vai de 0 (aberta) a 1 (fechada) em poucos ticks quando alguém deita ou levanta. Nada é salvo nem
 * enviado: o alvo sai do próprio estado do bloco (OCCUPIED).
 */
public class CoffinTileEntity extends TileEntity implements ITickableTileEntity {

    /** Ticks que a tampa leva para fechar (6 ticks = 0,3 s). */
    private static final float STEP = 1.0F / 6.0F;

    public float prevProgress;
    public float progress;
    private boolean initialized;

    public CoffinTileEntity() {
        super(ModTileEntities.COFFIN.get());
    }

    private float target() {
        return getBlockState().getValue(CoffinBlock.OCCUPIED) ? 1.0F : 0.0F;
    }

    /** Primeira vez que aparece (carregar chunk, colocar): já começa no estado certo, sem animar. */
    public void ensureInitialized() {
        if (!this.initialized && getBlockState().hasProperty(CoffinBlock.PART)
                && getBlockState().getValue(CoffinBlock.PART) == BedPart.FOOT) {
            this.progress = this.prevProgress = target();
            this.initialized = true;
        }
    }

    @Override
    public void tick() {
        if (this.level == null || !this.level.isClientSide) {
            return;
        }
        ensureInitialized();
        this.prevProgress = this.progress;
        float target = target();
        if (this.progress < target) {
            this.progress = Math.min(target, this.progress + STEP);
        } else if (this.progress > target) {
            this.progress = Math.max(target, this.progress - STEP);
        }
    }

    /** A tampa aberta passa dos limites do bloco: sem isto ela some quando o pé do caixão sai da tela. */
    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return new AxisAlignedBB(this.worldPosition).inflate(3.0D, 2.0D, 3.0D);
    }
}
