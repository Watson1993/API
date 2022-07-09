package com.runemate.game.api.hybrid.cache.elements;

import com.runemate.game.api.hybrid.cache.configs.*;
import com.runemate.game.api.hybrid.local.*;
import com.runemate.game.api.hybrid.location.*;
import java.util.*;
import lombok.*;
import org.jetbrains.annotations.*;

@Data
public class CacheQuestDefinition implements QuestDefinition {
    int id, cacheId;
    @Nullable
    String sortName;
    @Nullable
    String displayName;
    @Nullable
    Type type;
    boolean members;
    @Nullable
    Difficulty difficulty;
    @Nullable
    Length length;
    int releaseYear;
    @Nullable
    Coordinate startPosition;
    int rewardPoints;
    List<Integer> progressionStatus;
    int completionStatus;
    List<SkillRequirement> skillRequirements;
    List<SkillRequirement> skillRecommendations;
    List<QuestRequirement> questRequirements;
    int questPointRequirement;
    int combatLevelRequirement;
    int combatLevelRecommended;

    public CacheQuestDefinition() {
        id = -1;
        progressionStatus = new ArrayList<>();
        completionStatus = -1;
        skillRequirements = new ArrayList<>();
        skillRecommendations = new ArrayList<>();
        questRequirements = new ArrayList<>();
    }

    public void decode(DBRow row) {
        if (row == null || row.getTableId() != 0) {
            throw new IllegalArgumentException("'row' must have a tableId of 0");
        }
        final var values = row.getColumnValues();
        if (values == null || values.length < 36) {
            throw new IllegalStateException("'row' should have at least 36 values");
        }

        setId((int) readFirst(values, 0, -1));
        setCacheId(row.getId());
        setSortName((String) readFirst(values, 1, null));
        setDisplayName((String) readFirst(values, 2, null));

        var type = (int) readFirst(values, 4, -1);
        if (type != -1) {
            for (Type t : Type.values()) {
                if (t.getId() == type) {
                    setType(t);
                    break;
                }
            }
        }

        setMembers((int) readFirst(values, 5, 0) == 1);

        var difficulty = (int) readFirst(values, 6, -1);
        if (difficulty != -1) {
            for (Difficulty d : Difficulty.values()) {
                if (d.getId() == difficulty) {
                    setDifficulty(d);
                    break;
                }
            }
        }

        var length = (int) readFirst(values, 7, -1);
        if (length != -1) {
            for (Length l : Length.values()) {
                if (l.getId() == length) {
                    setLength(l);
                    break;
                }
            }
        }

        setReleaseYear((int) readFirst(values, 9, -1));

        var pos = (int) readFirst(values, 12, -1);
        if (pos != -1) {
            //x/y are inverted here, so we can't use Coordinate(int) constructor
            var y = pos & 0x3fff;
            var x = pos >> 14 & 0x3fff;
            var z = pos >> 28 & 0x3;
            setStartPosition(new Coordinate(x, y, z));
        }

        setRewardPoints((int) readFirst(values, 14, 0));

        if (values[15] != null) {
            for (int i = 0; i < values[15].length; i++) {
                progressionStatus.add((int) values[15][i]);
            }
        }

        setCompletionStatus((int) readFirst(values, 16, -1));

        if (values[20] != null) {
            for (int i = 0; i < values[20].length; i += 2) {
                var req = new SkillRequirement(Skills.getByIndex((int) values[20][i]), (int) values[20][i + 1]);
                skillRequirements.add(req);
            }
        }

        if (values[21] != null) {
            for (int i = 0; i < values[21].length; i += 2) {
                var req = new SkillRequirement(Skills.getByIndex((int) values[21][i]), (int) values[21][i + 1]);
                skillRecommendations.add(req);
            }
        }

        if (values[22] != null) {
            for (int i = 0; i < values[22].length; i++) {
                var req = new QuestRequirement(QuestDefinitions.loadByCacheId((int) values[22][i]));
                questRequirements.add(req);
            }
        }

        setQuestPointRequirement((int) readFirst(values, 23, 0));
        setCombatLevelRequirement((int) readFirst(values, 24, 0));
        setCombatLevelRecommended((int) readFirst(values, 25, 0));
    }

    private Object readFirst(Object[][] arr, int index, Object def) {
        return arr[index] == null ? def : arr[index][0];
    }
}
