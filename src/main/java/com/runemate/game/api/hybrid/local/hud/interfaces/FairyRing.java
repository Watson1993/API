package com.runemate.game.api.hybrid.local.hud.interfaces;

import com.runemate.game.api.hybrid.entities.*;
import com.runemate.game.api.hybrid.local.*;
import com.runemate.game.api.hybrid.location.*;
import com.runemate.game.api.hybrid.region.*;
import com.runemate.game.api.script.*;
import java.util.*;
import lombok.*;
import lombok.extern.log4j.*;
import org.jetbrains.annotations.*;

@Log4j2
@RequiredArgsConstructor
public enum FairyRing {

    AIQ(new Coordinate(2995, 3112, 0), 3),
    AIR(new Coordinate(2699, 3249, 0), 2),
    AJR(new Coordinate(2779, 3615, 0), 14),
    AJS(new Coordinate(2499, 3898, 0), 13),
    AKP(new Coordinate(3283, 2704, 0), 8),
    AKQ(new Coordinate(2318, 3617, 0), 11),
    AKS(new Coordinate(2570, 2958, 0), 9),
    ALP(new Coordinate(2502, 3638, 0), 4),
    ALQ(new Coordinate(3598, 3496, 0), 7),
    ALS(new Coordinate(2643, 3497, 0), 5),
    BIP(new Coordinate(3409, 3326, 0), 48),
    BIQ(new Coordinate(3248, 3095, 0), 51),
    BIS(new Coordinate(2635, 3268, 0), 49),
    BJP(new Coordinate(2264, 2976, 0), 60),
    BJS(new Coordinate(2147, 3069, 0), 61),
    BKP(new Coordinate(2384, 3037, 0), 56),
    BKR(new Coordinate(3468, 3433, 0), 58),
    BLP(new Coordinate(2432, 5127, 0), 52),
    BLR(new Coordinate(2739, 3353, 0), 54),
    CIP(new Coordinate(2512, 3886, 0), 32),
    CIQ(new Coordinate(2527, 3129, 0), 35),
    CIR(new Coordinate(1303, 3762, 0), 34),
    CIS(new Coordinate(1638, 3868, 0), 33),
    CJR(new Coordinate(2704, 3578, 0), 46),
    CKR(new Coordinate(2800, 3003, 0), 42),
    CKS(new Coordinate(3446, 3472, 0), 41),
    CLP(new Coordinate(3081, 3208, 0), 36),
    CLR(new Coordinate(2737, 2739, 0), 38),
    CLS(new Coordinate(2681, 3083, 0), 37),
    DIP(new Coordinate(3039, 4757, 0), 16),
    DIS(new Coordinate(3109, 3149, 0), 17),
    DJP(new Coordinate(2658, 3229, 0), 28),
    DJR(new Coordinate(1452, 3659, 0), 30),
    DKP(new Coordinate(2899, 3113, 0), 24),
    DKR(new Coordinate(3126, 3496, 0), 26),
    DKS(new Coordinate(2743, 3721, 0), 25),
    DLQ(new Coordinate(3422, 3018, 0), 23),
    DLR(new Coordinate(2212, 3101, 0), 22),
    ;

    @Getter
    private final Coordinate position;
    private final int transformId;

    public boolean isPreviousDestination() {
        final var varbit = Varbits.load(VarbitID.FAIR_RING_LAST_DESTINATION.getId());
        return varbit != null && varbit.getValue() == transformId;
    }

    /**
     * @return true if the code combination is selected and the confirm button is pressed.
     */
    public boolean select() {
        if (!isConfigurationOpen()) {
            return false;
        }

        for (int i = 0; i < 3; i++) {
            var dial = Dial.values()[i];
            if (!dial.select(name().charAt(i))) {
                return false;
            }
        }

        return confirm();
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
        return component != null
            && component.interact("Confirm")
            && Execution.delayWhile(() -> getConfirmButton() != null, 600);
    }

    /**
     * Whether the combination configuration screen is open.
     */
    public static boolean isConfigurationOpen() {
        return getConfirmButton() != null;
    }

    /**
     * Returns the nearest Fairy ring GameObject, if one is available.
     */
    @Nullable
    public static GameObject getNearestObject() {
        return GameObjects.newQuery()
            .names("Fairy ring")
            .types(GameObject.Type.PRIMARY)
            .filter(g -> {
                final var definition = g.getDefinition();
                final var controller = definition != null ? definition.getStateVarbit() : null;
                return controller != null && controller.getId() == VarbitID.FAIR_RING_LAST_DESTINATION.getId();
            })
            .results()
            .nearest();
    }

    private static InterfaceComponent getConfirmButton() {
        return Interfaces.newQuery()
            .containers(398)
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
