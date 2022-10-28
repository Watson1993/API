package com.runemate.bot.test;

import com.runemate.client.bind.*;
import com.runemate.game.api.script.framework.*;
import com.runemate.game.api.script.framework.listeners.*;
import com.runemate.game.api.script.framework.listeners.events.*;
import com.runemate.ui.setting.annotation.*;

/**
 * This bot can be used to test new features that you're working on.Recommend that you use this to make it obvious to the reviewer
 * how exactly the code change was tested.
 * <p>
 * The "testJar" gradle task will produce a jar containing this bot which you can place in a bot directory.
 */
@DefaultUserInterface(settings = TestSettings.class)
public class FeatureTestBot extends LoopingBot implements GlobalListener {

    private TestSettings settings;

    @Override
    public void onStart(final String... arguments) {
        getEventDispatcher().addListener(this);
    }

    @Override
    public void onLoop() {
        System.out.println(settings.level());
        System.out.println(settings.naming());
    }

    @Override
    public void onEvent(final Event event) {

    }
}
