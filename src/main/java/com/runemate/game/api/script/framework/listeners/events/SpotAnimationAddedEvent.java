package com.runemate.game.api.script.framework.listeners.events;

import com.runemate.game.api.hybrid.*;
import com.runemate.game.api.hybrid.entities.*;
import lombok.*;

@Value
public class SpotAnimationAddedEvent implements EntityEvent {

    /**
     * The {@link com.runemate.game.api.script.framework.listeners.events.EntityEvent.EntityType} of the {@link Actor source}.
     */
    EntityType entityType;

    /**
     * The {@link Actor entity} for which the {@link SpotAnimation spot animation} is associated.
     */
    Actor source;

    /**
     * The {@link SpotAnimation#getId() ID} of the added {@link SpotAnimation spot animation}.
     */
    int spotAnimationId;

    /**
     * The {@link RuneScape#getCurrentCycle() game cycle} from which this {@link SpotAnimation spot animation} will be active on the actor.
     */
    int startCycle;
}
