package com.soldierskull.eclipse.entity.supernatural.brasilianwerewolf;

import java.util.UUID;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.storage.WorldSavedData;

/**
 * Estado persistente do Brasilian Werewolf: quem é o boss vivo (só pode existir um por vez no
 * mundo) e o sorteio do Eclipse em andamento (1 chance em 7 por Eclipse).
 */
public class BrasilianWerewolfData extends WorldSavedData {

    public static final String DATA_NAME = "eclipse_brasilian_werewolf";

    private UUID bossId;
    private boolean inEclipse;
    private boolean eclipseWon;
    private boolean eclipseSpawned;

    public BrasilianWerewolfData() {
        super(DATA_NAME);
    }

    public static BrasilianWerewolfData get(ServerWorld world) {
        return world.getServer().overworld().getDataStorage().computeIfAbsent(BrasilianWerewolfData::new, DATA_NAME);
    }

    @Override
    public void load(CompoundNBT tag) {
        this.bossId = tag.hasUUID("BossId") ? tag.getUUID("BossId") : null;
        this.inEclipse = tag.getBoolean("InEclipse");
        this.eclipseWon = tag.getBoolean("EclipseWon");
        this.eclipseSpawned = tag.getBoolean("EclipseSpawned");
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        if (this.bossId != null) {
            tag.putUUID("BossId", this.bossId);
        }
        tag.putBoolean("InEclipse", this.inEclipse);
        tag.putBoolean("EclipseWon", this.eclipseWon);
        tag.putBoolean("EclipseSpawned", this.eclipseSpawned);
        return tag;
    }

    public UUID getBossId() { return this.bossId; }
    public void setBossId(UUID id) { this.bossId = id; this.setDirty(); }
    public boolean isInEclipse() { return this.inEclipse; }
    public boolean isEclipseWon() { return this.eclipseWon; }
    public boolean isEclipseSpawned() { return this.eclipseSpawned; }
    public void setEclipseSpawned(boolean v) { this.eclipseSpawned = v; this.setDirty(); }

    public void beginEclipse(boolean won) {
        this.inEclipse = true;
        this.eclipseWon = won;
        this.eclipseSpawned = false;
        this.setDirty();
    }

    public void endEclipse() {
        this.inEclipse = false;
        this.eclipseWon = false;
        this.eclipseSpawned = false;
        this.setDirty();
    }
}
