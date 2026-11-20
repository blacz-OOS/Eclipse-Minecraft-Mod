package com.soldierskull.eclipse.world.structures;

import java.util.Random;

import com.soldierskull.eclipse.Eclipse;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MutableBoundingBox;
import net.minecraft.util.registry.DynamicRegistries;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraft.world.gen.feature.jigsaw.JigsawManager;
import net.minecraft.world.gen.feature.structure.AbstractVillagePiece;
import net.minecraft.world.gen.feature.structure.Structure;
import net.minecraft.world.gen.feature.structure.StructurePiece;
import net.minecraft.world.gen.feature.structure.StructureManager;
import net.minecraft.world.gen.feature.structure.StructureStart;
import net.minecraft.world.gen.feature.structure.VillageConfig;
import net.minecraft.world.gen.feature.template.TemplateManager;

/**
 * Base dos StructureStart do Eclipse que corrige estruturas "enterradas" e
 * "obstruidas".
 *
 * O problema: os .nbt do mod nao tem NENHUM bloco de ar, entao ao colar a
 * estrutura o terreno que ja estava dentro do volume dela (morros, pedra,
 * mato, neve) continua la - salas cheias de terra, portas bloqueadas. Alem
 * disso o Jigsaw ancora a peca 1 bloco abaixo do topo do chao, e em terreno
 * irregular a estrutura fica enterrada de um lado e flutuando do outro.
 *
 * O que esta classe faz:
 *  1. ANTES de colar as pecas, esvazia (ar) o volume de cada peca - so dentro
 *     do chunk que esta sendo gerado, entao funciona atravessando chunks.
 *  2. DEPOIS de colar (so estruturas de superficie), preenche com pedra
 *     lavrada o vao entre o chao e a base, para a estrutura nunca flutuar.
 *  3. Estruturas de superficie escolhem a altura pela MEDIA do terreno sob
 *     a pegada real da peca (ja considerando a rotacao) e sao descartadas se
 *     houver agua ou se o terreno for ingreme demais.
 *
 * Nada aqui fica salvo em campos: depois de recarregar o mundo o StructureStart
 * e reconstruido so a partir das pecas; por isso o nivel do chao e deduzido do
 * y minimo da bounding box (camada 0 do template = chao).
 */
public abstract class CarvingStart extends StructureStart<NoFeatureConfig> {

    /** Diferenca maxima de altura (max - min) sob a pegada; acima disso a estrutura nao gera. */
    protected static final int MAX_SLOPE = 6;

    /** Profundidade maxima da fundacao. */
    private static final int MAX_FOUNDATION_DEPTH = 24;

    private static final BlockState FOUNDATION = Blocks.COBBLESTONE.defaultBlockState();

    protected CarvingStart(Structure<NoFeatureConfig> structure, int chunkX, int chunkZ,
                           MutableBoundingBox box, int references, long seed) {
        super(structure, chunkX, chunkZ, box, references, seed);
    }

    /**
     * true  = estrutura subterranea (Abyssal Ruins): esvazia o volume INTEIRO de cada peca.<br>
     * false = estrutura de superficie: preserva a camada 0 (o chao) e cria fundacao.
     */
    protected abstract boolean underground();

    /**
     * Uma peca e de superficie (preserva a camada 0 e ganha fundacao)? Por padrao
     * depende de {@link #underground()}; estruturas mistas (Abyssal Ruins no
     * Overworld: entrada na superficie + poco + salas subterraneas) sobrescrevem.
     */
    protected boolean isSurfacePiece(StructurePiece piece) {
        return !underground();
    }

    /* ============================================================
     * COLOCACAO NO CHUNK
     * ============================================================ */

    @Override
    public void placeInChunk(ISeedReader world, StructureManager manager, ChunkGenerator generator,
                             Random random, MutableBoundingBox chunkBox, ChunkPos chunkPos) {
        carve(world, chunkBox);
        super.placeInChunk(world, manager, generator, random, chunkBox, chunkPos);
        buildFoundation(world, chunkBox);
    }

