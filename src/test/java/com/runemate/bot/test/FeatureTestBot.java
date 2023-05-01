package com.runemate.bot.test;

import com.runemate.bots.*;
import com.runemate.game.api.hybrid.entities.*;
import com.runemate.game.api.script.framework.*;
import com.runemate.game.api.script.framework.core.*;
import com.runemate.game.api.script.framework.listeners.*;
import com.runemate.game.api.script.framework.listeners.events.*;
import com.runemate.ui.setting.annotation.open.*;
import java.util.*;
import lombok.extern.log4j.*;

/**
 * This bot can be used to test new features that you're working on.Recommend that you use this to make it obvious to the reviewer
 * how exactly the code change was tested.
 * <p>
 * The "testJar" gradle task will produce a jar containing this bot which you can place in a bot directory.
 * <p>
 * The following gradle command will build this bot and then launch the client:
 * testJar launch --args="--dev"
 */
@Log4j2
public class FeatureTestBot extends LoopingBot implements GlobalListener {

    Overlay overlay;
    int tick;
    long lastEvent;

    private Set<Npc> watch = new HashSet<>();

    @SettingsProvider(updatable = true)
    private ExampleSettings settings;


    @Override
    public void onStart(final String... arguments) {
        getEventDispatcher().forceSequentialDispatching(true);
        getEventDispatcher().addListener(this);
//        overlay = new Overlay(this);
        setLoopDelay(600);
    }

    @Override
    public void onLoop() {
//        for (var npc : watch) {
//            if (!npc.isValid()) {
//                continue;
//            }
//
//            if (npc.getId() != -1) {
//                log.info("NPC composition was updated: {}", npc);
//            }
//        }
    }

    @Override
    public void onStop(final String reason) {

    }

    @Override
    public void onEvent(final Event event) {
        if (event instanceof EngineEvent && ((EngineEvent) event).getType() == EngineEvent.Type.SERVER_TICK) {
            log.info("Server tick {} after {}ms", tick++, System.currentTimeMillis() - lastEvent);
            lastEvent = System.currentTimeMillis();
        } else if (event instanceof EntityEvent) {
            if (event instanceof GroundItemSpawnedEvent) {
                try {
                    System.out.println(event.toString());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            log.info("{} after {}ms", event, System.currentTimeMillis() - lastEvent);
            lastEvent = System.currentTimeMillis();
        }
//
//        if (!BotPlatform.isBotThread()) {
//            log.info("Event not on bot thread: {}", event);
//        }
    }
}
