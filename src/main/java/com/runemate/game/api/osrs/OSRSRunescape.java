package com.runemate.game.api.osrs;

import com.runemate.client.game.open.*;
import com.runemate.game.api.hybrid.*;
import com.runemate.game.api.hybrid.entities.*;
import com.runemate.game.api.hybrid.local.*;
import com.runemate.game.api.hybrid.local.hud.interfaces.*;
import com.runemate.game.api.hybrid.region.*;
import com.runemate.game.api.osrs.local.hud.interfaces.*;
import com.runemate.game.api.script.*;
import java.util.regex.*;
import lombok.extern.log4j.*;

@Log4j2
public final class OSRSRunescape {
    private static final int LOGOUT_WIDGET = 182;

    private OSRSRunescape() {
    }

    /**
     * Also known as getGameState
     */

    public static int getEngineState() {
        return OpenClient.getEngineState();
    }


    public static int getLoginState() {
        return OpenClient.getLoginState();
    }


    public static String getServerResponseMessage() {
        return OpenClient.getServerResponseMessage();
    }

    public static boolean isLoggedIn() {
        Player avatar;
        int state = getEngineState();
        return state == RuneScape.EngineState.LOADING_REGION.getValue()
            || state == RuneScape.EngineState.SESSION_LOADED.getValue()
            && (avatar = Players.getLocal()) != null
            && avatar.getModel() != null;
    }

    public static boolean logout() {
        if (!isLoggedIn()) {
            return true;
        }
        log.info("Logging out");
        if (ControlPanelTab.LOGOUT.open()) {
            InterfaceComponent button =
                Interfaces.newQuery().containers(LOGOUT_WIDGET).types(InterfaceComponent.Type.LABEL)
                    .grandchildren(false).texts("Click here to logout").results().first();
            if (button == null || !button.isVisible()) {
                button = Interfaces.newQuery().containers(69).actions("Logout").results().first();
            }
            if (button != null && button.isVisible() && button.click()) {
                final WorldOverview wo = Worlds.getCurrentOverview();

                if (wo != null && wo.getWorldTypes().contains(WorldType.DEADMAN)) {
                    return Execution.delayUntil(
                        () -> !isLoggedIn(),
                        () -> !Interfaces.newQuery()
                            .types(InterfaceComponent.Type.LABEL)
                            .containers(228)
                            .texts(Pattern.compile("There (is|are) [0-9] second(s)* remaining before you can logout..."))
                            .grandchildren(false)
                            .results().isEmpty(),
                        1250, 2000);
                } else {
                    return Execution.delayUntil(() -> !isLoggedIn(), 1250, 2000);
                }
            }
        }
        return false;
    }
}