    private void carve(ISeedReader world, MutableBoundingBox chunkBox) {
        BlockPos.Mutable pos = new BlockPos.Mutable();

        for (StructurePiece piece : this.pieces) {
            MutableBoundingBox pb = piece.getBoundingBox();
            if (!pb.intersects(chunkBox)) {
                continue;
            }
            boolean underground = !isSurfacePiece(piece);
            int x0 = Math.max(pb.x0, chunkBox.x0);
            int x1 = Math.min(pb.x1, chunkBox.x1);
            int z0 = Math.max(pb.z0, chunkBox.z0);
            int z1 = Math.min(pb.z1, chunkBox.z1);
            // superficie: preserva a camada 0 (chao) e limpa 1 bloco extra acima do topo
            int y0 = underground ? pb.y0 : pb.y0 + 1;
            int y1 = underground ? pb.y1 : pb.y1 + 1;

            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    for (int y = y0; y <= y1; y++) {
                        pos.set(x, y, z);
                        BlockState state = world.getBlockState(pos);
                        if (!state.isAir() && state.getBlock() != Blocks.BEDROCK) {
                            world.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                        }
                    }
                }
            }
        }
    }

    private void buildFoundation(ISeedReader world, MutableBoundingBox chunkBox) {
        for (StructurePiece piece : this.pieces) {
            if (!isSurfacePiece(piece)) {
                continue;
            }
            MutableBoundingBox bb = piece.getBoundingBox();
            if (!bb.intersects(chunkBox)) {
                continue;
            }
            int ground = bb.y0; // camada 0 do template = nivel do chao
            int x0 = Math.max(bb.x0, chunkBox.x0);
            int x1 = Math.min(bb.x1, chunkBox.x1);
            int z0 = Math.max(bb.z0, chunkBox.z0);
            int z1 = Math.min(bb.z1, chunkBox.z1);
            BlockPos.Mutable pos = new BlockPos.Mutable();

            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    pos.set(x, ground, z);
                    if (world.getBlockState(pos).isAir()) {
                        continue; // sem bloco da estrutura nesta coluna (ex.: buraco do poco)
                    }
                    for (int y = ground - 1; y > 1 && ground - y <= MAX_FOUNDATION_DEPTH; y--) {
                        pos.set(x, y, z);
                        if (!isReplaceable(world.getBlockState(pos))) {
                            break;
                        }
                        world.setBlock(pos, FOUNDATION, 2);
                    }
                }
            }
        }
    }

    private static boolean isReplaceable(BlockState state) {
        Material m = state.getMaterial();
        return state.isAir()
                || !state.getFluidState().isEmpty()
                || m.isReplaceable()
                || m == Material.PLANT
                || m == Material.REPLACEABLE_PLANT
                || m == Material.LEAVES;
    }

    /**
     * Altura do chao (y do primeiro bloco livre acima dele) na coluna x,z, ou
     * {@link Integer#MIN_VALUE} se a coluna for invalida (agua, sem chao).
     * Padrao: heightmap do Overworld. Dimensoes sem ceu (Abismo) sobrescrevem.
     */
    protected int sampleGround(ChunkGenerator generator, int x, int z) {
        int floor = generator.getFirstOccupiedHeight(x, z, Heightmap.Type.OCEAN_FLOOR_WG);
        int surface = generator.getFirstOccupiedHeight(x, z, Heightmap.Type.WORLD_SURFACE_WG);
        return surface > floor ? Integer.MIN_VALUE : floor;
    }

    /* ============================================================
     * GERACAO DAS PECAS (SUPERFICIE)
     * ============================================================ */

    /**
     * Gera uma estrutura de peca unica assentada no chao. Devolve false (e
     * deixa a lista de pecas vazia, o que torna o start invalido e a
     * estrutura simplesmente nao gera ali) se houver agua ou o terreno for
     * ingreme demais.
     *
     * @param pool nome do template_pool em data/eclipse/worldgen/template_pool
     */
    protected boolean addGroundedPieces(DynamicRegistries registries, ChunkGenerator generator,
                                        TemplateManager templateManager, int chunkX, int chunkZ,
                                        String pool) {
        return addGroundedPieces(registries, generator, templateManager, chunkX, chunkZ, pool, 1, 0);
    }

    /**
     * Versao completa: {@code maxDepth} = profundidade do Jigsaw; a peca 0 e a
     * unica usada para medir o terreno e definir a altura (as demais seguem
     * junto); {@code minY} rejeita a estrutura se qualquer peca ficar abaixo.
     */
    protected boolean addGroundedPieces(DynamicRegistries registries, ChunkGenerator generator,
                                        TemplateManager templateManager, int chunkX, int chunkZ,
                                        String pool, int maxDepth, int minY) {
        int cx = (chunkX << 4) + 8;
        int cz = (chunkZ << 4) + 8;

        final ResourceLocation poolId = new ResourceLocation(Eclipse.MOD_ID, pool);
        VillageConfig config = new VillageConfig(
                () -> registries.registryOrThrow(Registry.TEMPLATE_POOL_REGISTRY).get(poolId),
                maxDepth
        );

        // Altura provisoria: depois da rotacao o y e refeito abaixo.
        JigsawManager.addPieces(
                registries, config, AbstractVillagePiece::new, generator, templateManager,
                new BlockPos(cx, 64, cz), this.pieces, this.random, false, false);

        if (this.pieces.isEmpty()) {
            return false;
        }
        this.calculateBoundingBox();
        MutableBoundingBox fp = this.pieces.get(0).getBoundingBox();

        // Amostra o terreno sob a pegada REAL (ja rotacionada) da estrutura.
        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;
        long sum = 0;
        int count = 0;
        for (int x = fp.x0; ; x = Math.min(x + 2, fp.x1)) {
            for (int z = fp.z0; ; z = Math.min(z + 2, fp.z1)) {
                int floor = sampleGround(generator, x, z);
                if (floor == Integer.MIN_VALUE) {
                    this.pieces.clear(); // agua sobre o chao / sem chao valido
                    return false;
                }
                min = Math.min(min, floor);
                max = Math.max(max, floor);
                sum += floor;
                count++;
                if (z >= fp.z1) {
                    break;
                }
            }
            if (x >= fp.x1) {
                break;
            }
        }

        if (max - min > MAX_SLOPE) {
            this.pieces.clear(); // terreno ingreme demais
            return false;
        }

        // Camada 0 do template = bloco de topo do chao (media do terreno).
        int ground = (int) Math.round((double) sum / count);
        int shift = ground - fp.y0;
        if (shift != 0) {
            for (StructurePiece piece : this.pieces) {
                piece.move(0, shift, 0);
            }
        }
        this.calculateBoundingBox();
        if (this.getBoundingBox().y0 < minY) {
            this.pieces.clear(); // subterraneo fundo demais (perto do bedrock/lava)
            return false;
        }
        return true;
    }
}
