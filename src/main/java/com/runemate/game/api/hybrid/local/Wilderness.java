package com.runemate.game.api.hybrid.local;

import com.runemate.game.api.hybrid.entities.details.Locatable;
import com.runemate.game.api.hybrid.location.Area;
import com.runemate.game.api.hybrid.location.Coordinate;
import com.runemate.game.api.hybrid.region.Players;
import com.runemate.game.api.hybrid.local.Varbit;
import com.runemate.game.api.hybrid.local.Varbits;
import com.runemate.game.api.hybrid.local.VarbitID;

public class Wilderness {
    private final static Area WILDERNESS_1 = new Area.Rectangular(new Coordinate(2944, 3520, 0), new Coordinate(3391, 4351, 0));
    private final static Area WILDERNESS_2 = new Area.Rectangular(new Coordinate(3008, 10112, 0), new Coordinate(3071, 10175, 0));
    private final static Area WILDERNESS_3 = new Area.Rectangular(new Coordinate(2944, 9920, 0), new Coordinate(3455, 10879, 0));

    /**
     * Ported from the logic provided in [proc,wilderness_level]()(int)
     * <p>
     * [proc,wilderness_level]()(int)
     * def_int $int0 = 0;
     * if (~inzone(0_46_55_0_0, 3_52_67_63_63, coord) = 1) {
     * $int0 = calc((coordz(coord) - 55 * 64) / 8 + 1);
     * } else if (~inzone(0_47_158_0_0, 3_47_158_63_63, coord) = 1) {
     * $int0 = calc((coordz(coord) - 155 * 64) / 8 - 1);
     * } else if (~inzone(0_46_155_0_0, 3_53_169_63_63, coord) = 1) {
     * $int0 = calc((coordz(coord) - 155 * 64) / 8 + 1);
     * }
     * return($int0);
     */
    public static short getDepth(Locatable locatable) {
        Coordinate position;
        if (locatable != null && (position = locatable.getPosition()) != null) {
            int level = 0;
            if (WILDERNESS_1.contains(position)) {
                level = (position.getY() - 55 * 64) / 8 + 1;
            } else if (WILDERNESS_2.contains(position)) {
                level = (position.getY() - 155 * 64) / 8 - 1;
            } else if (WILDERNESS_3.contains(position)) {
                level = (position.getY() - 155 * 64) / 8 + 1;
            }
            return (short) level;
        }
        return 0;
    }

    public static boolean isInWilderness() {
        Varbit varbit = Varbits.load(VarbitID.IN_WILDERNESS.getId());
        return varbit != null && varbit.getValue() == 1;
    }

    public static short getDepth() {
        return getDepth(Players.getLocal());
    }
    
}
