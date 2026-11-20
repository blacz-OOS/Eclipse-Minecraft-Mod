package com.soldierskull.eclipse.ritual.effect;

import com.soldierskull.eclipse.event.eclipse.EclipseEventManager;
import com.soldierskull.eclipse.ritual.RitualContext;
import com.soldierskull.eclipse.ritual.RitualEffect;

/**
 * Dispara o evento Eclipse manualmente (ritual exclusivo do Abyss Altar).
 * A duração é sempre EclipseBalance.DEFAULT_DURATION_TICKS (15 min).
 */
public class TriggerEclipseEffect implements RitualEffect {

    public TriggerEclipseEffect() {
    }

    /** Compatibilidade com o RitualRegistry antigo. O valor é ignorado. */
    @Deprecated
    public TriggerEclipseEffect(long ignoredDuration) {
        this();
    }

    @Override
    public void apply(RitualContext context) {
        EclipseEventManager.start(context.getWorld());
    }
}
