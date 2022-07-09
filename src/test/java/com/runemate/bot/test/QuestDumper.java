package com.runemate.bot.test;

import com.runemate.game.api.hybrid.cache.elements.*;
import com.runemate.game.api.hybrid.local.*;
import com.runemate.game.api.script.framework.*;
import java.util.*;

public class QuestDumper extends LoopingBot {

    private final Comparator<QuestDefinition> comparator = Comparator.comparing(QuestDefinition::getType)
        .thenComparing(QuestDefinition::isMembers)
        .thenComparing(QuestDefinition::getId);

    @Override
    public void onStart(final String... arguments) {
        var defs = QuestDefinitions.loadAll();
        defs.sort(comparator);
        for (QuestDefinition def : defs) {
            System.out.println(
                def.getDisplayName()
                    .toUpperCase()
                    .replace(" ", "_")
                    .replaceAll("[,'.!-]", "")
                    .replace("__", "_")
                    .replace("&", "AND")
                    .replace("RECIPE_FOR_DISASTER_", "RFD_")
                    + "(" + ((CacheQuestDefinition) def).getCacheId() + ", \"" + def.getDisplayName() + "\"),"
            );
        }
        stop("Dump complete");
    }

    @Override
    public void onLoop() {

    }
}
