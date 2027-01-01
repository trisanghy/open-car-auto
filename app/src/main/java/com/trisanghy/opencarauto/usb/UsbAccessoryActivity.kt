package com.trisanghy.opencarauto.usb

import android.app.Activity
import android.os.Bundle
import android.widget.Toast

/**
 * Entry point when a car head unit triggers USB Open Accessory mode (AOA).
 */
class UsbAccessoryActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Toast.makeText(this, "Đã nhận kết nối USB Android Auto", Toast.LENGTH_SHORT).show()
        finish()
    }
}
