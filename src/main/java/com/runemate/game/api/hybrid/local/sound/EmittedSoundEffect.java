package com.runemate.game.api.hybrid.local.sound;

import com.runemate.game.api.client.*;
import com.runemate.game.api.hybrid.*;
import com.runemate.game.api.hybrid.entities.*;
import com.runemate.game.api.hybrid.entities.definitions.*;
import com.runemate.game.api.script.annotations.*;
import org.apache.commons.lang3.*;

public interface EmittedSoundEffect {
    int getAmbientSoundId();

    int[] getShufflingSoundIds();

    int getAudibleRadius();

    GameObjectDefinition getEmittingObject();

    @Deprecated(forRemoval = true)
    default Npc getEmittingNpc() {
        ClientUI.showDeprecationWarning(Environment.getBot(), "EmittedSoundEffect#getEmittingNpc()");
        throw new NotImplementedException();
    }

    @Deprecated(forRemoval = true)
    default Player getEmittingPlayer() {
        ClientUI.showDeprecationWarning(Environment.getBot(), "EmittedSoundEffect#getEmittingPlayer()");
        throw new NotImplementedException();
    }

    int getMinimumCyclesBeforeShuffle();

    int getMaximumCyclesBeforeShuffle();
}
