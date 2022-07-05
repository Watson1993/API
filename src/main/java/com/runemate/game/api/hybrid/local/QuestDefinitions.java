package com.runemate.game.api.hybrid.local;

import com.runemate.game.api.hybrid.*;
import com.runemate.game.api.hybrid.cache.configs.*;
import com.runemate.game.api.hybrid.cache.db.*;
import com.runemate.game.api.hybrid.cache.elements.*;
import java.util.*;
import java.util.function.*;

public class QuestDefinitions {

    private static final Map<Integer, Integer> QUEST_TO_ROW = new HashMap<>();

    public static QuestDefinition load(int id) {
        return loadRow(mapQuestToRow(id));
    }

    public static QuestDefinition loadRow(int id) {
        final var row = DBRows.load(id);
        return row == null ? null : rowToDefinition(row);
    }

    public static List<QuestDefinition> loadAll(final Predicate<QuestDefinition> filter) {
        final var rows = DBRows.loadAll(row -> row.getTableId() == 0);
        if (rows.isEmpty()) {
            return Collections.emptyList();
        }
        final var defs = new ArrayList<QuestDefinition>(rows.size());
        for (final DBRow row : rows) {
            var def = rowToDefinition(row);
            if (def == null) {
                continue;
            }
            if (filter == null || filter.test(def)) {
                defs.add(def);
            }
        }
        defs.trimToSize();
        return defs;
    }

    public static List<QuestDefinition> loadAll() {
        return loadAll(null);
    }

    private static CacheQuestDefinition rowToDefinition(final DBRow row) {
        var def = new CacheQuestDefinition();
        try {
            def.decode(row);
            return def;
        } catch (Exception e) {
            Environment.getLogger().warn("Error occurred when decoding QuestDefinition for row " + row.getId());
            e.printStackTrace();
        }
        return null;
    }

    private static Map<Integer, Integer> getQuestToRowMapping() {
        if (!QUEST_TO_ROW.isEmpty()) {
            return QUEST_TO_ROW;
        }
        final var index = DBTableIndexes.load(1);
        if (index == null || index.getTupleIndexes() == null || index.getTupleIndexes().isEmpty()) {
            return Collections.emptyMap();
        }
        final var mapping = index.getTupleIndexes().get(0);
        for (final var entry : mapping.entrySet()) {
            QUEST_TO_ROW.put((int) entry.getKey(), entry.getValue().get(0));
        }
        return QUEST_TO_ROW;
    }

    private static int mapQuestToRow(final int id) {
        final var index = DBTableIndexes.load(1);
        if (index != null) {
            final var mapping = index.getTupleIndexes().get(0);
            return mapping.get(id).get(0);
        }
        return -1;
    }
}
