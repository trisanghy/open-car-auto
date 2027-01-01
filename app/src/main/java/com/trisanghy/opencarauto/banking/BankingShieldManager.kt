package com.trisanghy.opencarauto.banking

import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings

data class SecurityState(
    val devOptionsEnabled: Boolean,
    val usbDebuggingEnabled: Boolean,
    val wirelessDebuggingEnabled: Boolean,
    val hasWriteSecureSettings: Boolean
) {
    val isBankingSafe: Boolean
        get() = !devOptionsEnabled && !usbDebuggingEnabled && !wirelessDebuggingEnabled
}

/**
 * Banking Shield compliant with Vietnam Circular 77/2025/TT-NHNN (VCB 91822, TCB, BIDV, VPBank NEO).
 * Disables all three debugging flags when leaving the car; saved pairing keys remain intact in /data/misc/adb.
 */
object BankingShieldManager {

    private const val PREFS_NAME = "banking_shield_prefs"
    private const val KEY_PRIMARY_PHONE = "is_primary_phone"
    private const val KEY_LAST_HEARTBEAT_MS = "last_heartbeat_ms"
    private const val HEARTBEAT_INTERVAL_MS = 5L * 24 * 60 * 60 * 1000 // 5 days (< 7-day ADB revoke)

    fun readState(context: Context): SecurityState {
        val cr = context.contentResolver
        return SecurityState(
            devOptionsEnabled = Settings.Global.getInt(cr, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) == 1,
            usbDebuggingEnabled = Settings.Global.getInt(cr, Settings.Global.ADB_ENABLED, 0) == 1,
            wirelessDebuggingEnabled = Settings.Global.getInt(cr, "adb_wifi_enabled", 0) == 1,
            hasWriteSecureSettings = context.checkSelfPermission(
                android.Manifest.permission.WRITE_SECURE_SETTINGS
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    fun isPrimaryPhone(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_PRIMARY_PHONE, true)

    fun setPrimaryPhone(context: Context, primary: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_PRIMARY_PHONE, primary)
            .apply()
    }

    fun engageShield(context: Context): Boolean {
        val cr = context.contentResolver
        return try {
            Settings.Global.putInt(cr, "adb_wifi_enabled", 0)
            Settings.Global.putInt(cr, Settings.Global.ADB_ENABLED, 0)
            Settings.Global.putInt(cr, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun restoreForCar(context: Context): Boolean {
        val cr = context.contentResolver
        return try {
            Settings.Global.putInt(cr, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 1)
            Settings.Global.putInt(cr, "adb_wifi_enabled", 1)
            recordHeartbeat(context)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun recordHeartbeat(context: Context, nowMs: Long = System.currentTimeMillis()) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_LAST_HEARTBEAT_MS, nowMs)
            .apply()
    }

    fun needsHeartbeat(lastHeartbeatMs: Long, nowMs: Long): Boolean =
        lastHeartbeatMs <= 0L || (nowMs - lastHeartbeatMs) >= HEARTBEAT_INTERVAL_MS
}
