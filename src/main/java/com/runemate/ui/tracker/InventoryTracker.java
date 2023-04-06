package com.runemate.ui.tracker;

import com.runemate.game.api.hybrid.entities.definitions.*;
import com.runemate.game.api.hybrid.local.hud.interfaces.*;
import com.runemate.game.api.hybrid.net.*;
import com.runemate.game.api.script.framework.*;
import com.runemate.game.api.script.framework.listeners.*;
import com.runemate.game.api.script.framework.listeners.events.*;
import java.util.*;
import java.util.concurrent.*;
import javafx.application.*;
import javafx.beans.binding.*;
import javafx.beans.property.*;
import javafx.beans.value.*;
import javafx.collections.*;
import lombok.*;
import lombok.experimental.*;
import lombok.extern.log4j.*;
import org.jetbrains.annotations.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@Log4j2
public class InventoryTracker implements InventoryListener, EquipmentListener, EngineListener {

    final AbstractBot bot;
    final ObservableMap<Integer, ItemTracker> items = FXCollections.observableMap(new ConcurrentHashMap<>());
    final IntegerProperty profit = new SimpleIntegerProperty(0);

    final Object LOCK = new Object();

    volatile boolean blocking = false;

    ItemEventFilter itemEventFilter = event -> {
        final var item = event.getItem();
        return item != null
            && !blocking
            && (item.getOrigin() == SpriteItem.Origin.INVENTORY
            || item.getOrigin() == SpriteItem.Origin.EQUIPMENT);
    };

    public InventoryTracker(final AbstractBot bot) {
        this.bot = bot;
        bot.getEventDispatcher().addListener(this);
    }

    @Nullable
    public synchronized ItemTracker getItem(int id) {
        var def = ItemDefinition.get(id);
        if (def == null) {
            return null;
        }
        if (def.isNoted()) {
            id = def.getUnnotedId();
            def = ItemDefinition.get(id);
            if (def == null) {
                return null;
            }
        }
        var item = items.get(id);
        if (item == null) {
            for (final var entry : items.entrySet()) {
                if (Objects.equals(entry.getValue().getName(), def.getName())) {
                    item = entry.getValue();
                    items.put(id, item);
                    break;
                }
            }
        }
        if (item == null) {
            final var lookup = def.isTradeable() ? GrandExchange.lookup(id) : null;
            item = new ItemTracker(id, def.getName(), lookup == null ? def.getShopValue() : lookup.getPrice());
            items.put(id, item);
        }
        return item;
    }

    @Override
    public void onItemEquipped(final ItemEvent event) {
        synchronized (LOCK) {
            log.info(items);
            //Inverse of inventory operations, so we don't have -1 when we equip an item
            final var item = getItem(event.getItem().getId());
            if (item != null && accept(event)) {
                log.debug("Negating ITEM_REMOVED {} {}", item.name, event.getQuantityChange());
                Platform.runLater(() -> {
                    update(item.quantity, event.getQuantityChange());
                    update(profit, item.value * event.getQuantityChange());
                });
            }
        }
    }

    @Override
    public void onItemUnequipped(final ItemEvent event) {
        synchronized (LOCK) {
            log.info(items);
            //Inverse of inventory operations, so we don't have +1 when we un-equip an item
            final var item = getItem(event.getItem().getId());
            if (item != null && accept(event)) {
                log.debug("Negating ITEM_ADDED {} {}", item.name, -event.getQuantityChange());
                Platform.runLater(() -> {
                    update(item.quantity, -event.getQuantityChange());
                    update(profit, item.value * -event.getQuantityChange());
                });
            }
        }
    }

    @Override
    public void onItemAdded(final ItemEvent event) {
        synchronized (LOCK) {
            log.info(items);
            final var item = getItem(event.getItem().getId());
            if (item != null && accept(event)) {
                log.debug("ITEM_ADDED {}", event);
                Platform.runLater(() -> {
                    update(item.quantity, event.getQuantityChange());
                    update(profit, item.value * event.getQuantityChange());
                });
            }
        }
    }

    @Override
    public void onItemRemoved(final ItemEvent event) {
        synchronized (LOCK) {
            log.info(items);
            final var item = getItem(event.getItem().getId());
            if (item != null && accept(event)) {
                log.debug("ITEM_REMOVED {}", event);
                update(item.quantity, -event.getQuantityChange());
                update(profit, item.value * -event.getQuantityChange());
            }
        }
    }

    private void update(@NonNull WritableNumberValue expr, int change) {
        final var current = expr.getValue().intValue();
        expr.setValue(current + change);
    }

    @Override
    public void onTickStart() {
        blocking = Bank.isOpen() || DepositBox.isOpen() || GrandExchange.isOpen();
    }

    public void setItemEventFilter(final ItemEventFilter filter) {
        this.itemEventFilter = filter;
    }

    private boolean accept(@NonNull ItemEvent event) {
        return itemEventFilter.test(event);
    }

    @Value
    public static class ItemTracker {

        int id;
        String name;
        int value;
        IntegerProperty quantity = new SimpleIntegerProperty(0);
        BooleanBinding showing = quantity.isNotEqualTo(0);
    }
}
