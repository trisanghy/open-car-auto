package com.trisanghy.opencarauto.shell

object ShellBootstrapConfig {
    const val DAEMON_NICE_NAME = "car_shell_daemon"
    const val DAEMON_CLASS_NAME = "com.trisanghy.opencarauto.shell.ShellDaemon"
    const val SOCKET_NAME = "opencarauto_shell_ipc"
    const val VIRTUAL_DISPLAY_PREFIX = "opencarauto-vd-"

    // VirtualDisplay hidden flag constants (Android 12–16+)
    const val FLAG_PUBLIC = 1 shl 0
    const val FLAG_OWN_CONTENT_ONLY = 1 shl 3
    const val FLAG_AUTO_MIRROR = 1 shl 4
    const val FLAG_SUPPORTS_TOUCH = 1 shl 6
    const val FLAG_ROTATES_WITH_CONTENT = 1 shl 7
    const val FLAG_DESTROY_CONTENT_ON_REMOVAL = 1 shl 8
    const val FLAG_TRUSTED = 1 shl 10
    const val FLAG_OWN_DISPLAY_GROUP = 1 shl 11
    const val FLAG_ALWAYS_UNLOCKED = 1 shl 12
    const val FLAG_TOUCH_FEEDBACK_DISABLED = 1 shl 13
    const val FLAG_OWN_FOCUS = 1 shl 14
    const val FLAG_STEAL_TOP_FOCUS_DISABLED = 1 shl 16

    fun autoGrantCommands(packageName: String, listenerClassName: String): List<String> = listOf(
        "pm grant $packageName android.permission.WRITE_SECURE_SETTINGS",
        "appops set $packageName PROJECT_MEDIA allow",
        "dumpsys deviceidle whitelist +$packageName",
        "cmd notification allow_listener $packageName/$listenerClassName"
    )

    fun spawnDaemonCommand(packageName: String): String =
        "nohup sh -c 'CLASSPATH=$(pm path $packageName | head -n1 | cut -d: -f2) " +
            "app_process / --nice-name=$DAEMON_NICE_NAME $DAEMON_CLASS_NAME' >/dev/null 2>&1 &"

    /**
     * 4-rung progressive fallback ladder for Android 15 QPR2+ / 16 ADD_TRUSTED_DISPLAY restrictions.
     */
    fun virtualDisplayFlagLadder(sdkInt: Int): List<Int> {
        val base = FLAG_PUBLIC or
            FLAG_OWN_CONTENT_ONLY or
            FLAG_SUPPORTS_TOUCH or
            FLAG_ROTATES_WITH_CONTENT or
            FLAG_DESTROY_CONTENT_ON_REMOVAL or
            if (sdkInt >= 33) FLAG_TOUCH_FEEDBACK_DISABLED else 0

        val ladder = mutableListOf<Int>()
        if (sdkInt >= 34) {
            ladder += base or FLAG_TRUSTED or FLAG_OWN_DISPLAY_GROUP or
                FLAG_ALWAYS_UNLOCKED or FLAG_OWN_FOCUS or FLAG_STEAL_TOP_FOCUS_DISABLED
        }
        if (sdkInt >= 33) {
            ladder += base or FLAG_TRUSTED or FLAG_OWN_DISPLAY_GROUP or FLAG_ALWAYS_UNLOCKED
            ladder += base or FLAG_TRUSTED
        }
        ladder += base
        return ladder
    }
}
