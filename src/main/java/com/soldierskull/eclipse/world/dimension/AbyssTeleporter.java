package com.soldierskull.eclipse.world.dimension;

import com.soldierskull.eclipse.block.AbyssalRiftBlock;
import com.soldierskull.eclipse.block.ModBlocks;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Direction;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.server.ServerWorld;

/**
 * Lógica de viagem do Abyssal Rift.
 *
 * - No mundo comum: o rift leva ao Abismo, nas MESMAS coordenadas X/Z
 *   (coordinate_scale 1.0). No destino é montada (uma vez) uma pequena
 *   câmara com um rift de volta; depois ela é reaproveitada.
 * - No Abismo: o rift leva de volta ao ponto de onde o jogador veio.
 *   Sair do Abismo NÃO cancela a transformação (regra confirmada).
 *
 * O ponto de retorno fica em "PlayerPersisted" (a tag que o Forge copia
 * quando o jogador morre), então sobrevive à morte.
 */
public final class AbyssTeleporter {

    private static final String PERSISTED_TAG = "PlayerPersisted";
    private static final String RETURN_TAG = "eclipse_rift_return";
    private static final String COOLDOWN_TAG = "eclipse_rift_cooldown";

    /** Ticks de espera entre duas viagens (evita ir e voltar sem parar). */
    private static final long COOLDOWN_TICKS = 100L;

    /** Abismo de ceu aberto (altura 256): a camara de chegada fica na SUPERFICIE, nunca abaixo do nivel do mar. */
    private static final int MIN_FLOOR_Y = 64;
    private static final int MAX_FLOOR_Y = 235;
    private static final int RIFT_SCAN_TOP = 250;

    private AbyssTeleporter() {
    }

    public static void useRift(ServerPlayerEntity player, BlockPos riftPos, BlockState riftState) {
        long now = player.level.getGameTime();
        CompoundNBT data = player.getPersistentData();
        if (now < data.getLong(COOLDOWN_TAG)) {
            // Enquanto estiver dentro do portal, mantém o cooldown vivo
            // (igual ao Nether: só reativa depois de sair e esperar).
            data.putLong(COOLDOWN_TAG, now + 20L);
            return;
        }
        data.putLong(COOLDOWN_TAG, now + COOLDOWN_TICKS);

        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }

