package com.runemate.bot.test;


import com.runemate.ui.setting.*;
import com.runemate.ui.setting.annotation.*;

@SettingsGroup(group = "test")
public interface TestSettings extends Settings {

    @SettingsSection(name = "Some Settings Group", description = "A collection of some settings", position = 3)
    String someSettingsGroup = "someSettingsGroup";

    @Units(Units.TICKS)
    @Range(min = -100, max = 100, step = 5)
    @Setting(key = "level", name = "Test Level", description = "Test Level Descriptor", position = 1)
    default int level() {
        return 1;
    }

    @Setting(key = "naming", name = "Test Naming", description = "Test Naming Descriptor", position = 2)
    default String naming() {
        return "test";
    }

    @Setting(key = "testBoolean1", name = "testBoolean1", description = "Test Naming Descriptor", position = 4, section = someSettingsGroup)
    default boolean testBoolean1() {
        return true;
    }

    @Setting(key = "testBoolean2", name = "testBoolean2", description = "Test Naming Descriptor", position = 5, section = someSettingsGroup)
    default boolean testBoolean2() {
        return false;
    }

    @Setting(key = "testBoolean3", name = "testBoolean3", description = "Test Naming Descriptor", position = 6, section = someSettingsGroup)
    default boolean testBoolean3() {
        return true;
    }

}
