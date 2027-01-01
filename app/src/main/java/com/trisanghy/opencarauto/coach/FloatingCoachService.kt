package com.trisanghy.opencarauto.coach

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.trisanghy.opencarauto.banking.BankingShieldManager

/**
 * Foreground coach service that polls Settings.Global every 300ms while onboarding
 * and notifies the user immediately when each required toggle is completed.
 */
class FloatingCoachService : Service() {

    private val handler = Handler(Looper.getMainLooper())
    private var lastReady = false

    private val pollRunnable = object : Runnable {
        override fun run() {
            val state = BankingShieldManager.readState(this@FloatingCoachService)
            val ready = state.devOptionsEnabled && state.wirelessDebuggingEnabled
            if (ready != lastReady) {
                lastReady = ready
                updateNotification(
                    if (ready) {
                        "Đã bật Gỡ lỗi không dây — chọn Ghép nối thiết bị bằng mã 6 số."
                    } else {
                        "Mở Tùy chọn nhà phát triển và gạt bật Gỡ lỗi không dây."
                    }
                )
            }
            handler.postDelayed(this, POLL_INTERVAL_MS)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ensureChannel()
        startForeground(
            NOTIFICATION_ID,
            buildNotification("Đang theo dõi thiết lập tự động (chỉ cần gạt công tắc)...")
        )
        handler.removeCallbacks(pollRunnable)
        handler.post(pollRunnable)
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        handler.removeCallbacks(pollRunnable)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun ensureChannel() {
        val manager = getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Hướng dẫn cài đặt tự động",
            NotificationManager.IMPORTANCE_LOW
        )
        manager.createNotificationChannel(channel)
    }

    private fun updateNotification(message: String) {
        val manager = getSystemService(NotificationManager::class.java) ?: return
        manager.notify(NOTIFICATION_ID, buildNotification(message))
    }

    private fun buildNotification(message: String): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentTitle("Open Car Auto — Coach")
            .setContentText(message)
            .setOngoing(true)
            .build()

    companion object {
        private const val CHANNEL_ID = "open_car_auto_coach"
        private const val NOTIFICATION_ID = 1001
        private const val POLL_INTERVAL_MS = 300L
    }
}
