package com.soldierskull.eclipse.entity.supernatural.ghost.ai;

import com.soldierskull.eclipse.entity.supernatural.ghost.GhostEntity;

import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.world.server.ServerWorld;

public class GhostSummonGoal extends Goal {
    private final GhostEntity ghost;
    private int cooldown;

    public GhostSummonGoal(GhostEntity ghost) {
        this.ghost = ghost;
    }

    @Override
    public boolean canUse() {
        if (this.ghost.getTarget() == null || this.ghost.isSummoned()) return false; // lacaios não invocam
        int interval = this.ghost.isEclipseActive() ? 200 : 400;
        return ++this.cooldown >= interval && this.ghost.getRandom().nextFloat() < 0.25F;
    }

    @Override
    public void start() {
        this.cooldown = 0;
        if (this.ghost.level instanceof ServerWorld) {
            ServerWorld world = (ServerWorld) this.ghost.level;
            // limite: no máximo 4 fantasmas por perto (antes a invocação era ilimitada e em cadeia)
            if (world.getEntitiesOfClass(GhostEntity.class, this.ghost.getBoundingBox().inflate(24.0D)).size() >= 4) {
                return;
            }
            GhostEntity minion = (GhostEntity) this.ghost.getType().create(world);
            if (minion != null) {
                minion.moveTo(this.ghost.getX() + 1, this.ghost.getY(), this.ghost.getZ() + 1, this.ghost.yRot, 0.0F);
                minion.finalizeSpawn(world, world.getCurrentDifficultyAt(minion.blockPosition()), SpawnReason.MOB_SUMMONED, null, null);
                minion.setSummoned(true);
                this.ghost.playSound(com.soldierskull.eclipse.entity.supernatural.ModMobSounds.GHOST_SUMMON.get(), 0.8F, 1.0F);
                minion.setTarget(this.ghost.getTarget());
                world.addFreshEntity(minion);
            }
        }
    }
}
