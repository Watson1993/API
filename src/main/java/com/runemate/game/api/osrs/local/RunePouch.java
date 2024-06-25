package com.runemate.game.api.osrs.local;

import static com.runemate.game.api.hybrid.local.VarbitID.*;

import com.runemate.game.api.hybrid.local.*;
import java.util.*;
import lombok.*;
import org.jetbrains.annotations.*;

public class RunePouch {

    private static final Pattern ITEM_PATTERN = Pattern.compile("^(Divine )?[Rr]une pouch$");
    private static final Pattern OPEN_TITLE_PATTERN = Pattern.compile("(Divine )?Rune Pouch");
    private static final int OPENED_POUCH_CONTAINER = 190;
    private static final int MAX_RUNE_AMOUNT = 16000;


    private RunePouch() {
    }

    @Nullable
    public static Rune getRune(Slot slot) {
        return slot.getRune();
    }

    public static int getQuantity(Slot slot) {
        return slot.getQuantity();
    }

    public static int getQuantity(Rune rune) {
        for (final Slot slot : Slot.values()) {
            if (slot.getRune() == rune) {
                return slot.getQuantity();
            }
        }
        return 0;
    }

    public static boolean isEmpty() {
        return Arrays.stream(Slot.values()).allMatch(slot -> slot.getQuantity() == 0);
    }

    public static int getEmptySlots() {
        return (int) Arrays.stream(Slot.values()).filter(slot -> slot.getQuantity() == 0).count();
    }
    
    /*
     * @return true if Rune Pouch was completely emptied
     */
    public static boolean emptyAll(){
        SpriteItem pouch = getInventoryItem();
        return pouch != null && pouch.interact("Empty") && Execution.delayUntil(RunePouch::isEmpty, 700);
    }

    /*
     * Opens Rune Pouch fill interface
     * @return true if open action was successful
     */
    public static boolean open(){
        SpriteItem pouch = getInventoryItem();
        if(pouch != null && pouch.interact("Open"))
            return Execution.delayUntil(RunePouchExt::isOpen, 2000);
        return false;
    }

    /*
     * Uses PlayerSense to decide how to close the interface.
     * @return true if close action was successful
     */
    public static boolean close(){
        return close(PlayerSense.getAsBoolean(PlayerSense.Key.CLOSE_BANK_WITH_ESCAPE));
    }

    /*
     * @param hotkey Whether the close should use the hotkey or not
     * @return true if close action was successful
     */
    public static boolean close(boolean hotkey){
        if (hotkey && OptionsTab.AllSettings.INTERFACES_CLOSABLE_WITH_ESCAPE.isEnabled()) {
            return Keyboard.typeKey(KeyEvent.VK_ESCAPE) && Execution.delayWhile(RunePouchExt::isOpen, 2000, 2500);
        } else {
            InterfaceComponent button = Interfaces.newQuery()
                    .containers(OPENED_POUCH_CONTAINER)
                    .grandchildren(true)
                    .types(InterfaceComponent.Type.SPRITE)
                    .actions("Close")
                    .visible()
                    .results()
                    .first();
            return button != null && button.interact("Close") && Execution.delayWhile(Bank::isOpen, 2000);
        }
    }

    public static SpriteItem getInventoryItem(){
        return Inventory.newQuery().names(ITEM_PATTERN).results().first();
    }

    /*
     * @return true RunePouch interface is open
     */
    public static boolean isOpen(){
        return !Interfaces.newQuery()
                .containers(OPENED_POUCH_CONTAINER)
                .grandchildren(true)
                .types(InterfaceComponent.Type.LABEL)
                .texts(OPEN_TITLE_PATTERN)
                .visible()
                .results()
                .isEmpty();
    }

    @AllArgsConstructor
    public enum Slot {
        ONE(RUNE_POUCH_RUNE1, RUNE_POUCH_AMOUNT1),
        TWO(RUNE_POUCH_RUNE2, RUNE_POUCH_AMOUNT2),
        THREE(RUNE_POUCH_RUNE3, RUNE_POUCH_AMOUNT3),
        FOUR(RUNE_POUCH_RUNE4, RUNE_POUCH_AMOUNT4);

        private final VarbitID type;
        private final VarbitID quantity;

        public Rune getRune() {
            final Varbit varbit = Varbits.load(type.getId());
            if (varbit != null) {
                final int value = varbit.getValue();
                for (final Rune rune : Rune.values()) {
                    if (rune.pouchType == value) {
                        return rune;
                    }
                }
            }
            return null;
        }

        public int getQuantity() {
            final Varbit varbit = Varbits.load(quantity.getId());
            return varbit == null ? 0 : varbit.getValue();
        }

        /*
         * @return true if able to empty slot
         */
        public static boolean empty(){
            if(!RunePouch.isOpen())
                return false;
            InterfaceComponent slotInterface = Interfaces.getAt(190, 4, slot.ordinal());
            return slotInterface != null && slotInterface.interact("Withdraw-All") && Execution.delayUntil(()->slotInterface.getActions().isEmpty(), 700);
        }

        /*
         * @return true if able to fill rune from Inventory
         */
        public boolean refill(){
            int initialQuantity = getQuantity();
            if(initialQuantity == 0 || initialQuantity == MAX_RUNE_AMOUNT)
                return false;
            if(RunePouch.isOpen()){
                InterfaceComponent runePouchInventory = Interfaces.getAt(190, 8);
                if(inventory == null || !runePouchInventory.isVisible())
                    return false;
                InterfaceComponent item = runePouchInventory.getChildren().stream().filter(child -> child.getContainedItemId == getRune.getId()).findFirst().orElse(null);
                return item != null && item.interact("Store-All") && Execution.delayUntil(() -> getQuantity() > initialQuantity, 700);
            } else {
                SpriteItem pouch = RunePouch.getInventoryItem();
                SpriteItem rune = Inventory.newQuery().names(getRune().getName()).results().first();
                return pouch != null 
                    && rune != null 
                    && rune.interact("Use")
                    && Execution.delayUntil(Inventory::isItemSelected, 700)
                    && pouch.interact("Use",Pattern.compile(".*->.*"))
                    && Execution.delayUntil(()->!rune.isValid() || getQuantity() > initialQuantity, 700);
            }
        }

        /*
         * @return true if able to fill rune from Inventory
         */
        public boolean fill(Rune rune){
            if(getQuantity() > 0)
                return refill();
            if(RunePouch.isOpen()){
                InterfaceComponent runePouchInventory = Interfaces.getAt(190, 8);
                if(inventory == null || !runePouchInventory.isVisible())
                    return false;
                InterfaceComponent item = runePouchInventory.getChildren().stream().filter(child -> child.getContainedItemId == rune.getId()).findFirst().orElse(null);
                return item != null && item.interact("Store-All") && Execution.delayUntil(() -> getQuantity() > initialQuantity, 700);
            } else {
                SpriteItem pouch = RunePouch.getInventoryItem();
                SpriteItem rune = Inventory.newQuery().names(rune.getName()).results().first();
                return pouch != null 
                    && rune != null 
                    && rune.interact("Use")
                    && Execution.delayUntil(Inventory::isItemSelected, 700)
                    && pouch.interact("Use",Pattern.compile(".*->.*"))
                    && Execution.delayUntil(()->!rune.isValid() || getQuantity() > initialQuantity, 700);
            }
        }


        @Override
        public String toString() {
            return "RunePouch.Slot." + name();
        }
    }
}
