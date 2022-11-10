package com.runemate.bot.test;

import com.runemate.game.api.script.framework.*;
import com.runemate.ui.*;
import com.runemate.ui.setting.open.*;
import com.runemate.ui.setting.open.annotation.*;
import lombok.*;

/**
 * This bot can be used to test new features that you're working on.Recommend that you use this to make it obvious to the reviewer
 * how exactly the code change was tested.
 * <p>
 * The "testJar" gradle task will produce a jar containing this bot which you can place in a bot directory.
 * <p>
 * The following gradle command will build this bot and then launch the client:
 * testJar launch --args="--dev"
 */
public class FeatureTestBot extends LoopingBot {

    @SettingsProvider(mutableAfterStart = true)
    private ExampleSettings settings;

    @Override
    public void onStart(final String... arguments) {

    }

    @Override
    public void onLoop() {

        if (settings.testCheckbox()) {
            setStatus(settings.testText());
        }
    }

    private void setStatus(@NonNull String status) {
        getConfiguration().put("bot.status", status);
    }

    @SettingsGroup
    public interface ExampleSettings extends Settings {

        @Setting(key = "testCheckbox", title = "Test Checkbox")
        default boolean testCheckbox() {
            return true;
        }

        @Suffix(Suffix.PERCENT)
        @Range(min = 1, max = 10)
        @Setting(key = "testIntSpinner", title = "Test Integer")
        default int testIntSpinner() {
            return 1;
        }

        @Setting(key = "testDoubleSpinner", title = "Test Double")
        default double testDoubleSpinner() {
            return 1.15;
        }

        @Setting(key = "testText", title = "Test TextField")
        default String testText() {
            return "Default Text";
        }

        @Setting(key = "testPassword", title = "Test Password", secret = true)
        default String testPassword() {
            return "Default Text";
        }

    }
}
