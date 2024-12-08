package com.runemate.game.api.hybrid.local;

import com.runemate.client.game.open.*;

public enum Skill {
    ATTACK(0),
    DEFENCE(1),
    STRENGTH(2),
    CONSTITUTION(3),
    RANGED(4),
    PRAYER(5),
    MAGIC(6),
    COOKING(7),
    WOODCUTTING(8),
    FLETCHING(9, true),
    FISHING(10),
    FIREMAKING(11),
    CRAFTING(12),
    SMITHING(13),
    MINING(14),
    HERBLORE(15, true),
    AGILITY(16, true),
    THIEVING(17, true),
    SLAYER(18, true),
    FARMING(19, true),
    RUNECRAFTING(20, true),
    HUNTER(21, true),
    CONSTRUCTION(22, true),
    @Deprecated(forRemoval = true)
    SUMMONING(-1),
    @Deprecated(forRemoval = true)
    DUNGEONEERING(-1, 120),
    @Deprecated(forRemoval = true)
    DIVINATION(-1),
    @Deprecated(forRemoval = true)
    INVENTION(-1, 120);
    private final int index;
    private final int maxLevel;
    private final boolean eliteSkill, members;

    Skill(int index) {
        this(index, 99, false, false);
    }

    Skill(int index, boolean members) {
        this(index, 99, false, members);
    }

    Skill(int index, int maxLevel) {
        this(index, maxLevel, false, false);
    }

    Skill(int index, int maxLevel, boolean eliteSkill, boolean members) {
        this.index = index;
        this.maxLevel = maxLevel;
        this.eliteSkill = eliteSkill;
        this.members = members;
    }

    public final int getIndex() {
        return index;
    }

    public final int getMaxLevel() {
        return maxLevel;
    }

    public final int getExperience() {
        if (index == -1) {
            return 0;
        }
        return OpenSkills.getCurrentExp(index);
    }

    public final int getBaseLevel() {
        if (index == -1) {
            return 0;
        }
        return OpenSkills.getBaseLevel(index);
    }

    public final int getCurrentLevel() {
        if (index == -1) {
            return 0;
        }
        return OpenSkills.getCurrentLevel(index);
    }

    public final boolean isMembersOnly() {
        return members;
    }

    @Deprecated(forRemoval = true)
    public final boolean isEliteSkill() {
        return eliteSkill;
    }

    public final int getExperienceAsPercent() {
        return 100 - getExperienceToNextLevelAsPercent();
    }

    public final int getExperienceToNextLevel() {
        final int nextLevel = getBaseLevel() + 1;
        if (nextLevel <= maxLevel) {
            final int experienceAtNext = Skills.getExperienceAt(this, nextLevel);
            if (experienceAtNext != -1) {
                return experienceAtNext - getExperience();
            }
        }
        return -1;
    }

    public final int getExperienceToNextLevelAsPercent() {
        final int baseLevel = getBaseLevel();
        if (baseLevel == 0) {
            return 0;
        }
        final int expBetweenLevels =
            Skills.getExperienceAt(this, baseLevel + 1) - Skills.getExperienceAt(this, baseLevel);
        if (expBetweenLevels == 0) {
            return 0;
        }
        int expToNext = getExperienceToNextLevel();
        if (expToNext == -1) {
            return 0;
        }
        return (expToNext * 100) / expBetweenLevels;
    }

    @Override
    public String toString() {
        String name = name();
        return name.charAt(0) + name.substring(1).toLowerCase();
    }
}
