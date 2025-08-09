package com.runemate.game.api.hybrid.local.hud.interfaces;

import com.runemate.game.api.hybrid.entities.*;
import com.runemate.game.api.hybrid.local.*;
import com.runemate.game.api.hybrid.location.*;
import com.runemate.game.api.hybrid.region.*;
import com.runemate.game.api.script.*;
import java.util.regex.*;
import java.util.*;
import lombok.*;
import lombok.extern.log4j.*;
import org.jetbrains.annotations.*;

@Log4j2(topic = "FairyRing")
@RequiredArgsConstructor
public enum FairyRing {

    AIQ(new Coordinate(2996, 3114, 0), 3),
    AIR(new Coordinate(2700, 3247, 0), 2),
    AIS(new Coordinate(1429, 3324, 0), 1),
    AJR(new Coordinate(2780, 3613, 0), 14),
    AJS(new Coordinate(2500, 3896, 0), 13),
    AJP(new Coordinate(1651, 3010, 0), 12),
    AKP(new Coordinate(3284, 2706, 0), 8),
    AKQ(new Coordinate(2319, 3619, 0), 11),
    AKR(new Coordinate(1826, 3539, 0), 10),
    AKS(new Coordinate(2571, 2956, 0), 9),
    ALP(new Coordinate(2503, 3636, 0), 4),
    ALQ(new Coordinate(3597, 3495, 0), 7),
    ALR(new Coordinate(3059, 4875, 0), 6),
    ALS(new Coordinate(2644, 3495, 0), 5),
    BIP(new Coordinate(3410, 3324, 0), 48),
    BIQ(new Coordinate(3251, 3095, 0), 51),
    BIS(new Coordinate(2635, 3266, 0), 49),
    BJP(new Coordinate(2267, 2976, 0), 60),
    BJS(new Coordinate(2150, 3070, 0), 61),
    BJR(new Coordinate(2650, 4730, 0), 62),
    BKP(new Coordinate(2385, 3035, 0), 56),
    BKR(new Coordinate(3469, 3431, 0), 58),
    BKQ(new Coordinate(3041, 4532, 0), 59),
    BKS(new Coordinate(2412, 4434, 0), 57),
    BLP(new Coordinate(2437, 5126, 0), 52),
    BLQ(new Coordinate(3572, 4372, 0), 55),
    BLR(new Coordinate(2740, 3351, 0), 54),
    BLS(new Coordinate(1295, 3493, 0), 53),
    CIP(new Coordinate(2513, 3884, 0), 32),
    CIQ(new Coordinate(2528, 3127, 0), 35),
    CIR(new Coordinate(1302, 3762, 0), 34),
    CIS(new Coordinate(1638, 3868, 0), 33),
    CJR(new Coordinate(2705, 3576, 0), 46),
    CKP(new Coordinate(2075, 4848, 0), 40),
    CKR(new Coordinate(2801, 3003, 0), 42),
    CKQ(new Coordinate(1359, 2940, 0), 43),
    CKS(new Coordinate(3447, 3470, 0), 41),
    CLP(new Coordinate(3082, 3206, 0), 36),
    CLR(new Coordinate(2740, 2738, 0), 38),
    CLS(new Coordinate(2682, 3081, 0), 37),
    DIP(new Coordinate(3037, 4763, 0), 16),
    DIS(new Coordinate(3108, 3149, 0), 17),
    DIR(new Coordinate(3058, 5348, 0), 18),
    DJP(new Coordinate(2658, 3230, 0), 28),
    DJR(new Coordinate(1455, 3658, 0), 30),
    DKP(new Coordinate(2900, 3111, 0), 24),
    DKR(new Coordinate(3129, 3496, 0), 26),
    DKS(new Coordinate(2744, 3719, 0), 25),
    DLS(new Coordinate(3447, 9824, 0), 21),
    DLQ(new Coordinate(3423, 3016, 0), 23),
    DLR(new Coordinate(2213, 3099, 0), 22),
    ZANARIS(new Coordinate(2411, 4436, 0), Integer.MAX_VALUE)
    ;

    @Getter
    private final Coordinate position;
    private final int transformId;

    private static final int CONTAINER_INDEX = 381;
    private static final Pattern NAME = Pattern.compile("Spiritual Fairy Tree|Fairy ring", Pattern.CASE_INSENSITIVE);
    private static final Pattern OPEN_ACTION = Pattern.compile("(Ring-)?Configure", Pattern.CASE_INSENSITIVE);

    public boolean isPreviousDestination() {
        final var varbit = Varbits.load(VarbitID.FAIRY_RING_LAST_DESTINATION.getId());
        return varbit != null && varbit.getValue() == transformId;
    }

    /**
     * @return true if the fairy ring teleport is successful.
     */
    public boolean select() {
        if (getPosition().isLoaded()) {
            return true;
        }

        Player local = Players.getLocal();
        if (local == null) {
            return false;
        }

        if (isConfigurationOpen()) {
            if (isDestinationSelected()) {
                return confirm()
                        && Execution.delayUntil(getPosition()::isLoaded, () -> local.isMoving() || !local.isIdle(), 2400);
            }

            InterfaceComponent component = getTravelLogChildComponent();
            if (component != null) {
                if (scrollToComponent()) {
                    log.info("Selecting fairy ring destination: {} from the travel log", name());
                    if (!component.interact("Use code")) {
                        return false;
                    }
                } else {
                    return false;
                }
            } else {
                for (int i = 0; i < 3; i++) {
                    Dial dial = Dial.values()[i];
                    if (!dial.select(name().charAt(i))) {
                        return false;
                    }
                }
            }
            return Execution.delayUntil(this::isDestinationSelected, 1200)
                    && confirm()
                    && Execution.delayUntil(getPosition()::isLoaded, () -> local.isMoving() || !local.isIdle(), 2400);
        }

        final GameObject instance = getNearestObject();
        if (instance == null) {
            return false;
        }

        if (instance.getVisibility() < 100) {
            if (MouseCamera.isEnabled()) {
                MouseCamera.turnTo(instance);
            } else {
                Camera.turnTo(instance);
            }
        }

        if (isPreviousDestination()) {
            Pattern action = Pattern.compile("(Ring-)?Last-destination \\(" + name() + "\\)", Pattern.CASE_INSENSITIVE);
            return instance.interact(action)
                && Execution.delayUntil(getPosition()::isLoaded, () -> local.isMoving() || !local.isIdle(), 2400);
        }

        return instance.interact(OPEN_ACTION)
            && Execution.delayUntil(FairyRing::isConfigurationOpen, local::isMoving, 1200);
    }

