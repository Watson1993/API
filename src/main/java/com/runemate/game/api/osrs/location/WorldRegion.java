package com.runemate.game.api.osrs.location;

import com.runemate.game.api.hybrid.cache.configs.EnumDefinitions;
import com.runemate.game.api.hybrid.local.WorldOverview;
import lombok.extern.log4j.Log4j2;

@Log4j2
public enum WorldRegion {

    AMERICA("US", "USA"),
    UNITED_KINGDOM("GB", "GBR"),
    AUSTRALIA("AU", "AUS"),
    GERMANY("DE", "DEU");

    private static final int ENUM_WORLD_LOCATION = 4992;
    private static final int ENUM_LOCATION_FLAG = 1125;
    private static final int FLAG_US_WEST = 4936;
    private static final int FLAG_US_EAST = 4937;

    /**
     * ISO-3166-1 alpha-2 country code
     */
    private final String alpha2;
    /**
     * ISO-3166-1 alpha-3 country code
     */
    private final String alpha3;

    WorldRegion(final String alpha2, final String alpha3) {
        this.alpha2 = alpha2;
        this.alpha3 = alpha3;
    }

    public String getAlpha2() {
        return alpha2;
    }

    public String getAlpha3() {
        return alpha3;
    }

    public static boolean isEastUSA(WorldOverview overview) {
        if (overview.getRegion() != AMERICA) {
            return false;
        }

        return getFlag(overview) == FLAG_US_EAST;
    }

    public static boolean isWestUSA(WorldOverview overview) {
        if (overview.getRegion() != AMERICA) {
            return false;
        }
        return getFlag(overview) == FLAG_US_WEST;
    }

    private static int getFlag(WorldOverview overview) {
        try {
            var locationEnum = EnumDefinitions.load(ENUM_WORLD_LOCATION);
            var spriteEnum = EnumDefinitions.load(ENUM_LOCATION_FLAG);
            if (locationEnum == null || spriteEnum == null) {
                return -1;
            }

            var location = locationEnum.getInt(overview.getId());
            return spriteEnum.getInt(location);
        } catch (Exception ignored) {
            return -1;
        }
    }

    public static WorldRegion valueOf(int location) {
        switch (location) {
            case 0:
                return AMERICA;
            case 1:
                return UNITED_KINGDOM;
            case 3:
                return AUSTRALIA;
            case 7:
                return GERMANY;
            default:
                log.warn("Failed to resolve region from id {}", location);
                return null;
        }
    }
}
