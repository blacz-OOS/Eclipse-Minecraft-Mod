package com.soldierskull.eclipse.ritual;

import com.soldierskull.eclipse.block.RitualChalkBlock;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Detecta se existe um círculo válido ao redor de um centro (o altar) -
 * NÃO é uma estrutura salva em NBT (Bloco C/#17, decisão confirmada em
 * toda a especificação): o mundo é varrido sob demanda. Só cobre o caso
 * "círculo desenhado com chalk" (Altar comum / Blood Altar); Moon Altar
 * e Abyss Altar usam a própria estrutura deles como círculo e terão sua
 * própria verificação quando forem implementados (Etapa 9).
 */
public final class RitualCircleManager {

    private RitualCircleManager() {
    }

    /**
     * Validação de um ritual: se for cumulativo, todos os anéis até o seu tamanho (branco/roxo/vermelho);
     * senão, só o anel do seu tamanho, com qualquer giz que suporte a categoria.
     */
    public static boolean isCircleValid(World world, BlockPos center, Ritual ritual) {
        if (ritual.isCumulativeRings()) {
            for (RitualRing.Tone tone : RitualRing.tonesUpTo(ritual.getCircleSize())) {
                if (!ringMatches(world, center, tone.getRadius(), tone, null)) {
                    return false;
                }
            }
            return true;
        }
        return isCircleValid(world, center, ritual.getCircleSize(), ritual.getCategory());
    }

    /**
     * Anel único (redondo) do tamanho pedido: todo bloco precisa ser um {@link RitualChalkBlock} que
     * suporte a categoria.
     */
    public static boolean isCircleValid(World world, BlockPos center, RitualCircleSize size, RitualCategory category) {
        return ringMatches(world, center, size.getRadius(), null, category);
    }

    /** Todos os blocos do anel de raio {@code radius} são giz do tom (ou da categoria) pedido. */
    private static boolean ringMatches(World world, BlockPos center, int radius, RitualRing.Tone tone, RitualCategory category) {
        BlockPos.Mutable cursor = new BlockPos.Mutable();
        for (int[] offset : RitualRing.positions(radius)) {
            cursor.set(center.getX() + offset[0], center.getY(), center.getZ() + offset[1]);
            if (!(world.getBlockState(cursor).getBlock() instanceof RitualChalkBlock)) {
                return false;
            }
            RitualChalkBlock chalk = (RitualChalkBlock) world.getBlockState(cursor).getBlock();
            if (tone != null ? chalk.getTone() != tone : !chalk.supports(category)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Variante usada pelo Moon Altar: o círculo é feito do bloco de pedra da estrutura (não de giz), com a
     * mesma geometria redonda. Ritual cumulativo exige todos os anéis até o seu tamanho; os demais, só o do seu tamanho.
     */
    public static boolean isNaturalRingValid(World world, BlockPos center, Ritual ritual, net.minecraft.block.Block ringBlock) {
        if (ritual.isCumulativeRings()) {
            for (RitualRing.Tone tone : RitualRing.tonesUpTo(ritual.getCircleSize())) {
                if (!isNaturalRingValid(world, center, tone.getRadius(), ringBlock)) {
                    return false;
                }
            }
            return true;
        }
        return isNaturalRingValid(world, center, ritual.getCircleSize().getRadius(), ringBlock);
    }

    /** Todo bloco do anel redondo de raio {@code radius} é {@code ringBlock}. */
    public static boolean isNaturalRingValid(World world, BlockPos center, int radius, net.minecraft.block.Block ringBlock) {
        BlockPos.Mutable cursor = new BlockPos.Mutable();
        for (int[] offset : RitualRing.positions(radius)) {
            cursor.set(center.getX() + offset[0], center.getY(), center.getZ() + offset[1]);
            if (world.getBlockState(cursor).getBlock() != ringBlock) {
                return false;
            }
        }
        return true;
    }
}
