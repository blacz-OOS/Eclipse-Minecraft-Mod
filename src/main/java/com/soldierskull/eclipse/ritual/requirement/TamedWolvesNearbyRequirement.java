package com.soldierskull.eclipse.ritual.requirement;

import com.soldierskull.eclipse.ritual.RitualContext;
import com.soldierskull.eclipse.ritual.RitualRequirement;

import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

import java.util.List;

/**
 * Extensão nova do motor (não um sistema paralelo - mesma interface
 * RitualRequirement de sempre): exige N lobos DOMESTICADOS dentro do
 * raio do círculo do ritual. O motor existente (RitualOfferingScanner)
 * só entende ItemEntity jogado no chão - isso aqui é o primeiro
 * requisito do mod baseado em ENTIDADE VIVA em vez de item.
 *
 * Usado pelo cultist_wolf_sacrifice (sacrifício de 5 lobos domesticados
 * por uma Cultist Mark). O raio usado é o do círculo do próprio ritual
 * (context.getRitual().getCircleSize().getRadius()), então se o ritual
 * mudar de tamanho de círculo no futuro, isso acompanha automaticamente.
 */
public class TamedWolvesNearbyRequirement implements RitualRequirement {

    private final int requiredCount;

    public TamedWolvesNearbyRequirement(int requiredCount) {
        this.requiredCount = requiredCount;
    }

    public int getRequiredCount() {
        return this.requiredCount;
    }

    @Override
    public boolean test(RitualContext context) {
        return findTamedWolves(context).size() >= this.requiredCount;
    }

    /** Usado também pelo ConsumeTamedWolvesEffect, pra escanear exatamente a mesma área. */
    public static List<WolfEntity> findTamedWolves(RitualContext context) {
        BlockPos center = context.getAltarPos();
        int radius = context.getRitual().getCircleSize().getRadius();
        AxisAlignedBB area = new AxisAlignedBB(center).inflate(radius, 2, radius);
        return context.getWorld().getEntitiesOfClass(WolfEntity.class, area, WolfEntity::isTame);
    }

    @Override
    public String describe() {
        return "Precisa de " + this.requiredCount + " lobos domesticados dentro do círculo";
    }
}
