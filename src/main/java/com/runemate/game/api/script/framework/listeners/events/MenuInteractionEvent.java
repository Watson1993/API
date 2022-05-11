package com.runemate.game.api.script.framework.listeners.events;

import com.runemate.game.api.hybrid.entities.details.*;
import com.runemate.game.api.hybrid.local.hud.*;
import lombok.*;

@Getter
@ToString(onlyExplicitlyIncluded = true)
@AllArgsConstructor
public class MenuInteractionEvent implements Event {

    @ToString.Include(rank = 5)
    private final int param1;
    @ToString.Include(rank = 6)
    private final int param2;
    @ToString.Include(rank = 4)
    private final int opcode;
    @ToString.Include(rank = 3)
    private final long param0;
    @ToString.Include(rank = 2)
    private final String action;
    @ToString.Include(rank = 1)
    private final String target;
    @ToString.Include(rank = 7)
    private final int mouseX;
    @ToString.Include(rank = 8)
    private final int mouseY;

    @Getter(lazy = true)
    private final MenuItem.Type targetType = MenuItem.Type.getByOpcode(opcode);

    @Getter(lazy = true)
    private final Interactable targetEntity = getTargetType().resolve(opcode, param0, param1, param2);

    @Deprecated
    public MenuItem.Type getType() {
        return getTargetType();
    }

    @Deprecated
    public String getOption() {
        return getAction();
    }

    @Deprecated
    public String getTitle() {
        return getTarget();
    }
}
