package com.runemate.game.api.hybrid.queries;

import com.runemate.game.api.hybrid.*;
import com.runemate.game.api.hybrid.local.*;
import com.runemate.game.api.hybrid.queries.results.*;
import com.runemate.game.api.osrs.location.*;
import com.runemate.game.api.script.annotations.*;
import java.util.*;
import java.util.concurrent.*;
import lombok.*;

@CustomLog
public class WorldQueryBuilder extends QueryBuilder<WorldOverview, WorldQueryBuilder, WorldQueryResults> {

    private Boolean membersOnly;
    private Boolean lastManStanding;
    private Boolean castleWars;

    private boolean tournament;
    private boolean pvp;
    private boolean deadman;
    private boolean pvpArena;
    private boolean speedrunning;

    private List<String> activities;
    private Integer minPopulation, maxPopulation;
    private WorldRegion region;

    public WorldQueryBuilder activity(String... activity) {
        return activity(Arrays.asList(activity));
    }

    public WorldQueryBuilder activity(List<String> activity) {
        this.activities = activity;
        return get();
    }

    /**
     * Only include P2P worlds
     * <p>
     * default: F2P & P2P
     */
    public WorldQueryBuilder member() {
        this.membersOnly = true;
        return get();
    }

    /**
     * Only include F2P worlds
     * <p>
     * default: F2P & P2P
     */
    public WorldQueryBuilder free() {
        this.membersOnly = false;
        return get();
    }

    /**
     * Whether to include tournament worlds.
     * <p>
     * default: false
     */
    public WorldQueryBuilder tournament(boolean include) {
        this.tournament = include;
        if (Environment.isDevMode() && include && (deadman || pvp || pvpArena || speedrunning)) {
            log.warn("[WorldQueryBuilder] #tournament(), #deadman(), #pvp(), #pvpArena(), #speedrunning are mutually exclusive.");
        }
        return get();
    }

    /**
     * Whether to include tournament worlds.
     * <p>
     * default: either
     */
    public WorldQueryBuilder castleWars(boolean include) {
        this.castleWars = include;
        return get();
    }

    /**
     * Whether to include deadman worlds.
     * <p>
     * default: false
     */
    public WorldQueryBuilder deadman(boolean include) {
        this.deadman = include;
        if (Environment.isDevMode() && include && (pvp || pvpArena || tournament || speedrunning)) {
            log.warn("[WorldQueryBuilder] #tournament(), #deadman(), #pvp(), #pvpArena(), #speedrunning are mutually exclusive.");
        }
        return get();
    }

    /**
     * Whether to include LMS worlds.
     * <p>
     * default: either
     */
    public WorldQueryBuilder lastManStanding(boolean include) {
        this.lastManStanding = include;
        return get();
    }

    /**
     * Whether to include PVP worlds.
     * <p>
     * default: false
     */
    public WorldQueryBuilder pvp(boolean include) {
        this.pvp = include;
        if (Environment.isDevMode() && include && (deadman || pvpArena || tournament || speedrunning)) {
            log.warn("[WorldQueryBuilder] #tournament(), #deadman(), #pvp(), #pvpArena(), #speedrunning are mutually exclusive.");
        }
        return get();
    }

    /**
     * Whether to include PVP-Arena worlds.
     * <p>
     * default: false
     */
    public WorldQueryBuilder pvpArena(boolean include) {
        this.pvpArena = include;
        if (Environment.isDevMode() && include && (deadman || pvp || tournament || speedrunning)) {
            log.warn("[WorldQueryBuilder] #tournament(), #deadman(), #pvp(), #pvpArena(), #speedrunning are mutually exclusive.");
        }
        return get();
    }

    /**
     * Whether to include Speedrunning worlds.
     * <p>
     * default: false
     */
    public WorldQueryBuilder speedrunning(boolean include) {
        this.speedrunning = include;
        if (Environment.isDevMode() && include && (deadman || pvp || tournament || speedrunning)) {
            log.warn("[WorldQueryBuilder] #tournament(), #deadman(), #pvp(), #pvpArena(), #speedrunning are mutually exclusive.");
        }
        return get();
    }

    public WorldQueryBuilder region(WorldRegion region) {
        this.region = region;
        return get();
    }

    public WorldQueryBuilder minPopulation(int min) {
        this.minPopulation = min;
        return get();
    }

    public WorldQueryBuilder maxPopulation(int max) {
        this.maxPopulation = max;
        return get();
    }

    @Deprecated
    public WorldQueryBuilder selectable(boolean selectable) {
        return get();
    }

    /**
     * @deprecated RS3-only
     */
    @RS3Only
    @Deprecated
    public WorldQueryBuilder quickChat(boolean on) {
        return get();
    }

    /**
     * @deprecated RS3-only
     */
    @RS3Only
    @Deprecated
    public WorldQueryBuilder lootshare(boolean on) {
        return get();
    }

    @Override
    public WorldQueryBuilder get() {
        return this;
    }

    @Override
    public Callable<List<? extends WorldOverview>> getDefaultProvider() {
        return () -> Worlds.getLoaded().asList();
    }

    @Override
    public boolean accepts(WorldOverview overview) {
        if (activities != null) {
            boolean found = false;
            String thisActivity = overview.getActivity();
            for (String activity : activities) {
                if (activity.equals(thisActivity)) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                return false;
            }
        }
        if (membersOnly != null && membersOnly != overview.isMembersOnly()) {
            return false;
        }
        if (castleWars != null && castleWars != overview.isCastleWars()) {
            return false;
        }
        if (lastManStanding != null && lastManStanding != overview.isLastManStanding()) {
            return false;
        }
        if (tournament != overview.isTournament()) {
            return false;
        }
        if (deadman != overview.isDeadman()) {
            return false;
        }
        if (pvp != overview.isPVP()) {
            return false;
        }
        if (pvpArena != overview.isPvpArena()) {
            return false;
        }
        if (speedrunning != overview.isSpeedrunning()) {
            return false;
        }
        if (minPopulation != null && overview.getPopulation() < minPopulation) {
            return false;
        }
        if (maxPopulation != null && overview.getPopulation() > maxPopulation) {
            return false;
        }
        if (region != null && !Objects.equals(region, overview.getRegion())) {
            return false;
        }
        return super.accepts(overview);
    }

    @Override
    protected WorldQueryResults results(Collection<? extends WorldOverview> entries, ConcurrentMap<String, Object> cache) {
        return new WorldQueryResults(entries, cache);
    }
}
