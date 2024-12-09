package com.runemate.game.api.hybrid.entities;

import com.runemate.game.api.client.*;
import com.runemate.game.api.hybrid.*;
import com.runemate.game.api.hybrid.cache.configs.*;
import com.runemate.game.api.hybrid.entities.details.*;
import com.runemate.game.api.hybrid.location.*;
import com.runemate.game.api.script.annotations.*;
import org.jetbrains.annotations.*;

/**
 * An entity moving over the world-graph that is targeting an Actor
 */
public interface Projectile extends Identifiable, LocatableEntity, Rotatable, Modeled, Animable {
    /**
     * An id that can be used to identify this projectile
     *
     * @deprecated use the definition's id.
     */
    @Deprecated(forRemoval = true)
    default int getId() {
        ClientUI.showDeprecationWarning(Environment.getBot(), "Projectile#getId()");
        return getSpotAnimationId();
    }

    /**
     * The character that this projectile originated from. This information is only available on RS3
     *
     * @deprecated Never worked as intended, purpose of hook was misunderstood.
     */
    @Deprecated(forRemoval = true)
    default Actor getSource() {
        ClientUI.showDeprecationWarning(Environment.getBot(), "Projectile#getSource()");
        return null;
    }

    /**
     * The character that this projectile is targeting/attacking
     *
     * @return The character if available, otherwise null
     */
    @Nullable
    Actor getTarget();

    int getSpotAnimationId();

    @Nullable
    SpotAnimationDefinition getDefinition();

    int getLaunchCycle();

    int getImpactCycle();

    Coordinate getLaunchPosition();

    boolean hasLaunched();
}
