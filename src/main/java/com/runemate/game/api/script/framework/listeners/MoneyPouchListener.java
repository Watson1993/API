package com.runemate.game.api.script.framework.listeners;

import com.runemate.game.api.script.framework.listeners.events.*;
import java.util.*;

@Deprecated(forRemoval = true)
public interface MoneyPouchListener extends EventListener {

    void onContentsChanged(MoneyPouchEvent event);
}
