package com.runemate.ui.control.setting;

import com.runemate.game.api.hybrid.location.*;
import com.runemate.game.api.hybrid.region.*;
import com.runemate.game.api.hybrid.util.*;
import com.runemate.game.api.script.framework.core.*;
import com.runemate.ui.control.*;
import com.runemate.ui.setting.descriptor.open.*;
import com.runemate.ui.setting.open.*;
import com.google.common.base.*;
import lombok.*;
import lombok.experimental.*;
import lombok.extern.log4j.*;

@Getter
@Log4j2(topic = "DefaultUI")
@Accessors(fluent = true)
public class SettingPositionButton extends ValueButton<Coordinate> implements SettingControl {
    private final SettingsManager manager;
    private final SettingsDescriptor group;
    private final SettingDescriptor setting;


    public SettingPositionButton(BotPlatform bot, SettingsManager manager, SettingsDescriptor group, SettingDescriptor setting) {
        super(() -> sneakyCoordinate(bot), new CoordinateSettingConverter());
        this.manager = manager;
        this.group = group;
        this.setting = setting;

        managedProperty().bind(visibleProperty());
        setDisable(setting.setting().disabled());
        setFocusTraversable(true);
        disableProperty().bind(manager.lockedProperty());

        valueProperty().addListener((obs, old, value) -> {
            var text = getValueString();
            if (Strings.isNullOrEmpty(text)) {
                manager.remove(group, setting);
            } else {
                manager.set(group, setting, text);
            }
        });

        if (!isDependencyMet()) {
            setVisible(false);
        }

        var initialText = manager.get(group, setting);
        if (initialText != null && !initialText.isEmpty()) {
            try {
                var parsed = getSettingConverter().fromString(initialText, Coordinate.class);
                if (parsed != null) {
                    setValue((Coordinate) parsed);
                }
            } catch (Exception e) {
                log.warn("Error parsing Coordinate from input {}", initialText, e);
            }
        }
    }

    @Override
    public void onValueChanged(final String value) {
        try {
            var coordinate = (Coordinate) getSettingConverter().fromString(value, Coordinate.class);
            if (coordinate != null && !Objects.equal(coordinate, getValue())) {
                setValue(coordinate);
            }
        } catch (Exception e) {
            log.warn("Failed to parse Coordinate from {}", value, e);
        }
    }

    @SneakyThrows
    private static Coordinate sneakyCoordinate(BotPlatform platform) {
        return platform.invokeAndWait(() -> {
            final var local = Players.getLocal();
            return local != null ? local.getPosition() : null;
        });
    }
}
