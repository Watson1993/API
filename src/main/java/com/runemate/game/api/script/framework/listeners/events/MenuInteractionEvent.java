package com.runemate.game.api.script.framework.listeners.events;

import com.runemate.game.api.hybrid.entities.details.*;
import com.runemate.game.api.hybrid.local.hud.*;
import lombok.*;

@Getter
@ToString
@AllArgsConstructor
public class MenuInteractionEvent implements Event {

    private final int param1;
    private final int param2;
    @ToString.Include(rank = 4)
    private final int opcode;
    @ToString.Include(rank = 3)
    private final long param0;
    @ToString.Include(rank = 2)
    private final String action;
    @ToString.Include(rank = 1)
    private final String target;
    private final int mouseX;
    private final int mouseY;

    @Getter(lazy = true)
    @ToString.Exclude
    private final MenuItem.Type targetType = MenuItem.Type.getByOpcode(opcode);

    @Getter(lazy = true)
    @ToString.Exclude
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
