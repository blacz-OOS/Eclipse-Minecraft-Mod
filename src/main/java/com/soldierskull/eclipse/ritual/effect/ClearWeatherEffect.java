package com.soldierskull.eclipse.ritual.effect;

import com.soldierskull.eclipse.ritual.RitualContext;
import com.soldierskull.eclipse.ritual.RitualEffect;

/** Afasta chuva e tempestade: tempo limpo por ~20 minutos. */
public class ClearWeatherEffect implements RitualEffect {

    @Override
    public void apply(RitualContext context) {
        context.getWorld().setWeatherParameters(24000, 0, false, false);
    }
}
