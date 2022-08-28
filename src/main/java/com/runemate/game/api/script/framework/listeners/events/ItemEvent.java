package com.runemate.game.api.script.framework.listeners.events;

import com.runemate.game.api.hybrid.local.hud.interfaces.*;
import lombok.*;

@Value
public class ItemEvent implements Event {
    SpriteItem item;
    int change;
    @Getter(lazy = true)
    Type type = resolveType();

    private Type resolveType() {
        if (change > 0) {
            return Type.ADDITION;
        }
        if (change < 0) {
            return Type.REMOVAL;
        }
        return Type.UNKNOWN;
    }

    public enum Type {
        ADDITION,
        REMOVAL,
        UNKNOWN
    }
}
