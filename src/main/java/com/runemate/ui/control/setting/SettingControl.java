package com.runemate.ui.control.setting;

import com.runemate.game.api.script.framework.listeners.*;
import com.runemate.game.api.script.framework.listeners.events.*;
import com.runemate.ui.setting.descriptor.open.*;
import com.runemate.ui.setting.open.*;
import java.util.*;
import java.util.regex.*;
import javafx.application.*;
import javafx.scene.*;

public interface SettingControl extends SettingsListener {

    SettingsManager manager();

    SettingsDescriptor group();

    SettingDescriptor setting();

    @Override
    default void onSettingsConfirmed() {

    }

    void onValueChanged(String value);

    @Override
    default void onSettingChanged(final SettingChangedEvent event) {
        if (Objects.equals(event.getGroup(), group().group().group()) && Objects.equals(event.getKey(), setting().key())) {
            Platform.runLater(() -> onValueChanged((String) event.getValue()));
        }

        if (event.getValue() == null) {
            return;
        }

        var dependencies = setting().dependencies();
        if (dependencies == null || dependencies.isEmpty()) {
            return;
        }

        for (var dependency : dependencies) {
            if (Objects.equals(dependency.group(), event.getGroup()) && Objects.equals(dependency.key(), event.getKey())) {
                var pattern = Pattern.compile(dependency.value());
                Platform.runLater(() -> ((Node) this).setVisible(pattern.matcher((String) event.getValue()).find()));
            }
        }
    }

    default boolean isDependencyMet() {
        final var dependencies = setting().dependencies();
        if (dependencies == null || dependencies.isEmpty()) {
            return true;
        }

        return dependencies.stream().allMatch(dependency -> Objects.equals(dependency.value(), manager().get(dependency.group(), dependency.key())));
    }
}
