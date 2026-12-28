package com.soldierskull.eclipse.ritual.altar;

import java.util.EnumSet;
import java.util.Set;

import com.soldierskull.eclipse.block.ModBlocks;
import com.soldierskull.eclipse.ritual.Ritual;
import com.soldierskull.eclipse.ritual.RitualCategory;
import com.soldierskull.eclipse.ritual.RitualManager;
import com.soldierskull.eclipse.ritual.RitualState;

import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

/**
 * Núcleo do Abyss Altar (Bloco D) - multibloco 9×9, binário (Bloco
 * D/decisão confirmada: ou a estrutura está 100% completa, ou não
 * funciona nada). O "círculo" deste altar é a própria estrutura, não
 * chalk nem anel de pedra - {@link #isCircleValid} simplesmente
 * devolve a flag {@code linked}, calculada periodicamente em
 * {@link #tick()} (não todo tick - a estrutura não muda com
 * frequência, então o custo do scan de 81 blocos é amortizado).
 */
public class AbyssAltarCoreTileEntity extends AltarTileEntity {

    private static final int LINK_CHECK_INTERVAL_TICKS = 40; // 2s
    // Offsets (dx, dz) relativos ao core, no mesmo Y - ver leiaute no
    // documento de especificação (Bloco D).
    // Offsets (dx, dz) relativos ao core. Camadas: a FUNDACAO fica um nivel abaixo do core (o core assenta nela);
    // runas, giz e cristais dos eixos ficam em cima da fundacao (mesmo nivel do core, rentes a ela); cada pilar
    // comeca no nivel da fundacao (no chao, no lugar de um bloco de fundacao) e tem 3 blocos, com um cristal
    // carregado no topo.
    private static final int[][] PILLAR_OFFSETS = {{-3, -3}, {3, -3}, {-3, 3}, {3, 3}};
    private static final int[][] NODE_OFFSETS = {{0, -3}, {-3, 0}, {3, 0}, {0, 3}};
    private static final int[][] RUNE_OFFSETS = {{-2, -2}, {2, -2}, {-2, 2}, {2, 2}};
    private static final int[][] CHALK_OFFSETS = {{-1, 0}, {-2, 0}, {1, 0}, {2, 0}, {0, -1}, {0, -2}, {0, 1}, {0, 2}};
    private static final int PILLAR_HEIGHT = 3;
    /** Totais esperados, na ordem de {@link #scan}: fundacao, pilares, cristais, runas, giz. */
    private static final int[] TOTALS = {81, 12, 8, 4, 8};

    private boolean linked = false;
    private int linkCheckCooldown = 0;

    public AbyssAltarCoreTileEntity() {
        super(ModTileEntities.ABYSS_ALTAR_CORE.get());
    }

    @Override
    protected Set<RitualCategory> allowedCategories() {
        return EnumSet.of(RitualCategory.GENERAL, RitualCategory.ABYSSAL, RitualCategory.ECLIPSE,
                RitualCategory.ENDGAME, RitualCategory.CULTIST);
    }

    @Override
    protected int ritualPowerMax() {
        return 1000;
    }

    @Override
    protected String altarKind() {
        return "abyss";
    }

    @Override
    public boolean isCircleValid(World world, BlockPos pos, Ritual ritual) {
        return this.linked;
    }

    /** O altar do Abismo nao usa circulo: o que falta e a estrutura. */
    @Override
    public String describeCircleProblem(World world, BlockPos pos, Ritual ritual) {
        int[] counts = scan(world, pos);
        for (int i = 0; i < 5; i++) {
            if (counts[i] < TOTALS[i]) {
                return missingText(counts);
            }
        }
        return null;
    }

    public boolean isLinked() {
        return this.linked;
    }

    @Override
    public void tick() {
        if (this.level == null || this.level.isClientSide || !(this.level instanceof ServerWorld)) {
            return;
        }
        if (this.linkCheckCooldown <= 0) {
            this.linkCheckCooldown = LINK_CHECK_INTERVAL_TICKS;
            int[] counts = scan(this.level, this.getBlockPos());
            this.linked = java.util.Arrays.equals(counts, TOTALS);
        } else {
            this.linkCheckCooldown--;
        }
        RitualManager.tick(this, (ServerWorld) this.level);
    }

    /**
     * Conta as pecas certas da estrutura: {fundacao, pilares, cristais carregados, runas, giz ritualistico}.
     * Fundacao: piso 9x9 um nivel abaixo do core, completo (81 blocos, inclusive sob o core e sob os pilares).
     * Pilares: 3 blocos por coluna, apoiados sobre a fundacao (a partir do nivel do core). Cristais: 1 no topo de cada pilar + 4 nos eixos.
     * Runas: 4 nas diagonais. Giz: cruz de 2 blocos em cada eixo entre o core e os cristais (8).
     */
    private static int[] scan(World world, BlockPos core) {
        int foundation = 0;
        int pillars = 0;
        int crystals = 0;
        int runes = 0;
        int chalk = 0;
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                if (isBlock(world, core.offset(dx, -1, dz), ModBlocks.ABYSSAL_RUIN_FOUNDATION.get())) {
                    foundation++;
                }
            }
        }
        for (int[] offset : PILLAR_OFFSETS) {
            for (int height = 0; height < PILLAR_HEIGHT; height++) {
                if (isBlock(world, core.offset(offset[0], height, offset[1]), ModBlocks.ABYSSAL_PILLAR.get())) {
                    pillars++;
                }
            }
            if (isBlock(world, core.offset(offset[0], PILLAR_HEIGHT, offset[1]), ModBlocks.CHARGED_ABYSS_CRYSTAL.get())) {
                crystals++;
            }
        }
        for (int[] offset : NODE_OFFSETS) {
            if (isBlock(world, core.offset(offset[0], 0, offset[1]), ModBlocks.CHARGED_ABYSS_CRYSTAL.get())) {
                crystals++;
            }
        }
        for (int[] offset : RUNE_OFFSETS) {
            if (isBlock(world, core.offset(offset[0], 0, offset[1]), ModBlocks.ABYSSAL_RUNE.get())) {
                runes++;
            }
        }
        for (int[] offset : CHALK_OFFSETS) {
            if (isBlock(world, core.offset(offset[0], 0, offset[1]), ModBlocks.RITUAL_CHALK.get())) {
                chalk++;
            }
        }
        return new int[] {foundation, pillars, crystals, runes, chalk};
    }

    /** Texto so com o que falta. */
    private static String missingText(int[] counts) {
        String[] names = {"Fundacao", "Pilar Abissal", "Cristal Carregado", "Runa Abissal", "Giz Ritualistico"};
        StringBuilder sb = new StringBuilder("Altar do Abismo incompleto. Falta:");
        boolean first = true;
        for (int i = 0; i < names.length; i++) {
            int missing = TOTALS[i] - counts[i];
            if (missing > 0) {
                sb.append(first ? " " : ", ").append(missing).append("x ").append(names[i]);
                first = false;
            }
        }
        return sb.toString();
    }

    private static boolean isPillarCell(int dx, int dz) {
        for (int[] offset : PILLAR_OFFSETS) {
            if (offset[0] == dx && offset[1] == dz) {
                return true;
            }
        }
        return false;
    }

    private static boolean isBlock(World world, BlockPos pos, Block expected) {
        return world.getBlockState(pos).getBlock() == expected;
    }
}
