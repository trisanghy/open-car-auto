package com.trisanghy.opencarauto

import com.trisanghy.opencarauto.banking.BankingShieldManager
import com.trisanghy.opencarauto.car.CarScene
import com.trisanghy.opencarauto.car.InstalledAppScanner
import com.trisanghy.opencarauto.car.SceneCatalog
import com.trisanghy.opencarauto.display.MultiDisplayEngine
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
    fun multiDisplayEngineComputesValidSlotBoundsForAllLayouts() {
        val w = 1920
        val h = 720
        SceneCatalog.layouts.forEach { preset ->
            val bounds = MultiDisplayEngine.computeSlotBounds(w, h, preset.id)
            assertEquals(preset.slots, bounds.size)
            bounds.forEach { slot ->
                assertTrue(slot.left >= 0 && slot.top >= 0)
                assertTrue(slot.width > 0 && slot.height > 0)
                assertTrue(slot.left + slot.width <= w)
                assertTrue(slot.top + slot.height <= h)
            }
        }
        assertEquals(200, MultiDisplayEngine.computeSlotDpi(1280, 720))
        assertEquals(160, MultiDisplayEngine.computeSlotDpi(640, 360))
    }

    @Test
    fun installedAppScannerPicksSceneDefaults() {
        val defaults = InstalledAppScanner.pickDefaultForScene(
            InstalledAppScanner.knownApps,
            CarScene.LAI_XE
        )
        assertEquals(3, defaults.size)
        assertEquals("MAP", defaults[0].category)
        assertEquals("MAP", defaults[1].category)
        assertEquals("MUSIC", defaults[2].category)
    }

    @Test
    fun bankingHeartbeatTriggersAfterFiveDays() {
        val fiveDaysMs = 5L * 24 * 60 * 60 * 1000
        assertFalse(BankingShieldManager.needsHeartbeat(1000L, 1000L + fiveDaysMs - 1))
        assertTrue(BankingShieldManager.needsHeartbeat(1000L, 1000L + fiveDaysMs))
    }
}
