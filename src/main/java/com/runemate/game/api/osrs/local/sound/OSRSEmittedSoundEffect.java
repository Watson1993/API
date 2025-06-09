package com.runemate.game.api.osrs.local.sound;

import com.runemate.client.game.open.*;
import com.runemate.game.api.hybrid.entities.definitions.*;
import com.runemate.game.api.hybrid.local.sound.*;
import java.util.*;

public class OSRSEmittedSoundEffect implements EmittedSoundEffect {
    private OpenSoundEffect entity;

    @Deprecated(forRemoval = true)
    public OSRSEmittedSoundEffect(long uid) {
        
    }

    public OSRSEmittedSoundEffect(OpenSoundEffect entity) {
        this.entity = entity;
    }

    @Override
    public int getAmbientSoundId() {
        return entity.getAmbientSoundEffectId();
    }

    @Override
    public int[] getShufflingSoundIds() {
        return entity.getShufflingSoundIds();
    }

    @Override
    public int getAudibleRadius() {
        return entity.getAudibleRadius();
    }

    @Override
    public GameObjectDefinition getEmittingObject() {
        int id = entity.getObjectId();
        if (id != -1) {
            return GameObjectDefinition.get(id);
        }
        return null;
    }

    @Override
    public int getMinimumCyclesBeforeShuffle() {
        return entity.getMinimumCyclesBeforeShuffle();
    }

    @Override
    public int getMaximumCyclesBeforeShuffle() {
        return entity.getMaximumCyclesBeforeShuffle();
    }

    @Override
    public String toString() {
        return "OSRSEmittedSoundEffect{" +
            "ambientSoundId=" + getAmbientSoundId() +
            ", ambientSoundRadius=" + getAudibleRadius() +
            ", shufflingSoundIds=" + Arrays.toString(getShufflingSoundIds()) +
            ", minimumCyclesBeforeShuffle=" + getMinimumCyclesBeforeShuffle() +
            ", maximumCyclesBeforeShuffle=" + getMaximumCyclesBeforeShuffle() +
            ", emittingObject=" + getEmittingObject() +
            '}';
    }
}
