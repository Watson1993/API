package com.runemate.game.api.hybrid.local;

import com.runemate.game.api.hybrid.*;
import com.runemate.game.api.hybrid.cache.configs.*;
import com.runemate.game.api.hybrid.cache.elements.*;
import java.util.*;
import java.util.function.*;

public class QuestDefinitions {

    public static QuestDefinition load(int id) {
        final var row = DBRows.load(id);
        if (row != null) {
            final var def = new CacheQuestDefinition();
            try {
                def.decode(row);
            } catch (Exception e) {
                Environment.getLogger().warn("Error occurred when decoding QuestDefinition for row " + row.getId());
                e.printStackTrace();
                return null;
            }
            return def;
        }
        return null;
    }

    public static List<QuestDefinition> loadAll(final Predicate<QuestDefinition> filter) {
        final var rows = DBRows.loadAll(row -> row.getTableId() == 0);
        if (rows.isEmpty()) {
            return Collections.emptyList();
        }
        final var defs = new ArrayList<QuestDefinition>(rows.size());
        for (final DBRowDefinition row : rows) {
            var def = new CacheQuestDefinition();
            try {
                def.decode(row);
            } catch (Exception e) {
                Environment.getLogger().warn("Error occurred when decoding QuestDefinition for row " + row.getId());
                e.printStackTrace();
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
}
