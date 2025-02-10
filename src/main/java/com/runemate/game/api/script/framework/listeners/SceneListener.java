package com.runemate.game.api.script.framework.listeners;

import com.runemate.game.api.script.framework.listeners.events.*;
import java.util.*;

public interface SceneListener extends EventListener {
    void onSceneUpdated(SceneUpdatedEvent event);

    default void onEntitiesHovered(HoveredEntitiesEvent event) {}
}
