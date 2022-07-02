package com.runemate.bot.test;

import com.runemate.game.api.hybrid.cache.configs.*;
import com.runemate.game.api.hybrid.cache.db.*;
import com.runemate.game.api.script.framework.*;

/**
 * This bot can be used to test new features that you're working on.Recommend that you use this to make it obvious to the reviewer
 * how exactly the code change was tested.
 * <p>
 * The "testJar" gradle task will produce a jar containing this bot which you can place in a bot directory.
 */
public class FeatureTestBot extends LoopingBot {

    @Override
    public void onStart(final String... arguments) {

    }

    @Override
    public void onLoop() {
        var index = DBTableIndexes.load(0);
        getLogger().info(index);

        var table = DBTables.load(0);
        getLogger().info(table);

        var row = DBRows.load(0);
        getLogger().info(row);
    }
}