        if (player.level.dimension().equals(ModDimensions.ABYSS)) {
            // A saida fica sempre aberta, para ninguem ficar preso se o Eclipse acabar la dentro.
            leaveAbyss(player, server);
        } else {
            // A entrada so funciona durante o evento Eclipse.
            if (!(player.level instanceof ServerWorld)
                    || !com.soldierskull.eclipse.event.eclipse.EclipseEventManager.isActive((ServerWorld) player.level)) {
                player.displayClientMessage(new StringTextComponent(
                        "\u00a75A fenda est\u00e1 adormecida... ela s\u00f3 se abre durante o Eclipse."), true);
                return;
            }
            enterAbyss(player, server, riftPos, riftState);
        }
    }

    /* ============================================================
     * IDA
     * ============================================================ */

    private static void enterAbyss(ServerPlayerEntity player, MinecraftServer server, BlockPos riftPos,
                                   BlockState riftState) {
        ServerWorld abyss = server.getLevel(ModDimensions.ABYSS);
        if (abyss == null) {
            player.displayClientMessage(new StringTextComponent(
                    "A fenda estremece, mas nada responde... (a dimensao do Abismo nao foi carregada)"), true);
            return;
        }

        saveReturnPoint(player, riftPos, riftState);

        int cx = riftPos.getX();
        int cz = riftPos.getZ();
        abyss.getChunk(cx >> 4, cz >> 4); // gera/carrega o chunk de destino

        int originY = findExistingRiftOrigin(abyss, cx, cz);
        if (originY < 0) {
            originY = buildArrivalChamber(abyss, cx, cz);
        }

        // 2 blocos "na frente" do rift de volta (lado +Z do plano em X).
        teleport(player, abyss, cx + 0.5D, originY, cz + 2.5D, 180.0F);
        player.displayClientMessage(new StringTextComponent("Voce atravessa a fenda e o Abismo te engole..."), true);
    }

    /** Procura, na coluna do destino, um rift ja construido (retorna a altura "origem" da câmara ou -1). */
    private static int findExistingRiftOrigin(ServerWorld abyss, int x, int z) {
        BlockPos.Mutable pos = new BlockPos.Mutable();
        for (int y = 2; y < RIFT_SCAN_TOP; y++) {
            pos.set(x, y, z);
            if (abyss.getBlockState(pos).getBlock() == ModBlocks.ABYSSAL_RIFT.get()) {
                // o rift de baixo fica em origin+1 (ver buildArrivalChamber)
                return y - 1;
            }
        }
        return -1;
    }

    /**
     * Monta a câmara de chegada e devolve a altura "origem" (primeiro bloco
     * de ar acima do piso). Mesmo desenho do abyssal_rift.nbt: base de
     * obsidiana chorosa, colunas laterais e travessa no topo, 3 blocos de
     * fenda no meio.
     */
    private static int buildArrivalChamber(ServerWorld abyss, int cx, int cz) {
        int floorY = findFloorY(abyss, cx, cz);
        int originY = floorY + 1;

        BlockPos.Mutable p = new BlockPos.Mutable();

        // limpa o volume e refaz o piso (7x7)
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                p.set(cx + dx, floorY, cz + dz);
                abyss.setBlock(p, Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), 3);
                // fundacao: terreno irregular/agua nao deixa o piso flutuando
                for (int dy = 1; dy <= 10; dy++) {
                    p.set(cx + dx, floorY - dy, cz + dz);
                    BlockState below = abyss.getBlockState(p);
                    if (below.isAir() || !below.getFluidState().isEmpty()) {
                        abyss.setBlock(p, Blocks.STONE_BRICKS.defaultBlockState(), 3);
                    } else {
                        break;
                    }
                }
                for (int dy = 0; dy <= 6; dy++) {
                    p.set(cx + dx, originY + dy, cz + dz);
                    abyss.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }

        // Mesmas alturas do abyssal_rift.nbt, onde o piso e a camada 0 (y0 = floorY):
        // base em y1 (= originY), colunas y1..y5, travessa em y5, fenda em y2..y4.
        BlockState obsidian = Blocks.CRYING_OBSIDIAN.defaultBlockState();
        abyss.setBlock(new BlockPos(cx, originY, cz), obsidian, 3);
        for (int dy = 0; dy <= 4; dy++) {
            abyss.setBlock(new BlockPos(cx - 1, originY + dy, cz), obsidian, 3);
            abyss.setBlock(new BlockPos(cx + 1, originY + dy, cz), obsidian, 3);
        }
        abyss.setBlock(new BlockPos(cx, originY + 4, cz), obsidian, 3);

        BlockState rift = ModBlocks.ABYSSAL_RIFT.get().defaultBlockState()
                .setValue(AbyssalRiftBlock.AXIS, Direction.Axis.X);
        for (int dy = 1; dy <= 3; dy++) {
            abyss.setBlock(new BlockPos(cx, originY + dy, cz), rift, 3);
        }
        return originY;
    }

    /**
     * Piso da camara: a superficie do terreno (heightmap, ignorando folhas), com minimo acima do nivel do
     * mar (se a coluna for agua/pantano, a camara fica numa plataforma acima da agua).
     */
    private static int findFloorY(ServerWorld abyss, int x, int z) {
        int top = abyss.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
        return Math.max(MIN_FLOOR_Y, Math.min(MAX_FLOOR_Y, top - 1));
    }

    /* ============================================================
     * VOLTA
     * ============================================================ */

    private static void leaveAbyss(ServerPlayerEntity player, MinecraftServer server) {
        CompoundNBT ret = player.getPersistentData().getCompound(PERSISTED_TAG).getCompound(RETURN_TAG);

        ServerWorld target = null;
        if (ret.contains("Dim")) {
            ResourceLocation dimId = ResourceLocation.tryParse(ret.getString("Dim"));
            if (dimId != null) {
                target = server.getLevel(RegistryKey.create(Registry.DIMENSION_REGISTRY, dimId));
            }
        }

        if (target == null || !ret.contains("X")) {
            // sem ponto salvo: usa a cama/spawn do jogador, ou o spawn do mundo
            ServerWorld spawnWorld = server.getLevel(player.getRespawnDimension());
            if (spawnWorld == null) {
                spawnWorld = server.overworld();
            }
            BlockPos spawn = player.getRespawnPosition();
            if (spawn == null) {
                spawn = spawnWorld.getSharedSpawnPos();
            }
            teleport(player, spawnWorld, spawn.getX() + 0.5D, spawn.getY() + 0.1D, spawn.getZ() + 0.5D, player.yRot);
        } else {
            double x = ret.getDouble("X");
            double z = ret.getDouble("Z");
            teleport(player, target, x, findFreeY(target, x, ret.getDouble("Y"), z), z, ret.getFloat("Yaw"));
        }
        player.displayClientMessage(new StringTextComponent("Voce cai de volta no mundo comum."), true);
    }

    /**
     * Salva um ponto seguro 2 blocos à frente do rift (do lado do plano
     * em que o jogador estava), para que ele não reapareça dentro do portal.
     */
    private static void saveReturnPoint(ServerPlayerEntity player, BlockPos riftPos, BlockState riftState) {
        Direction.Axis axis = riftState.getValue(AbyssalRiftBlock.AXIS);

        // normal do plano: se o plano corre em X, o jogador atravessa em Z (e vice-versa)
        double px = player.getX();
        double pz = player.getZ();
        double nx = 0, nz = 0;
        if (axis == Direction.Axis.X) {
            nz = pz >= riftPos.getZ() + 0.5D ? 1 : -1;
        } else {
            nx = px >= riftPos.getX() + 0.5D ? 1 : -1;
        }

        // pé do jogador: base do rift (o rift mais baixo fica a 2 blocos do chão da estrutura)
        int footY = riftPos.getY();
        BlockPos.Mutable probe = new BlockPos.Mutable();
        World world = player.level;
        while (footY > 1) {
            probe.set(riftPos.getX(), footY - 1, riftPos.getZ());
            if (world.getBlockState(probe).getBlock() == ModBlocks.ABYSSAL_RIFT.get()) {
                footY--;
            } else {
                break;
            }
        }
        // a fenda comeca 2 blocos acima do chao (camada 0 = chao, camada 1 = base de obsidiana,
        // fenda a partir da camada 2); o jogador fica em pe sobre o chao, na camada 1 (footY - 1)
        double ty = footY - 1.0D;

        CompoundNBT ret = new CompoundNBT();
        ret.putString("Dim", player.level.dimension().location().toString());
        ret.putDouble("X", riftPos.getX() + 0.5D + nx * 2.0D);
        ret.putDouble("Y", ty);
        ret.putDouble("Z", riftPos.getZ() + 0.5D + nz * 2.0D);
        // de costas para o rift (yaw 0 = sul, 90 = oeste, 180 = norte, -90 = leste)
        ret.putFloat("Yaw", nz > 0 ? 0.0F : (nz < 0 ? 180.0F : (nx > 0 ? -90.0F : 90.0F)));

        CompoundNBT persisted = player.getPersistentData().getCompound(PERSISTED_TAG);
        persisted.put(RETURN_TAG, ret);
        player.getPersistentData().put(PERSISTED_TAG, persisted);
    }

    /** Sobe até achar 2 blocos livres (terreno pode ter mudado desde a ida); no máximo 8 blocos. */
    private static double findFreeY(ServerWorld world, double x, double y, double z) {
        BlockPos.Mutable pos = new BlockPos.Mutable();
        int bx = (int) Math.floor(x);
        int bz = (int) Math.floor(z);
        int by = (int) Math.floor(y);
        for (int i = 0; i <= 8; i++) {
            pos.set(bx, by + i, bz);
            boolean feet = world.getBlockState(pos).getCollisionShape(world, pos).isEmpty();
            pos.set(bx, by + i + 1, bz);
            boolean head = world.getBlockState(pos).getCollisionShape(world, pos).isEmpty();
            if (feet && head) {
                return by + i;
            }
        }
        return y;
    }

    private static void teleport(ServerPlayerEntity player, ServerWorld world, double x, double y, double z, float yaw) {
        player.fallDistance = 0.0F;
        player.teleportTo(world, x, y, z, yaw, player.xRot);
    }
}
