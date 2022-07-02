package com.runemate.bot.test;

import com.runemate.game.api.hybrid.local.*;
import com.runemate.game.api.script.framework.*;
import com.runemate.game.api.script.framework.listeners.*;
import com.runemate.game.api.script.framework.listeners.events.*;

/**
 * This bot can be used to test new features that you're working on.Recommend that you use this to make it obvious to the reviewer
 * how exactly the code change was tested.
 * <p>
 * The "testJar" gradle task will produce a jar containing this bot which you can place in a bot directory.
 */
public class FeatureTestBot extends LoopingBot implements CS2ScriptEventListener {

    @Override
    public void onStart(final String... arguments) {
        getEventDispatcher().addListener(this);
    }

    @Override
    public void onLoop() {
        var quest = Quest.OSRS.BENEATH_CURSED_SANDS;
        getLogger().info(quest.getName() + ": " + quest.getStatus());
        quest = Quest.OSRS.HEROES_QUEST;
        getLogger().info(quest.getName() + ": " + quest.getStatus());
    }

    @Override
    public void onScriptExecutionStarted(final CS2ScriptEvent event) {
        if (event.getId() == 4029) {
            getLogger().info(event);
        }
    }
}
