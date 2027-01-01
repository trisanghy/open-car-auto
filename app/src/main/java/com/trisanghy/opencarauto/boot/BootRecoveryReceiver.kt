package com.trisanghy.opencarauto.boot

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.trisanghy.opencarauto.banking.BankingShieldManager

/**
 * Re-enables Wireless Debugging on dedicated car phones after reboot when WRITE_SECURE_SETTINGS is granted.
 */
class BootRecoveryReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        if (!BankingShieldManager.isPrimaryPhone(context)) {
            BankingShieldManager.restoreForCar(context)
        }
    }
}
