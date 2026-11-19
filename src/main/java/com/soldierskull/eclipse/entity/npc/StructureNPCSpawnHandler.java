package com.soldierskull.eclipse.entity.npc;

import java.util.HashSet;
import java.util.Set;

import com.soldierskull.eclipse.entity.npc.vampire.VampireDukeNPCEntity;
import com.soldierskull.eclipse.entity.npc.werewolf.WerewolfNPCEntity;
import com.soldierskull.eclipse.world.structures.ModStructures;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobEntity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MutableBoundingBox;
import net.minecraft.world.gen.feature.structure.Structure;
import net.minecraft.world.gen.feature.structure.StructureStart;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Coloca os NPCs de Afinidade nas estruturas, no mesmo padrao do
 * {@code HunterCampSpawnHandler} (a peca .nbt nao spawna entidade sozinha):
 *   - Cemiterio ({@code cemetery})       -> Duque Vampiro
 *   - Cabana do Lobisomem ({@code werewolf_hut}) -> Lobisomem humanoide (APOSENTADO, ver ModNPCEntities.WEREWOLF_NPC_ENABLED)
 * Verifica a cada 5s se o jogador esta dentro da estrutura e, se ainda nao ha
 * o NPC la, cria um no centro. Rastreio "ja tem NPC" so em memoria.
 */
@Mod.EventBusSubscriber(modid = "eclipse")
public final class StructureNPCSpawnHandler {

    private static final int CHECK_INTERVAL_TICKS = 100;
    private static final Set<BlockPos> CEMETERIES_WITH_NPC = new HashSet<>();
    private static final Set<BlockPos> HUTS_WITH_NPC = new HashSet<>();

    private StructureNPCSpawnHandler() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level.isClientSide) {
            return;
        }
        if (event.player.tickCount % CHECK_INTERVAL_TICKS != 0) {
            return;
        }
        ServerWorld world = (ServerWorld) event.player.level;
        BlockPos playerPos = event.player.blockPosition();

        ensureNpc(world, playerPos, ModStructures.CEMETERY.get(),
                VampireDukeNPCEntity.class, ModNPCEntities.VAMPIRE_DUKE_NPC.get(), CEMETERIES_WITH_NPC);
        if (ModNPCEntities.WEREWOLF_NPC_ENABLED) {
            ensureNpc(world, playerPos, ModStructures.WEREWOLF_HUT.get(),
                    WerewolfNPCEntity.class, ModNPCEntities.WEREWOLF_NPC.get(), HUTS_WITH_NPC);
        }
    }

    /** NPC Lobisomem aposentado: impede que entre no mundo (inclusive os já salvos em mundos antigos). */
    @SubscribeEvent
    public static void onEntityJoin(net.minecraftforge.event.entity.EntityJoinWorldEvent event) {
        if (!ModNPCEntities.WEREWOLF_NPC_ENABLED && event.getEntity() instanceof WerewolfNPCEntity) {
            event.setCanceled(true);
        }
    }

    private static <T extends MobEntity> void ensureNpc(ServerWorld world, BlockPos playerPos,
                                                         Structure<?> structure, Class<T> npcClass,
                                                         EntityType<T> type, Set<BlockPos> done) {
        StructureStart<?> start = world.structureFeatureManager().getStructureAt(playerPos, false, structure);
        if (start == null || !start.isValid()) {
            return;
        }
        MutableBoundingBox box = start.getBoundingBox();
        BlockPos key = new BlockPos(box.x0, box.y0, box.z0);
        if (done.contains(key)) {
            return;
        }
        AxisAlignedBB area = new AxisAlignedBB(box.x0, box.y0, box.z0, box.x1, box.y1, box.z1);
        if (!world.getEntitiesOfClass(npcClass, area).isEmpty()) {
            done.add(key);
            return;
        }
        T npc = type.create(world);
        if (npc == null) {
            return;
        }
        int centerX = (box.x0 + box.x1) / 2;
        int centerZ = (box.z0 + box.z1) / 2;
        int surfaceY = world.getHeight(net.minecraft.world.gen.Heightmap.Type.WORLD_SURFACE_WG, centerX, centerZ);
        npc.moveTo(centerX + 0.5D, surfaceY, centerZ + 0.5D, 0.0F, 0.0F);
        npc.finalizeSpawn(world, world.getCurrentDifficultyAt(npc.blockPosition()),
                net.minecraft.entity.SpawnReason.STRUCTURE, null, null);
        world.addFreshEntity(npc);
        done.add(key);
    }
}
