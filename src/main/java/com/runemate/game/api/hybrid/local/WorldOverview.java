package com.runemate.game.api.hybrid.local;

import com.runemate.game.api.client.*;
import com.runemate.game.api.hybrid.*;
import com.runemate.game.api.osrs.location.*;
import com.runemate.game.api.script.annotations.*;
import java.util.*;
import org.apache.commons.lang3.*;

public interface WorldOverview {
    /**
     * Gets the world id (number)
     */
    int getId();

    EnumSet<WorldType> getWorldTypes();

    String getActivity();

    boolean isMembersOnly();

    boolean isSkillTotal500();

    boolean isSkillTotal750();

    boolean isSkillTotal1250();

    boolean isSkillTotal1500();

    boolean isSkillTotal1750();

    boolean isSkillTotal2000();

    boolean isSkillTotal2200();

    int getPopulation();

    WorldRegion getRegion();

    WorldRegionQualifier getRegionQualifier();

    @Deprecated(forRemoval = true)
    default boolean isLootShare() {
        ClientUI.showDeprecationWarning(Environment.getBot(), "WorldOverview#isLootShare()");
        return false;
    }

    @Deprecated(forRemoval = true)
    default boolean isSkillTotal2400() {
        ClientUI.showDeprecationWarning(Environment.getBot(), "WorldOverview#isSkillTotal2400()");
        return false;
    }

    @Deprecated(forRemoval = true)
    default boolean isSkillTotal2600() {
        ClientUI.showDeprecationWarning(Environment.getBot(), "WorldOverview#isSkillTotal2600()");
        return false;
    }

    @Deprecated(forRemoval = true)
    default boolean isVIP() {
        ClientUI.showDeprecationWarning(Environment.getBot(), "WorldOverview#isVIP()");
        return false;
    }

    @Deprecated(forRemoval = true)
    default boolean isLegacyOnly() {
        ClientUI.showDeprecationWarning(Environment.getBot(), "WorldOverview#isLegacyOnly()");
        return false;
    }

    @Deprecated(forRemoval = true)
    default boolean isEoCOnly() {
        ClientUI.showDeprecationWarning(Environment.getBot(), "WorldOverview#isEoCOnly()");
        return false;
    }

    /**
     * @deprecated see {@link #getWorldTypes()}
     */
    @Deprecated(forRemoval = true)
    default boolean isLeague() {
        ClientUI.showDeprecationWarning(Environment.getBot(), "WorldOverview#isLeague()");
        return false;
    }

    /**
     * @deprecated see {@link #getWorldTypes()}
     */
    @Deprecated(forRemoval = true)
    default boolean isDeadman() {
        ClientUI.showDeprecationWarning(Environment.getBot(), "WorldOverview#isDeadman()");
        return false;
    }

    /**
     * @deprecated see {@link #getWorldTypes()}
     */
    @Deprecated(forRemoval = true)
    default boolean isTournament() {
        ClientUI.showDeprecationWarning(Environment.getBot(), "WorldOverview#isTournament()");
        return false;
    }

    /**
     * @deprecated see {@link #getWorldTypes()}
     */
    @Deprecated(forRemoval = true)
    default boolean isCastleWars() {
        ClientUI.showDeprecationWarning(Environment.getBot(), "WorldOverview#isCastleWars()");
        return false;
    }

    /**
     * @deprecated see {@link #getWorldTypes()}
     */
    @Deprecated(forRemoval = true)
    default boolean isQuickChat() {
        ClientUI.showDeprecationWarning(Environment.getBot(), "WorldOverview#isQuickChat()");
        return false;
    }

    /**
     * @deprecated see {@link #getWorldTypes()}
     */
    @Deprecated(forRemoval = true)
    default boolean isPVP() {
        ClientUI.showDeprecationWarning(Environment.getBot(), "WorldOverview#isPVP()");
        return false;
    }

    /**
     * @deprecated see {@link #getWorldTypes()}
     */
    @Deprecated(forRemoval = true)
    default boolean isBounty() {
        ClientUI.showDeprecationWarning(Environment.getBot(), "WorldOverview#isBounty()");
        return false;
    }

    /**
     * @deprecated see {@link #getWorldTypes()}
     */
    @Deprecated(forRemoval = true)
    default boolean isPvpArena() {
        ClientUI.showDeprecationWarning(Environment.getBot(), "WorldOverview#isPvpArena()");
        return false;
    }

    /**
     * @deprecated see {@link #getWorldTypes()}
     */
    @Deprecated(forRemoval = true)
    default boolean isSpeedrunning() {
        ClientUI.showDeprecationWarning(Environment.getBot(), "WorldOverview#isSpeedrunning()");
        return false;
    }

    /**
     * @deprecated see {@link #getWorldTypes()}
     */
    @Deprecated(forRemoval = true)
    default boolean isHighRisk() {
        ClientUI.showDeprecationWarning(Environment.getBot(), "WorldOverview#isHighRisk()");
        return false;
    }

    /**
     * @deprecated see {@link #getWorldTypes()}
     */
    @Deprecated(forRemoval = true)
    default boolean isLastManStanding() {
        ClientUI.showDeprecationWarning(Environment.getBot(), "WorldOverview#isLastManStanding()");
        return false;
    }

    /**
     * @deprecated see {@link #getWorldTypes()}
     */
    @Deprecated(forRemoval = true)
    default boolean isFreshStart() {
        ClientUI.showDeprecationWarning(Environment.getBot(), "WorldOverview#isFreshStart()");
        return false;
    }
}
