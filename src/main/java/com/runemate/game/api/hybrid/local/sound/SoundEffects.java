package com.runemate.game.api.hybrid.local.sound;

import com.runemate.client.game.open.*;
import com.runemate.game.api.osrs.local.sound.*;
import java.util.*;

public class SoundEffects {

    public static List<EmittedSoundEffect> getEmittingSoundEffects() {
        return OpenWorldView.getTopLevelWorldView()
            .getLoadedSoundEffects()
            .stream()
            .map(entity -> (EmittedSoundEffect) new OSRSEmittedSoundEffect(entity))
            .toList();
    }
}
