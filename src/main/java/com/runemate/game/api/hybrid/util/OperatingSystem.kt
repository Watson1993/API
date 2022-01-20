package com.runemate.game.api.hybrid.util

object OperatingSystem {

    @JvmStatic
    val name by lazy { System.getProperty("os.name") }

    @JvmStatic
    val isLinux by lazy { name.startsWith("Linux") }

    @JvmStatic
    val isWindows by lazy { name.startsWith("Windows") }

    @JvmStatic
    val isMac by lazy { name == "Mac OS X" }

}