package com.runemate.bot.test;

import com.runemate.game.api.hybrid.cache.elements.*;
import com.runemate.game.api.hybrid.local.*;
import com.runemate.game.api.script.*;
import com.runemate.game.api.script.framework.*;
import java.util.*;

public class QuestDumper extends LoopingBot {

    private final Comparator<QuestDefinition> comparator = Comparator.comparing(QuestDefinition::getType)
        .thenComparing(QuestDefinition::isMembers)
        .thenComparing(QuestDefinition::getSortName);

    @Override
    public void onStart(final String... arguments) {
        var defs = QuestDefinitions.loadAll();
        defs.sort(comparator);
        for (QuestDefinition def : defs) {
            final var key = def.getDisplayName()
                .toUpperCase()
                .replace(" ", "_")
                .replaceAll("[,'.!-]", "")
                .replace("__", "_")
                .replace("&", "AND")
                .replace("RECIPE_FOR_DISASTER_", "RFD_");

            final var joiner = new StringJoiner(", ", key + "(", "),");
            joiner.add(String.valueOf(((CacheQuestDefinition) def).getRowId()));
            joiner.add(String.valueOf(def.getId()));
            joiner.add("\"" + def.getDisplayName() + "\"");
            final var progression = def.getProgressionStatus().stream().sorted().findFirst();
            progression.ifPresent(integer -> joiner.add(String.valueOf(integer)));
            joiner.add(String.valueOf(def.getCompletionStatus()));

            final var varp = Arrays.stream(VarpID.values()).filter(it -> it.name().contains(key)).findFirst().map(k -> "Varps.Known." + k.name()).orElse(null);
            final var varbit = Arrays.stream(VarbitID.values()).filter(it -> it.name().contains(key)).findFirst().map(k -> "Varbits.Known." + k.name()).orElse(null);

            if (varp != null) {
                joiner.add(varp);
            } else if (varbit != null) {
                joiner.add(varbit);
            } else {
                joiner.add("MISSING");
            }

            System.out.println(joiner);

//            System.out.println(
//                def.getDisplayName()
//                    .toUpperCase()
//                    .replace(" ", "_")
//                    .replaceAll("[,'.!-]", "")
//                    .replace("__", "_")
//                    .replace("&", "AND")
//                    .replace("RECIPE_FOR_DISASTER_", "RFD_")
//                    + "(" + ((CacheQuestDefinition) def).getRowId() + ", \"" + def.getDisplayName() + "\"),"
//            );
            Execution.delay(10);
        }
        stop("Dump complete");
    }

    @Override
    public void onLoop() {

    }
}
