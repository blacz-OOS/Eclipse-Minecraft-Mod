package com.soldierskull.eclipse.ritual.altar;

import java.util.EnumSet;
import java.util.Set;

import com.soldierskull.eclipse.block.ModBlocks;
import com.soldierskull.eclipse.ritual.Ritual;
import com.soldierskull.eclipse.ritual.RitualCategory;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Moon Altar (Bloco A/#3) - GENERAL+LUNAR+WEREWOLF, 250 de limite. Não
 * usa chalk (Bloco A/C/#17, decisão confirmada) - o círculo é o
 * próprio anel de pedra da estrutura (bloco {@code moon_altar_stone}).
 */
public class MoonAltarTileEntity extends AltarTileEntity {

    public MoonAltarTileEntity() {
        super(ModTileEntities.MOON_ALTAR.get());
    }

    @Override
    protected Set<RitualCategory> allowedCategories() {
        return EnumSet.of(RitualCategory.GENERAL, RitualCategory.LUNAR, RitualCategory.WEREWOLF);
    }

    @Override
    protected int ritualPowerMax() {
        return 250;
    }

    @Override
    protected String altarKind() {
        return "moon";
    }

    /** Fases da lua (0 = cheia ... 4 = nova) x noite: o Altar da Lua rende o dobro na lua cheia e pouco de dia. */
    private static final double[] PHASE_FACTOR = {2.0D, 1.6D, 1.0D, 0.6D, 0.4D, 0.6D, 1.0D, 1.6D};

    @Override
    protected double rechargeScale(net.minecraft.world.server.ServerWorld world) {
        long time = world.getDayTime();
        int phase = world.getMoonPhase();
        long dayTime = time % 24000L;
        boolean night = dayTime >= 13000L && dayTime <= 23000L;
        return PHASE_FACTOR[Math.floorMod(phase, 8)] * (night ? 1.0D : 0.3D);
    }

    /** Pilares (dx, dz) do circulo 11x11, espacados: 4 nos eixos, 4 nas diagonais e 8 intermediarios (16 no total). */
    public static final int[][] PILLARS = buildPillars();
    /** Altura de cada pilar, a partir do nivel do altar. */
    public static final int PILLAR_HEIGHT = 2;

    private static int[][] buildPillars() {
        int[][] base = {{5, 0}, {5, 2}, {4, 4}};
        java.util.Set<String> seen = new java.util.LinkedHashSet<>();
        java.util.List<int[]> out = new java.util.ArrayList<>();
        for (int[] b : base) {
            for (int sx = -1; sx <= 1; sx += 2) {
                for (int sz = -1; sz <= 1; sz += 2) {
                    int[][] pairs = {{sx * b[0], sz * b[1]}, {sz * b[1], sx * b[0]}};
                    for (int[] q : pairs) {
                        if (seen.add(q[0] + "," + q[1])) {
                            out.add(q);
                        }
                    }
                }
            }
        }
        return out.toArray(new int[0][]);
    }

    /** Quantos blocos da estrutura ainda faltam (0 = completa). */
    private int missingBlocks(World world, BlockPos pos) {
        int missing = 0;
        for (int[] p : PILLARS) {
            for (int h = 0; h < PILLAR_HEIGHT; h++) {
                if (world.getBlockState(pos.offset(p[0], h, p[1])).getBlock() != ModBlocks.MOON_ALTAR_STONE.get()) {
                    missing++;
                }
            }
        }
        return missing;
    }

    /** O circulo do Altar da Lua e fixo (11x11), para qualquer ritual: 16 pilares de 2 blocos de pedra lunar. */
    @Override
    public boolean isCircleValid(World world, BlockPos pos, Ritual ritual) {
        return missingBlocks(world, pos) == 0;
    }

    @Override
    public String describeCircleProblem(World world, BlockPos pos, Ritual ritual) {
        int missing = missingBlocks(world, pos);
        return missing == 0 ? null : "Altar da Lua incompleto. Faltam " + missing + " blocos de Pedra do Altar da Lua nos pilares.";
    }
}
