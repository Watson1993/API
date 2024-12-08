package com.runemate.game.api.hybrid.entities;

import com.runemate.game.api.client.*;
import com.runemate.game.api.hybrid.*;
import com.runemate.game.api.hybrid.entities.definitions.*;
import com.runemate.game.api.hybrid.entities.status.*;
import com.runemate.game.api.hybrid.local.hud.interfaces.*;
import com.runemate.game.api.rs3.entities.*;
import com.runemate.game.api.script.annotations.*;
import java.util.*;
import lombok.*;
import javax.annotation.Nullable;
import org.apache.commons.lang3.*;

/**
 * A real-player's avatar
 */
public interface Player extends Actor {

    /**
     * Gets the combat level of this player
     *
     * @return the combat level, otherwise -1
     */
    int getCombatLevel();

    /**
     * The id of this players alternative, npc-based form.
     * Typically available when a player is transformed such as when a monkey at Ape Atoll.
     */
    int getNpcTransformationId();

    /**
     * The total skill level of this player.
     *
     * @return 0 if your weapon is unsheathed on RS3 and 0 if some unknown condition is fufilled on OSRS, otherwise the total level of the player
     */
    int getTotalLevel();

    /**
     * Whether or not the player is female
     *
     * @return True if female, otherwise false
     */
    boolean isFemale();

    @NonNull
    List<ItemDefinition> getWornItems();

    @Nullable
    ItemDefinition getWornItem(Equipment.Slot slot);

    int getTeamId();

    long getAppearanceHash();
    /**
     * Gets the adrenaline gauge that's available during combat
     *
     * @return The adrenaline gauge when in combat, otherwise null
     */
    @Deprecated(forRemoval = true)
    default CombatGauge getAdrenalineGauge() {
        ClientUI.showDeprecationWarning(Environment.getBot(), "Player#getAdrenalineGauge()");
        throw new NotImplementedException();
    }

    /**
     * An RS3 exclusive that gets the currently summoned familiar.
     */
    @SuppressWarnings("removal")
    @Deprecated(forRemoval = true)
    default SummonedFamiliar getFamiliar() {
        ClientUI.showDeprecationWarning(Environment.getBot(), "Player#getFamiliar()");
        throw new NotImplementedException();
    }

    @Deprecated(forRemoval = true)
    default List<ItemDefinition> getEquipment() {
        ClientUI.showDeprecationWarning(Environment.getBot(), "Player#getEquipment()");
        throw new NotImplementedException();
    }

    /**
     * @see #getTitleSuffix()
     */
    @Deprecated(forRemoval = true)
    default String getTitlePostfix() {
        return getTitleSuffix();
    }

    /**
     * Gets this players title (when prefixed) (i.e. Lord, King)(RS3 only)
     */
    @Deprecated(forRemoval = true)
    default String getTitlePrefix() {
        ClientUI.showDeprecationWarning(Environment.getBot(), "Player#getTitlePrefix()");
        throw new NotImplementedException();
    }

    /**
     * Gets this players title (when suffixed) (RS3 only)
     */
    @Deprecated(forRemoval = true)
    default String getTitleSuffix() {
        ClientUI.showDeprecationWarning(Environment.getBot(), "Player#getTitleSuffix()");
        throw new NotImplementedException();
    }

    /**
     * The level of the wilderness this player is in (RS3 only)
     */
    @Deprecated(forRemoval = true)
    default int getWildernessDepth() {
        ClientUI.showDeprecationWarning(Environment.getBot(), "Player#getWildernessDepth()");
        throw new NotImplementedException();
    }

    /**
     * @see Player#getNpcTransformationId()
     */
    @Deprecated(forRemoval = true)
    default int getNpcId() {
        ClientUI.showDeprecationWarning(Environment.getBot(), "Player#getNpcId()");
        throw new NotImplementedException();
    }
}
