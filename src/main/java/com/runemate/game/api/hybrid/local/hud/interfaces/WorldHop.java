package com.runemate.game.api.hybrid.local.hud.interfaces;

import com.runemate.game.api.hybrid.local.*;
import com.runemate.game.api.osrs.local.hud.interfaces.*;
import com.runemate.game.api.script.*;
import java.util.function.*;
import java.util.stream.*;

/**
 * For using the in-game world hopping interface.
 * For the lobby, see com.runemate.game.api.hybrid.local.hud.interfaces.WorldSelect
 *
 * <p>
 * <p>
 * Updates
 * 16/03/2017 - Fixed issue where RuneMate would not detect world container because of missing height value (thanks for warrior55 for debugging)
 **/
public final class WorldHop {

    /**
     * Hops to a specified world using the quick-hop
     *
     * @param worldId world to hop to eg 70
     * @return return true if successfully hop to world, false if world id is not a valid world
     */
    public static boolean hopTo(int worldId) {
        return validate(worldId) && (OSRSWorldHop.to(worldId));
    }

    /**
     * Hops to a specified world using the quick-hop
     *
     * @param worldOverview WorldOverview object to identify world by
     * @return return true if successfully hop to world, false if world id is not a valid world
     */
    public static boolean hopTo(WorldOverview worldOverview) {
        return worldOverview != null && hopTo(worldOverview.getId());
    }

    /**
     * Hops to a specified world using the quick-hop
     *
     * @param filter Predicate to identify world with
     * @return return true if successfully hop to world, false if world id is not a valid world
     */
    public static boolean hopToFirst(Predicate<WorldOverview> filter) {
        return hopTo(Worlds.newQuery().filter(filter).results().first());
    }

    /**
     * Hop to random world using filter
     *
     * @param filter {@link Predicate} to filter worlds by
     * @return if hop was successful
     */
    public static boolean hopToRandom(Predicate<WorldOverview> filter) {
        return hopTo(Worlds.newQuery().filter(filter).results().random());
    }

    /**
     * Hop to random world, true = members-only, false = free-to-play
     *
     * @param membersOnly true = members-only, false = free-to-play
     * @return if hop was successful
     */
    public static boolean hopToRandom(boolean membersOnly) {
        int current = Worlds.getCurrent();
        return hopToRandom(world -> isSafeAndUsable(world, membersOnly, current));
    }

    /**
     * If world-hop interface is open
     *
     * @return if world-hop interface is open
     */
    public static boolean isOpen() {
        return OSRSWorldHop.isOpen();
    }

    /**
     * Opens world-hop interface
     *
     * @return if world hop interface is opened or already open
     */
    public static boolean open() {
        return OSRSWorldHop.open();
    }

    private static boolean validate(int worldId) {
        return Worlds.getOverview(worldId) != null;
    }

    public static boolean close() {
        return !WorldHop.isOpen()
            || (OSRSWorldHop.close())
            && Execution.delayWhile(WorldHop::isOpen, 600, 1200);
    }

    private static boolean isSafeAndUsable(WorldOverview destination, boolean member, int current) {
        final int totalLevel = IntStream.of(Skills.getBaseLevels()).sum();
        return destination != null
            && destination.getId() != current
            && destination.isMembersOnly() == member
            && !destination.isPvpArena()
            && !destination.isSpeedrunning()
            && !destination.isTournament()
            && !destination.isLeague()
            && !destination.isLastManStanding()
            && !WorldType.isPvp(destination.getWorldType())
            && (totalLevel >= 2200) == !destination.isSkillTotal2200()
            && (totalLevel >= 2000) == !destination.isSkillTotal2000()
            && (totalLevel >= 1750) == !destination.isSkillTotal1750()
            && (totalLevel >= 1500) == !destination.isSkillTotal1500()
            && (totalLevel >= 1250) == !destination.isSkillTotal1250()
            && (totalLevel >= 750) == !destination.isSkillTotal750()
            && (totalLevel >= 500) == !destination.isSkillTotal500();
    }
}