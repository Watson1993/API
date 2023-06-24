package com.runemate.ui.control.setting;

import com.runemate.game.api.script.framework.listeners.*;
import com.runemate.game.api.script.framework.listeners.events.*;
import com.runemate.ui.setting.descriptor.open.*;
import com.runemate.ui.setting.open.*;
import java.util.*;
import javafx.application.*;
import javafx.scene.*;
import javafx.scene.layout.*;

public interface SettingControl extends SettingsListener {

    SettingsManager manager();

    SettingsDescriptor group();

    SettingDescriptor setting();

    @Override
    default void onSettingsConfirmed() {

    }

    @Override
    default void onSettingChanged(final SettingChangedEvent event) {
        var dependencies = setting().dependencies();
        if (dependencies == null || dependencies.isEmpty()) {
            return;
        }

        for (var dependency : dependencies) {
            if (Objects.equals(dependency.group(), event.getGroup()) && Objects.equals(dependency.key(), event.getKey())) {
                Platform.runLater(() -> ((Node) this).setVisible(Objects.equals(dependency.value(), event.getValue())));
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
