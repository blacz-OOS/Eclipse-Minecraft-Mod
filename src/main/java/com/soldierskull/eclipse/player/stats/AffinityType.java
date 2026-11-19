package com.soldierskull.eclipse.player.stats;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;


public enum AffinityType {

    VAMPIRIC,
    LUPINE;

    /** A afinidade oposta (vampírica <-> lupina): ganhar uma reduz a outra. */
    public AffinityType opposite() {
        return this == VAMPIRIC ? LUPINE : VAMPIRIC;
    }

    public ITextComponent getDisplayName() {
        return new TranslationTextComponent("affinity.eclipse." + this.name().toLowerCase());
    }
}