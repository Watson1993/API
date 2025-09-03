package com.runemate.game.api.hybrid.local.hud;

import com.runemate.client.framework.open.*;
import com.runemate.client.game.open.*;
import com.runemate.game.api.hybrid.*;
import com.runemate.game.api.hybrid.entities.definitions.*;
import com.runemate.game.api.hybrid.entities.details.*;
import com.runemate.game.api.hybrid.input.*;
import com.runemate.game.api.hybrid.local.hud.interfaces.*;
import com.runemate.game.api.hybrid.location.*;
import com.runemate.game.api.hybrid.region.*;
import com.runemate.game.api.hybrid.util.*;
import com.runemate.game.api.hybrid.util.calculations.Random;
import com.runemate.game.api.osrs.local.hud.interfaces.*;
import com.runemate.game.api.script.*;
import com.google.common.base.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.*;
import java.util.regex.*;
import javafx.scene.canvas.*;
import lombok.*;
import lombok.extern.log4j.*;
import org.jetbrains.annotations.*;

@Log4j2(topic = "MenuItem")
@Getter
@ToString(of = { "index", "action", "target", "opcode", "identifier", "arg0", "arg1" })
@EqualsAndHashCode(of = { "index", "action", "target", "opcode", "identifier", "arg0", "arg1" })
public final class MenuItem implements Interactable, Renderable {

    private static final int MENU_ACTION_DEPRIORITIZE_OFFSET = 2000;

    private static final Interactable FAILED_TO_RESOLVE_TARGET_ENTITY = new Interactable() {
        @Override
        public boolean isVisible() {
            return false;
        }

        @Override
        public double getVisibility() {
            return 0;
        }

        @Override
        public boolean hasDynamicBounds() {
            return false;
        }

        @Override
        public InteractablePoint getInteractionPoint(Point origin) {
            return null;
        }

        @Override
        public boolean contains(Point point) {
            return false;
        }

        @Override
        public boolean click() {
            return false;
        }

        @Override
        public boolean interact(Pattern action, Pattern target) {
            return false;
        }

        @Override
        public String toString() {
            return "UNRESOLVED";
        }
    };
    private static final Set<Integer> OSRS_UNSUPPORTED_OPCODES = ConcurrentHashMap.newKeySet();
    private static final int HEADER_HEIGHT = 19;

    private final OpenMenu menu;

    @Getter
    private final MenuItem parent;

    @Getter
    private final List<MenuItem> subMenuItems;

    @NonNull
    private final String action;
    @Nullable
    private final String target;
    private final int index, opcode, arg0, arg1, identifier;

    @Nullable
    @Getter(lazy = true)
    private final Interactable targetEntity = resolveTargetEntity();

    @Nullable
    @Getter(lazy = true)
    private final Type targetType = Type.getByOpcode(opcode);

    public MenuItem(OpenMenuItem item) {
        this(item, null);
    }

    public MenuItem(OpenMenuItem item, MenuItem parent) {
        this.parent = parent;
        this.menu = item.getMenu();
        this.index = item.getIndex();
        //RuneLite deprioritizes increasing opcode by 2000
        int opcode = item.getOpcode();
        if (opcode >= MENU_ACTION_DEPRIORITIZE_OFFSET) {
            opcode -= MENU_ACTION_DEPRIORITIZE_OFFSET;
        }
        this.opcode = opcode;
        this.arg0 = item.getArg1();
        this.arg1 = item.getArg2();
        this.identifier = item.getArg0();
        this.action = Strings.nullToEmpty(JagTags.remove(item.getAction()));
        this.target = Strings.nullToEmpty(JagTags.remove(item.getTarget()));
        this.subMenuItems = item.getSubMenuItems().stream().map(mi -> new MenuItem(mi, this)).toList();
    }

    public InteractableRectangle getBounds() {
        if (!isVisible()) {
            return null;
        }
        int index;
        if (parent == null) {
            index = getIndex();
        } else {
            int indices = parent.getSubMenuItems().size();
            //invert the index
            index = indices - 1 - parent.getSubMenuItems().indexOf(this);
        }
        if (index != -1) {
            int menuItemCount = menu.getSize();
            if (menuItemCount > 0) {
                int itemHeight = (menu.getHeight() - HEADER_HEIGHT) / menuItemCount;
                int itemWidth = menu.getWidth();
                if (itemWidth > 0 && itemHeight > 1) {
                    return new InteractableRectangle(
                        menu.getX(),
                        menu.getY() + HEADER_HEIGHT + (itemHeight * index),
                        itemWidth,
                        itemHeight - 1
                    );
                }
            }
        }
        return null;
    }

