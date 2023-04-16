package com.runemate.ui.control.setting;

import com.runemate.game.api.hybrid.*;
import com.runemate.game.api.hybrid.local.hud.interfaces.*;
import com.runemate.game.api.script.framework.core.*;
import com.runemate.ui.control.*;
import com.runemate.ui.setting.descriptor.open.*;
import com.runemate.ui.setting.open.*;
import java.util.*;
import java.util.regex.*;
import javafx.beans.property.*;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import lombok.*;
import lombok.experimental.*;
import lombok.extern.log4j.*;

@Log4j2
@Getter
@Accessors(fluent = true)
public class SettingEquipmentButton extends Button implements SettingControl {

    private final ObjectProperty<EquipmentLoadout> valueProperty;

    private final SettingsManager manager;
    private final SettingsDescriptor group;
    private final SettingDescriptor setting;

    public SettingEquipmentButton(BotPlatform bot, SettingsManager manager, SettingsDescriptor group, SettingDescriptor setting) {
        this.manager = manager;
        this.group = group;
        this.setting = setting;

        setText("Equipment");

        managedProperty().bind(visibleProperty());
        setDisable(setting.setting().disabled());
        setFocusTraversable(true);
        disableProperty().bind(manager.lockedProperty());

        valueProperty = new SimpleObjectProperty<>();

        var map = new EquipmentLoadout();
        for (var slot : Equipment.Slot.values()) {
            var existing = manager.get(group.group().group(), key(setting, slot));
            if (existing != null && !existing.isEmpty()) {
                map.put(slot, Pattern.compile(existing));
            }
        }
        valueProperty.set(map);
        valueProperty.addListener((obs, old, value) -> {
            for (var slot : Equipment.Slot.values()) {
                manager.remove(group.group().group(), key(setting, slot));
            }

            var i = 0;
            for (var slot : value.entrySet()) {
                if (slot.getValue() != null) {
                    log.trace("Setting {}.{} to {}", group.group().group(), key(setting, slot.getKey()), slot.getValue().pattern());
                    manager.set(group.group().group(), key(setting, slot.getKey()), slot.getValue().pattern());
                    i++;
                }
            }

            if (i > 0) {
                setText(i + " items");
            } else {
                setText("Not set");
            }
        });

        setOnAction(event -> {
            setText("Loading...");
            final var dialog = new SettingEquipmentDialog(bot, valueProperty.get());
            final var value = dialog.showAndWait();
            value.ifPresentOrElse(valueProperty::set, () -> valueProperty.set(new EquipmentLoadout()));
        });
    }

    private static String key(SettingDescriptor setting, Equipment.Slot slot) {
        return setting.setting().key() + "." + slot.name();
    }

    private static class SettingEquipmentDialog extends Dialog<EquipmentLoadout> {

        public SettingEquipmentDialog(final BotPlatform bot) {
            this(bot, new EquipmentLoadout());
        }

        public SettingEquipmentDialog(final BotPlatform bot, @NonNull EquipmentLoadout existing) {
            setTitle("Equipment selector");

            Map<Equipment.Slot, SlotControl> slots = new EnumMap<>(Equipment.Slot.class);
            for (var slot : Equipment.Slot.values()) {
                try {
                    var initial = bot.invokeAndWait(() -> existing.getDefinition(slot));
                    if (initial != null) {
                        slots.put(slot, new SlotControl(bot, slot, initial));
                    } else {
                        slots.put(slot, new SlotControl(bot, slot));
                    }
                } catch (Exception e) {
                    log.warn("Failed to look up existing ItemDefinition", e);
                }
            }

            var grid = new GridPane();
            var hConstraints = new ColumnConstraints(36, 36, 36);
            var vConstraints = new RowConstraints(36, 36, 36);
            grid.setVgap(1);
            grid.setHgap(1);
            grid.getColumnConstraints().add(hConstraints);
            grid.getRowConstraints().add(vConstraints);
            grid.setPadding(new Insets(4));
            grid.add(slots.get(Equipment.Slot.HEAD), 1, 0);
            grid.add(slots.get(Equipment.Slot.CAPE), 0, 1);
            grid.add(slots.get(Equipment.Slot.NECK), 1, 1);
            grid.add(slots.get(Equipment.Slot.AMMUNITION), 2, 1);
            grid.add(slots.get(Equipment.Slot.WEAPON), 0, 2);
            grid.add(slots.get(Equipment.Slot.BODY), 1, 2);
            grid.add(slots.get(Equipment.Slot.SHIELD), 2, 2);
            grid.add(slots.get(Equipment.Slot.LEGS), 1, 3);
            grid.add(slots.get(Equipment.Slot.HANDS), 0, 4);
            grid.add(slots.get(Equipment.Slot.FEET), 1, 4);
            grid.add(slots.get(Equipment.Slot.RING), 2, 4);

            var content = new VBox(4.0);
            content.getChildren().add(grid);

            final var refresh = new Button("Refresh");
            final var clear = new Button("Clear");

            refresh.setPrefWidth(110);
            clear.setPrefWidth(110);

            refresh.setOnAction(e -> slots.values().forEach(SlotControl::refresh));
            clear.setOnAction(e -> slots.values().forEach(SlotControl::clear));

            content.getChildren().addAll(refresh, clear);

            final var ok = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
            getDialogPane().getButtonTypes().add(ok);
            getDialogPane().setContent(content);
            setResultConverter(button -> {
                if (ok.equals(button)) {
                    return null;
                }

                var results = new EquipmentLoadout();
                for (var slot : slots.entrySet()) {
                    results.put(slot.getKey(), slot.getValue().getPattern());
                }
                return results;
            });
        }
    }
}
