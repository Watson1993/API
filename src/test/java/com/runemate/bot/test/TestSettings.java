package com.runemate.bot.test;


import com.runemate.ui.setting.*;
import com.runemate.ui.setting.annotation.*;

@SettingsGroup(group = "test")
public interface TestSettings extends Settings {

    @SettingsSection(name = "Some Settings Group", description = "A collection of some settings", position = 2)
    String someSettingsGroup = "someSettingsGroup";

    @Units(Units.TICKS)
    @Range(min = 1, max = 100, step = 5)
    @Setting(key = "level", name = "Test Level", description = "Test Level Descriptor", position = 1)
    default int level() {
        return 1;
    }

    @Setting(key = "naming", name = "Test Naming", description = "Test Naming Descriptor", position = 3, section = someSettingsGroup)
    default String naming() {
        return "test";
    }

}
