package com.runemate.game.api.osrs.entities.status;

import com.runemate.client.game.open.*;
import com.runemate.game.api.hybrid.entities.status.*;
import lombok.*;

@RequiredArgsConstructor
public final class OSRSCombatGauge implements CombatGauge {

    private final OpenCombatGauge gauge;

    @Override
    public int getMaxWidth() {
        return gauge.getMaxWidth();
    }

    @Override
    public int getCurrentWidth() {
        return gauge.getCurrentWidth();
    }

    @Override
    public boolean isValid() {
        return getPercent() != -1;
    }

    @Override
    public String toString() {
        return "CombatGauge(percent=" + getPercent() + ")";
    }
}
