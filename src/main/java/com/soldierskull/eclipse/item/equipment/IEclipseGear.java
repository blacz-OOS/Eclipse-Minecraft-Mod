package com.soldierskull.eclipse.item.equipment;

/**
 * Marca uma ferramenta, arma ou peca de armadura feita de um material de
 * minerio do Eclipse. {@link EquipmentEffects} usa isto para descobrir o
 * material (e portanto o efeito especial) sem comparar classes concretas.
 */
public interface IEclipseGear {

    EclipseMaterial getEclipseMaterial();
}
