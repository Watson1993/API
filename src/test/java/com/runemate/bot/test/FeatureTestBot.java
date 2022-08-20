package com.runemate.bot.test;

import com.runemate.game.api.hybrid.local.*;
import com.runemate.game.api.hybrid.local.hud.interfaces.*;
import com.runemate.game.api.hybrid.location.*;
import com.runemate.game.api.hybrid.location.navigation.*;
import com.runemate.game.api.hybrid.util.calculations.Random;
import com.runemate.game.api.script.framework.*;
import java.util.*;
import java.util.stream.*;

/**
 * This bot can be used to test new features that you're working on.Recommend that you use this to make it obvious to the reviewer
 * how exactly the code change was tested.
 * <p>
 * The "testJar" gradle task will produce a jar containing this bot which you can place in a bot directory.
 */
public class FeatureTestBot extends LoopingBot {

    @Override
    public void onStart(final String... arguments) {
        setLoopDelay(400);
    }

    @Override
    public void onLoop() {
        int desiredYaw = Random.nextInt(0, 360);
        double desiredPitch = Random.nextDouble(0, 1.0);
        double tolerance = Random.nextBoolean() ? 0.0 : Random.nextDouble(0, 1.0);
        Camera.turnTo(desiredYaw, desiredPitch, 0);
        getLogger().info(String.format("Tol = %.2f | Yaw : wanted %d, got %d | Pitch : wanted %.2f, got %.2f",
            tolerance,
            desiredYaw, Camera.getYaw(),
            desiredPitch, Camera.getPitch()
        ));
        pause();
    }
}
