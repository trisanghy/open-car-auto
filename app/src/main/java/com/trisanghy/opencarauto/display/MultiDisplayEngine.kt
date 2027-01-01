package com.trisanghy.opencarauto.display

import android.content.Context
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.os.Build
import android.view.Surface
import com.trisanghy.opencarauto.shell.ShellBootstrapConfig

data class SlotBounds(
    val slotIndex: Int,
    val left: Int,
    val top: Int,
    val width: Int,
    val height: Int
)

/**
 * Manages multiple independent VirtualDisplays with a 4-rung progressive flag fallback ladder
 * (Android 12–16+ ADD_TRUSTED_DISPLAY safe) and computes exact layout slot rectangles.
 */
class MultiDisplayEngine(context: Context) {

    private val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
    private val activeDisplays = mutableMapOf<Int, VirtualDisplay>()

    fun createSlotDisplay(
        slotIndex: Int,
        width: Int,
        height: Int,
        surface: Surface
    ): VirtualDisplay {
        releaseSlot(slotIndex)
        val dpi = computeSlotDpi(width, height)
        val name = "${ShellBootstrapConfig.VIRTUAL_DISPLAY_PREFIX}$slotIndex"
        val ladder = ShellBootstrapConfig.virtualDisplayFlagLadder(Build.VERSION.SDK_INT)

        var lastError: Throwable? = null
        for (flags in ladder) {
            try {
                val vd = displayManager.createVirtualDisplay(name, width, height, dpi, surface, flags)
                if (vd != null) {
                    activeDisplays[slotIndex] = vd
                    return vd
                }
            } catch (e: SecurityException) {
                lastError = e
            }
        }
        throw IllegalStateException("Cannot create VirtualDisplay for slot $slotIndex", lastError)
    }

    fun getDisplayId(slotIndex: Int): Int? = activeDisplays[slotIndex]?.display?.displayId

    fun releaseSlot(slotIndex: Int) {
        activeDisplays.remove(slotIndex)?.release()
    }

    fun releaseAll() {
        activeDisplays.values.forEach { it.release() }
        activeDisplays.clear()
    }

    companion object {
        fun computeSlotDpi(width: Int, height: Int): Int {
            val minSide = minOf(width, height).coerceAtLeast(1)
            return when {
                minSide >= 900 -> 240
                minSide >= 650 -> 200
                minSide >= 450 -> 180
                else -> 160
            }
        }

        fun computeSlotBounds(
            totalWidth: Int,
            totalHeight: Int,
            layoutId: String
        ): List<SlotBounds> = when (layoutId) {
            "focus" -> listOf(
                SlotBounds(0, 0, 0, totalWidth, totalHeight)
            )
            "balanced" -> {
                val half = totalWidth / 2
                listOf(
                    SlotBounds(0, 0, 0, half, totalHeight),
                    SlotBounds(1, half, 0, totalWidth - half, totalHeight)
                )
            }
            "drive_main" -> {
                val left = (totalWidth * 0.70f).toInt()
                listOf(
                    SlotBounds(0, 0, 0, left, totalHeight),
                    SlotBounds(1, left, 0, totalWidth - left, totalHeight)
                )
            }
            "dual_map_music" -> {
                val w0 = (totalWidth * 0.45f).toInt()
                val w1 = (totalWidth * 0.29f).toInt()
                listOf(
                    SlotBounds(0, 0, 0, w0, totalHeight),
                    SlotBounds(1, w0, 0, w1, totalHeight),
                    SlotBounds(2, w0 + w1, 0, totalWidth - w0 - w1, totalHeight)
                )
            }
            "wide_cockpit" -> {
                val w0 = (totalWidth * 0.25f).toInt()
                val w1 = (totalWidth * 0.50f).toInt()
                listOf(
                    SlotBounds(0, 0, 0, w0, totalHeight),
                    SlotBounds(1, w0, 0, w1, totalHeight),
                    SlotBounds(2, w0 + w1, 0, totalWidth - w0 - w1, totalHeight)
                )
            }
            "grid_4" -> {
                val hw = totalWidth / 2
                val hh = totalHeight / 2
                listOf(
                    SlotBounds(0, 0, 0, hw, hh),
                    SlotBounds(1, hw, 0, totalWidth - hw, hh),
                    SlotBounds(2, 0, hh, hw, totalHeight - hh),
                    SlotBounds(3, hw, hh, totalWidth - hw, totalHeight - hh)
                )
            }
            else -> listOf(SlotBounds(0, 0, 0, totalWidth, totalHeight))
        }
    }
}
