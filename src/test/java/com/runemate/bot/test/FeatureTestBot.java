package com.runemate.bot.test;

import com.runemate.game.api.hybrid.local.*;
import com.runemate.game.api.hybrid.local.hud.*;
import com.runemate.game.api.hybrid.region.*;
import com.runemate.game.api.script.framework.*;
import java.util.*;

/**
 * This bot can be used to test new features that you're working on.Recommend that you use this to make it obvious to the reviewer
 * how exactly the code change was tested.
 * <p>
 * The "testJar" gradle task will produce a jar containing this bot which you can place in a bot directory.
 */
public class FeatureTestBot extends LoopingBot {

    @Override
    public void onStart(final String... arguments) {
        setLoopDelay(600);
    }

    @Override
    public void onLoop() {
        final var npc = Npcs.newQuery().names("Iron Man tutor").results().first();
        if (npc == null) {
            return;
        }
        npc.hover();
        final var items = Menu.getItems();
        items.sort(Comparator.comparingInt(MenuItem::getIndex));
        getLogger().info(items);
    }
}