    @Override
    public void render(final Graphics2D g2d) {
        final Rectangle bounds = getBounds();
        if (bounds != null) {
            g2d.drawRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        final Rectangle bounds = getBounds();
        if (bounds != null) {
            gc.strokeRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }
    }

    private synchronized Interactable resolveTargetEntity() {
        if (opcode != -1 && !OSRS_UNSUPPORTED_OPCODES.contains(opcode)) {
            Type type = Type.getByOpcode(opcode);
            if (type == null) {
                OSRS_UNSUPPORTED_OPCODES.add(opcode);
                log.warn("Unsupported menu opcode {} ({})", opcode, this);
                ClientAlarms.onClientWarn(
                    "Unsupported Menu Opcode",
                    "Revision=" + OpenClient.getRevision() + ", opcode=" + opcode + ", action=" + action + ", target=" + target + ", arg0="
                        + arg0 + ", arg1= " + arg1 + ", identifier=" + identifier
                );
            } else {
                try {
                    Interactable resolved = type.resolve(opcode, identifier, arg0, arg1);
                    if (resolved != null) {
                        return resolved;
                    }
                } catch (Exception e) {
                    log.warn("Failed to resolve target entity of type {} {}", type, this, e);
                    OSRS_UNSUPPORTED_OPCODES.add(opcode);
                    ClientAlarms.onClientWarn(
                        "Error resolving menu target",
                        "Revision=" + OpenClient.getRevision() + ", opcode=" + opcode + ", action=" + action + ", target=" + target
                            + ", arg0=" + arg0 + ", arg1= " + arg1 + ", identifier=" + identifier
                    );
                }
            }
        }
        return FAILED_TO_RESOLVE_TARGET_ENTITY;
    }

    public boolean targets(Interactable desiredTarget) {
        if (desiredTarget == null) {
            return false;
        }
        if (getTargetType() == Type.CANCEL) { //Cancel can never have a target
            return false;
        }

        final Interactable actualTarget = getTargetEntity();
        if (actualTarget == FAILED_TO_RESOLVE_TARGET_ENTITY) {
            //Rather be safe than sorry...
            log.debug("Failed to resolve target entity of {}", this);
            return true;
        } else if (actualTarget instanceof InteractablePoint && desiredTarget instanceof Coordinate) {
            return desiredTarget.contains((InteractablePoint) actualTarget);
        } else if (actualTarget instanceof InterfaceComponent) {
            if (desiredTarget instanceof InterfaceComponent) {
                if (Objects.equals(actualTarget, desiredTarget)) {
                    return true;
                } else {
                    Rectangle entBounds = ((InterfaceComponent) actualTarget).getBounds();
                    if (entBounds == null) {
                        return false;
                    }
                    Rectangle intBounds = ((InterfaceComponent) desiredTarget).getBounds();
                    if (intBounds == null) {
                        return false;
                    }
                    return entBounds.equals(intBounds) || entBounds.contains(intBounds) || intBounds.contains(entBounds);
                }
            } else if (desiredTarget instanceof SpriteItem) {
                int id = ((SpriteItem) desiredTarget).getId();
                if (Objects.equals(id, ((InterfaceComponent) actualTarget).getContainedItemId())) {
                    return true;
                }
                return ((InterfaceComponent) actualTarget).getChildren().stream().anyMatch(ic -> ic.getContainedItemId() == id);
            } else {
                log.debug("Desired target was {} but actual target was {}", desiredTarget, actualTarget);
            }
        } else {
            return Objects.equals(actualTarget, desiredTarget);
        }
        return false;
    }

    public boolean targets(Interactable entity, Pattern action, Pattern target) {
        if (entity != null && !targets(entity)) {
            return false;
        }
        return (action == null || action.matcher(this.action).matches())
            && (target == null || this.target == null || target.matcher(this.target).matches());
    }

    @Override
    public double getVisibility() {
        return isVisible() ? 100 : 0;
    }

    @Override
    public boolean hasDynamicBounds() {
        return true;
    }

    @Override
    public boolean click() {
        return click(null);
    }

    @Override
    public boolean isVisible() {
        if (parent != null) {
            return Menu.isOpen() && parent.isHovered();
        }
        return index != -1 && (index == 0 || OpenMenu.isOpen());
    }

    @Override
    public InteractablePoint getInteractionPoint(Point origin) {
        final InteractableRectangle bounds = getBounds();
        return bounds != null ? bounds.getInteractionPoint(origin) : null;
    }

    @Override
    public boolean contains(Point point) {
        boolean menuOpen = OpenMenu.isOpen();
        if (parent == null) {
            List<MenuItem> items = Menu.getItems();
            final int index = items.indexOf(this);
            if (index == -1) {
                return false;
            }
            if (index == 0 && !menuOpen) {
                return true;
            }
        }

        if (menuOpen) {
            Rectangle bounds = getBounds();
            return bounds != null && bounds.contains(point);
        }
        return false;
    }

    private MenuItem reload() {
        return Menu.getItems().stream().filter(this::equals).findFirst().orElse(null);
    }

    @Override
    public boolean hover() {
        if (parent == null) {
            return Menu.open() && Mouse.move(this);
        }

        if (!parent.hover()) {
            return false;
        }

        Execution.delay(100, 200, 120); // Give the submenu time to pop up

        final InteractableRectangle bounds = Optional.ofNullable(reload()).map(MenuItem::getBounds).orElse(null);
        if (bounds == null) {
            return false;
        }

        final Point mousePosition = Mouse.getPosition();
        if (mousePosition == null) {
            return false;
        }

        if (mousePosition.x < bounds.x || mousePosition.x > bounds.getMaxX()) {
            // If the mouse is not within submenu bounds, move it into the submenu horizontally, hugging the right side to simulate human behavior
            final int subWidth = bounds.width / 4;
            final int tolerance = Random.nextInt(4, 9);
            final InteractableRectangle subBounds = new InteractableRectangle((int) bounds.getMaxX() - subWidth - tolerance, mousePosition.y - tolerance, subWidth, tolerance * 2);
            if (!Mouse.move(subBounds)) {
                return false;
            }
        }

        return Mouse.move(bounds);
    }

    public boolean click(Interactable interactable) {
        final int index = getIndex();
        if (index == -1) {
            return false;
        }

        if (interactable != null && !targets(interactable)) {
            return false;
        }

        if (parent == null && index == 0 && !OpenMenu.isOpen() && !Mouse.isMenuInteractionForced()) {
            return Mouse.click(Mouse.Button.LEFT);
        }

        return hover() && Mouse.click(Mouse.Button.LEFT);
    }


    @Override
    public boolean interact(final Pattern action, final Pattern target) {
        if (targets(null, action, target)) {
            return click();
        } else {
            final int size = menu.getSize();
            if (size == 1 && OpenMenu.isOpen()) {
                int height = menu.getHeight();
                if (height > 37) {
                    log.warn(
                        "Closing the menu in response to a bug in the game where the menu is enlarged to a height of {} yet only contains the Cancel option.",
                        height
                    );
                    if (!Menu.close()) {
                        log.warn("Failed to close the menu in response to the games enlarged menu bug.");
                    } else {
                        return interact(action, target);
                    }
                }
            }
        }
        return false;
    }

    public enum Type {
        GAME_OBJECT(
            new int[] { 1, 2, 3, 4, 5, 6, 1001, 1002 },
            //osrs identifier is object id, arg0 is region x, arg1 is region y
            (opcode, identifier, arg0, arg1) -> {
                Coordinate base = Scene.getBase();
                if (base == null) {
                    return null;
                }
                return GameObjects.getLoadedOn(base.derive(arg0, arg1), obj -> {
                    long id = identifier;
                    GameObjectDefinition def = obj.getDefinition();
                    if (def == null) {
                        return false;
                    } else if (def.getId() == id) {
                        return true;
                    }
                    GameObjectDefinition local = def.getLocalState();
                    return local != null && local.getId() == id;
                }).first();
            }
        ),
        NPC(
            new int[] { 7, 8, 9, 10, 11, 12, 13, 1003 },
            //identifier is uid/index
            (opcode, identifier, arg0, arg1) -> Npcs.getAt(identifier.intValue())
        ), //If it's > 2000, then it's attack
        PLAYER(
            new int[] { 14, 15, 44, 45, 46, 47, 48, 49, 50, 51 },
            //identifier is uid/index
            //arg0 is flagX
            //arg1 is flagY
            //14 = use selected item on player
            //15 = use selected spell on player
            (opcode, identifier, arg0, arg1) -> Players.getAt(identifier.intValue() & 2047)
        ),
        GROUND_ITEM(
            new int[] { 16, 17, 18, 19, 20, 21, 22, 1004 },
            //identifier is item id, arg0 is region x, arg1 is region y
            (opcode, identifier, arg0, arg1) -> {
                var base = Scene.getBase();
                return GroundItems.getLoadedOn(base.derive(arg0, arg1), identifier.intValue()).first();
            }
        ),
        WALK_HERE(
            new int[] { 23 },
            //osrs arg0 is mouse x, arg1 is mouse y
            (opcode, identifier, arg0, arg1) -> new InteractablePoint(arg0, arg1)
        ), //Specialized opcodes for buttons
        INTERFACE_BUTTON(
            new int[] { 24, 25, 26, 28, 29, 30 },
            //26 uses none
            //arg1=id for opcodes 24, 28, 29
            //arg1=id, identifier=descendant || -1 for opcodes 25, 30
            (opcode, identifier, arg0, arg1) ->
                opcode == 24 || opcode == 26 || opcode == 28 || opcode == 29 || arg0 == -1
                    ? OSRSInterfaces.getAt(arg1 >> 16, arg1 & 0xffff)
                    : OSRSInterfaces.getAt(arg1 >> 16, arg1 & 0xffff, arg0)
        ),
        SPRITE_GRID(
            new int[] { 31, 32, 33, 34, 35, 36, 37, 38, 39, 40, 41, 42, 43, 1005 },
            (opcode, identifier, arg0, arg1) -> {
                if (opcode == 31) {
                    //use item on item
                    //selected item = source item
                    //identifier = target item id
                    //arg0 = target item table index
                    //arg1 = target item table interface id
                } else if (opcode == 32) {
                    //use spell on item
                    //selected spell = source spell
                    //identifier = target item id
                    //arg0 = target item table index
                    //arg1 = target item table interface id
                } else if (opcode == 38) {
                    //select item (+ deselects spell so perhaps it's the target of opcode 31 & 32)
                    //selected item id = arg0
                    //selected item index = arg1
                    //selected item name = def(selected id).name
                    //interface id = arg2
                } else if (opcode == 1005) {
                    //examine item
                    //interface id = arg2
                    //interface element index = arg1
                    //item id = arg0
                } else if (opcode >= 33 && opcode <= 37) {
                    //item inventory action
                    //identifier = target item id
                    //arg0 = target item table index
                    //arg1 = target item table interface id
                } else if (opcode >= 39 && opcode <= 43) {
                    //item table action
                    //identifier = target item id
                    //arg0 = target item table index
                    //arg1 = target item table interface id
                }
                return Inventory.getItemIn(arg0);
            }
        ),
        INTERFACE(
            new int[] { 57, 58, 1007 },
            //opcode = 57 or 1007, arg0 = option_index
            //action_enabled = (cfg >> 1 + option_index & 1) != 0)
            //arg1 is interface uid, arg0 is child id if not -1
            (opcode, identifier, arg0, arg1) -> arg0 == -1
                ? OSRSInterfaces.getAt(arg1 >> 16, arg1 & 0xffff)
                : OSRSInterfaces.getAt(arg1 >> 16, arg1 & 0xffff, arg0)
        ),
        COORDINATE(new int[] { 59 }, (opcode, identifier, arg0, arg1) -> null),
        CANCEL(
            new int[] {
                1006, //Cancel opcode
            },
            //No interactable for a type like this
            (opcode, identifier, arg0, arg1) -> null
        ),
        WORLD_MAP_ICON(
            new int[] { 1008 },
            //not supported but has known type
            (opcode, identifier, arg0, arg1) -> null
        ),
        RUNELITE_PLUGIN(
            new int[] { 999, 1500, 1501, 1502, 1503, 1504, 1506 },
            (opcode, identifier, arg0, arg1) -> null
        );

        private final int[] opcodes;
        private final QuadFunction<Integer, Integer, Integer, Integer, Interactable> resolve;

        Type(int[] opcodes, QuadFunction<Integer, Integer, Integer, Integer, Interactable> resolve) {
            this.opcodes = opcodes;
            Arrays.sort(this.opcodes);
            this.resolve = resolve;
        }

        @Nullable
        public static Type getByOpcode(int opcode) {
            if (opcode != -1) {
                for (Type item : values()) {
                    if (Arrays.binarySearch(item.opcodes, opcode) >= 0) {
                        return item;
                    }
                }
            }
            return null;
        }

        @Override
        public String toString() {
            return StringFormat.format(name(), "_", " ", StringFormat.FormatStyle.CAMEL_CASE);
        }

        @Nullable
        public Interactable resolve(int opcode, int identifier, int param0, int param1) {
            if (opcode == -1) {
                return null;
            }
            return resolve.apply(opcode, identifier, param0, param1);
        }
    }
}
