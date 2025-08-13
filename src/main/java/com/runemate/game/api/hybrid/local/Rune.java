package com.runemate.game.api.hybrid.local;

import com.runemate.game.api.hybrid.local.hud.interfaces.*;
import com.runemate.game.api.hybrid.util.*;
import com.runemate.game.api.osrs.local.*;
import java.util.*;
import java.util.function.*;
import java.util.regex.*;
import java.util.stream.*;
import lombok.*;

public enum Rune {
    AIR(1, 556),
    WATER(2, 555),
    EARTH(3, 557),
    FIRE(4, 554),
    MIND(5, 558),
    CHAOS(6, 562),
    DEATH(7, 560),
    BLOOD(8, 565),
    COSMIC(9, 564),
    NATURE(10, 561),
    LAW(11, 563),
    BODY(12, 559),
    SOUL(13, 566),
    ASTRAL(14, 9075),
    MIST(15, 4695, AIR, WATER),
    MUD(16, 4698, EARTH, WATER),
    DUST(17, 4696, AIR, EARTH),
    LAVA(18, 4699, EARTH, FIRE),
    STEAM(19, 4694, WATER, FIRE),
    SMOKE(20, 4697, FIRE, AIR),
    WRATH(21, 21880),
    SUNFIRE(22, 28929, FIRE),
    AETHER(23, 30842, COSMIC, SOUL);

    private static final String[] DEFAULT_STAFF_PATTERNS = {
        "Staff of {}",
        "{} battlestaff",
        "Mystic {} staff"
    };

    private static final Pattern TOME_OF_FIRE = Regex.getPatternForExactString("Tome of fire");
    private static final Pattern TOME_OF_WATER = Regex.getPatternForExactString("Tome of water");
    private static final Pattern TOME_OF_EARTH = Regex.getPatternForExactString("Tome of earth");
    private static final Pattern KODAI_WAND = Regex.getPatternForExactString("Kodai wand");
    private static final Pattern TWINFLAME_STAFF = Regex.getPatternForExactString("Twinflame staff");
    private static final Pattern RUNE_POUCH = Pattern.compile("(Divine )?rune pouch( \\(l\\))?", Pattern.CASE_INSENSITIVE);

    public final int pouchType;
    public final int itemId;
    private final String name;
    private final Collection<Rune> replaces;

    @Getter(value = AccessLevel.PRIVATE, lazy = true)
    private final Predicate<SpriteItem> infiniteSourcePredicate = buildEquipmentPredicate();

    Rune(int pouchType, int itemId, Rune... replaces) {
        this.pouchType = pouchType;
        this.itemId = itemId;
        this.name = name().charAt(0) + name().substring(1).toLowerCase() + " rune";
        this.replaces = Set.of(replaces);
    }

    public String getName() {
        return name;
    }

    /**
     * @return true if this Rune replaces other Runes.
     */
    public boolean isCombinationRune() {
        return !replaces.isEmpty();
    }

    /**
     * @return the item id of the associated rune item
     */
    public int getItemId() {
        return itemId;
    }

    /**
     * @param id an item id to retrieve the rune instance for
     * @return the rune instance or null if one is not found.
     */
    public static Rune byItemId(int id) {
        return Arrays.stream(values()).filter(rune -> rune.getItemId() == id).findFirst().orElse(null);
    }

    /**
     * Returns the quantity of the runes available from the players inventory, RunePouch, and equipment from staves.
     * <p>
     * This is a mildly expensive call.
     *
     * @param provider The List of SpriteItems to get the total quantity of
     * @return the number of runes available for use or Integer.MAX_VALUE if using an item providing unlimited runes.
     */
    public int getQuantity(List<SpriteItem> provider) {
        //Check if we have any infinite sources for our current rune type
        if (provider.stream().anyMatch(getInfiniteSourcePredicate())) {
            return Integer.MAX_VALUE;
        }

        var inventory = provider.stream()
            .filter(item -> item.getOrigin() == SpriteItem.Origin.INVENTORY)
            .collect(Collectors.toSet());

        //Base quantity of runes in inventory
        var count = Items.getQuantity(inventory, name);

        //Add any runes of this type in the rune pouch
        if (Items.contains(inventory, RUNE_POUCH)) {
            count += RunePouch.getQuantity(this);
        }

        //Check if we have any of the replacing runes
        for (var rune : getReplacingRunes()) {
            var quantity = rune.getQuantity(provider);

            //We can return early if we have a replacing rune with an infinite source
            if (quantity == Integer.MAX_VALUE) {
                return Integer.MAX_VALUE;
            }

            count += quantity;
        }

        // Bryophyta's staff
        if (this == Rune.NATURE && count == 0) {
            var equipment = provider.stream()
                .filter(item -> item.getOrigin() == SpriteItem.Origin.EQUIPMENT)
                .collect(Collectors.toSet());
            if (Items.contains(equipment, "Bryophyta's staff")) {
                // TODO: Cannot find where charges value is stored
                return 1;
            }
        }

        return count;
    }

    public int getQuantity() {
        var items = new ArrayList<SpriteItem>();
        items.addAll(Inventory.getItems());
        items.addAll(Equipment.getItems());
        return getQuantity(items);
    }

    private Predicate<SpriteItem> buildEquipmentPredicate() {
        return item -> {
            if (item.getOrigin() != SpriteItem.Origin.EQUIPMENT) {
                return false;
            }

            var definition = item.getDefinition();
            if (definition == null) {
                return false;
            }

            var name = definition.getName();
            if ("null".equals(name)) {
                return false;
            }

            for (var template : DEFAULT_STAFF_PATTERNS) {
                if (name.equalsIgnoreCase(template.replace("{}", name()))) {
                    return true;
                }
            }

            if (this == FIRE) {
                return TOME_OF_FIRE.matcher(name).find() || TWINFLAME_STAFF.matcher(name).find();
            }

            if (this == WATER) {
                return TOME_OF_WATER.matcher(name).find() || KODAI_WAND.matcher(name).find() || TWINFLAME_STAFF.matcher(name).find();
            }

            if (this == EARTH) {
                return TOME_OF_EARTH.matcher(name).find();
            }

            return false;
        };
    }

    /**
     * @return the runes that the rune instance replaces, empty if not a combo rune. eg. if this is a MIST rune, return AIR and WATER
     */
    public Set<Rune> getReplacedRunes() {
        return replaces.isEmpty() ? EnumSet.noneOf(Rune.class) : EnumSet.copyOf(replaces);
    }

    /**
     * @return the runes that replace the rune instance, empty if a combo rune or has no replacements. eg. if this is a WATER rune, return MIST, MUD and STEAM
     */
    public List<Rune> getReplacingRunes() {
        if (isCombinationRune()) {
            return Collections.emptyList();
        }
        return Arrays.stream(values()).filter(rune -> rune.getReplacedRunes().contains(this)).collect(Collectors.toList());
    }
}