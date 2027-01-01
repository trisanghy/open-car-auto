package com.trisanghy.opencarauto

import com.trisanghy.opencarauto.banking.BankingShieldManager
import com.trisanghy.opencarauto.car.SceneCatalog
import com.trisanghy.opencarauto.oem.OemFamily
import com.trisanghy.opencarauto.oem.OemPlaybook
import com.trisanghy.opencarauto.shell.ShellBootstrapConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreConfigTest {

    @Test
    fun detectsVietnamTopOems() {
        assertEquals(OemFamily.XIAOMI, OemPlaybook.detect("Xiaomi", "Redmi"))
        assertEquals(OemFamily.SAMSUNG, OemPlaybook.detect("samsung", "samsung"))
        assertEquals(OemFamily.COLOR_OS, OemPlaybook.detect("OPPO", "realme"))
        assertEquals(OemFamily.VIVO, OemPlaybook.detect("vivo", "iQOO"))
    }

    @Test
    fun shellBootstrapContainsFourGrantsAndFallbackLadder() {
        val cmds = ShellBootstrapConfig.autoGrantCommands(
            "com.trisanghy.opencarauto",
            "com.trisanghy.opencarauto.notify.CarNotificationService"
        )
        assertEquals(4, cmds.size)
        assertTrue(cmds.any { "WRITE_SECURE_SETTINGS" in it })
        assertTrue(cmds.any { "PROJECT_MEDIA" in it })
        assertTrue(ShellBootstrapConfig.virtualDisplayFlagLadder(35).size == 4)
        assertTrue(ShellBootstrapConfig.virtualDisplayFlagLadder(31).size == 1)
    }

    @Test
    fun sceneCatalogHasThreeScenesAndSixLayouts() {
        assertEquals(3, SceneCatalog.scenes.size)
        assertEquals(6, SceneCatalog.layouts.size)
    }

    @Test
    fun bankingHeartbeatTriggersAfterFiveDays() {
        val fiveDaysMs = 5L * 24 * 60 * 60 * 1000
        assertFalse(BankingShieldManager.needsHeartbeat(1000L, 1000L + fiveDaysMs - 1))
        assertTrue(BankingShieldManager.needsHeartbeat(1000L, 1000L + fiveDaysMs))
    }
}
