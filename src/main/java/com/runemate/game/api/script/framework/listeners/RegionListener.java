package com.runemate.game.api.script.framework.listeners;

import com.runemate.game.api.script.framework.listeners.events.*;
import java.util.*;

/**
 * @deprecated replaced by {@link SceneListener}
 */
@Deprecated(forRemoval = true)
public interface RegionListener extends EventListener {
    @SuppressWarnings("removal")
    void onRegionLoaded(RegionLoadedEvent event);
}