    private boolean isDestinationSelected() {
        for (int i = 0; i < 3; i++) {
            Dial dial = Dial.values()[i];
            if (!dial.isSelected(name().charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Look up the FairyRing instance represented by the provided {@code code}.
     */
    @Nullable
    public static FairyRing byCode(@NonNull String code) {
        for (var ring : values()) {
            if (code.equals(ring.name())) {
                return ring;
            }
        }
        return null;
    }

    /**
     * Presses the "Confirm" button on the combination configuration screen.
     */
    public static boolean confirm() {
        final var component = getConfirmButton();
        return component != null && component.interact("Confirm");
    }

    /**
     * Whether the combination configuration screen is open.
     */
    public static boolean isConfigurationOpen() {
        return getConfirmButton() != null;
    }

    /**
     * Returns the InterfaceComponent that represents the fairy ring location in the Travel Log
     */
    private InterfaceComponent getTravelLogChildComponent() {
        return Interfaces.newQuery()
                .containers(CONTAINER_INDEX)
                .types(InterfaceComponent.Type.LABEL)
                .grandchildren(false)
                .names(createInterfaceName())
                .results()
                .first();
    }

    /**
     * Returns the InterfaceComponent that represents the parent that contains all the Travel log
     * entries
     */
    private static InterfaceComponent getTravelLogComponent() {
        return Interfaces.getAt(CONTAINER_INDEX, 7);
    }


    private boolean scrollToComponent() {
        final var component = getTravelLogChildComponent();
        final var parentContainer = getTravelLogComponent();
        if (component == null || parentContainer == null) {
            return false;
        }

        return Interfaces.scrollTo(component, parentContainer);
    }

    private String createInterfaceName() {
        return name().charAt(0) + " " + name().charAt(1) + " " + name().charAt(2);
    }

    /**
     * Returns the nearest Fairy ring GameObject, if one is available.
     */
    @Nullable
    public static GameObject getNearestObject() {
        return GameObjects.newQuery()
            .names(NAME)
            .types(GameObject.Type.PRIMARY)
            .filter(g -> {
                final var definition = g.getDefinition();
                final var controller = definition != null ? definition.getStateVarbit() : null;
                return controller != null && controller.getId() == VarbitID.FAIRY_RING_LAST_DESTINATION.getId();
            })
            .results()
            .nearest();
    }

    private static InterfaceComponent getConfirmButton() {
        return Interfaces.newQuery()
                .containers(398)
                .types(InterfaceComponent.Type.LABEL)
                .actions("Confirm")
                .results()
                .first();
    }

    @Override
    public String toString() {
        return "FairyRing(" + name() + ")";
    }

    @RequiredArgsConstructor
    public enum Dial {
        LEFT(VarbitID.FAIRY_RING_DIAL_ADCB, new Character[] { 'A', 'D', 'C', 'B' }),
        MIDDLE(VarbitID.FAIRY_RING_DIAL_ILJK, new Character[] { 'I', 'L', 'K', 'J' }),
        RIGHT(VarbitID.FAIRY_RING_DIAL_PSRQ, new Character[] { 'P', 'S', 'R', 'Q' });

        private static final String CLOCKWISE = "Rotate clockwise";
        private static final String COUNTER_CLOCKWISE = "Rotate counter-clockwise";

        private final VarbitID varbit;
        private final Character[] values;

        public int getCurrentValue() {
            final var varbit = Varbits.load(this.varbit.getId());
            return varbit != null ? varbit.getValue() : -1;
        }

        public boolean isSelected(char character) {
            final var current = getCurrentValue();
            return current != -1 && current == indexOf(character);
        }

        public boolean select(char character) {
            if (isSelected(character)) {
                return true;
            }

            final var turns = Math.abs(getCurrentValue() - indexOf(character));
            return rotate(turns, turns <= 2) && Execution.delayUntil(() -> isSelected(character), 1200);
        }

        private int indexOf(char letter) {
            return Arrays.asList(values).indexOf(letter);
        }

        private boolean rotate(int turns, boolean clockwise) {
            final var action = clockwise ? CLOCKWISE : COUNTER_CLOCKWISE;
            final var component = getComponent(action);
            if (component == null) {
                return false;
            }

            final var start = getCurrentValue();
            for (int i = 0; i < turns; i++) {
                if (!component.interact(action)) {
                    return false;
                }
            }
            return Execution.delayUntil(() -> getCurrentValue() != start, 1200);
        }

        private InterfaceComponent getComponent(String action) {
            final var results = Interfaces.newQuery()
                .containers(398)
                .types(InterfaceComponent.Type.BOX)
                .grandchildren(false)
                .actions(action)
                .results();

            return results.size() < 3 ? null : results.get(ordinal());
        }
    }

}
