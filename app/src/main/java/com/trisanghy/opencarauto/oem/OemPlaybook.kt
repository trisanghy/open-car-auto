package com.trisanghy.opencarauto.oem

import android.content.ComponentName
import android.content.Intent
import android.os.Build
import android.provider.Settings

enum class OemFamily(val displayName: String) {
    XIAOMI("Xiaomi / Redmi / POCO (HyperOS / MIUI)"),
    SAMSUNG("Samsung (One UI)"),
    COLOR_OS("OPPO / realme / OnePlus (ColorOS)"),
    VIVO("vivo / iQOO (FuntouchOS / OriginOS)"),
    GENERIC("Android gốc / hãng khác")
}

data class OemStep(
    val title: String,
    val instruction: String,
    val intentAction: String,
    val fallbackComponent: Pair<String, String>? = null
)

object OemPlaybook {

    const val PROP_XIAOMI_ADB_INPUT = "persist.security.adbinput"
    const val PROP_COLOROS_PERMISSION_MONITOR = "persist.sys.permission.enable"
    const val SAMSUNG_AUTO_BLOCKER_PACKAGE = "com.samsung.android.rampart"

    fun detect(manufacturer: String = Build.MANUFACTURER, brand: String = Build.BRAND): OemFamily {
        val m = "$manufacturer $brand".lowercase()
        return when {
            listOf("xiaomi", "redmi", "poco").any { it in m } -> OemFamily.XIAOMI
            "samsung" in m -> OemFamily.SAMSUNG
            listOf("oppo", "realme", "oneplus").any { it in m } -> OemFamily.COLOR_OS
            listOf("vivo", "iqoo").any { it in m } -> OemFamily.VIVO
            else -> OemFamily.GENERIC
        }
    }

    fun stepsFor(family: OemFamily): List<OemStep> {
        val commonDevStep = OemStep(
            title = "Bật Tùy chọn nhà phát triển",
            instruction = when (family) {
                OemFamily.XIAOMI -> "Chạm 7 lần vào dòng \"Phiên bản HyperOS / MIUI\"."
                OemFamily.SAMSUNG -> "Vào Thông tin phần mềm, chạm 7 lần vào \"Số hiệu bản tạo\"."
                OemFamily.COLOR_OS -> "Vào Phiên bản, chạm 7 lần vào \"Số bản dựng\"."
                OemFamily.VIVO -> "Vào Thông tin phần mềm, chạm 7 lần vào \"Số hiệu bản tạo\"."
                OemFamily.GENERIC -> "Chạm 7 lần vào \"Số bản dựng\"."
            },
            intentAction = Settings.ACTION_DEVICE_INFO_SETTINGS
        )

        val wirelessAdbStep = OemStep(
            title = "Bật Gỡ lỗi không dây & nhập mã 6 số",
            instruction = "Gạt bật \"Gỡ lỗi không dây\", chạm vào chữ \"Gỡ lỗi không dây\" rồi chọn \"Ghép nối thiết bị bằng mã ghép nối\".",
            intentAction = Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS
        )

        val oemExtraStep = when (family) {
            OemFamily.XIAOMI -> OemStep(
                title = "Bật Gỡ lỗi USB (Cài đặt bảo mật) & Tự khởi chạy",
                instruction = "Bật \"Gỡ lỗi USB (Cài đặt bảo mật)\" (cần SIM + Mi Account) để tiêm cảm ứng đa điểm mượt.",
                intentAction = Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS,
                fallbackComponent = "com.miui.securitycenter" to
                    "com.miui.permcenter.autostart.AutoStartManagementActivity"
            )
            OemFamily.SAMSUNG -> OemStep(
                title = "Tắt Tự động chặn & chỉnh USB mặc định",
                instruction = "Tắt \"Tự động chặn\" (Auto Blocker — One UI 8.5+ nhớ tắt tự bật lại sau 30 phút). Đặt Cấu hình USB mặc định là \"Không truyền dữ liệu\".",
                intentAction = Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS
            )
            OemFamily.COLOR_OS -> OemStep(
                title = "Bật Tắt giám sát quyền",
                instruction = "Gạt bật \"Tắt giám sát quyền\" (hoặc \"Disable system optimization\"). Nếu bị ẩn, tạm chuyển ngôn ngữ máy sang English.",
                intentAction = Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS
            )
            OemFamily.VIVO -> OemStep(
                title = "Cho phép chạy nền & Tự khởi chạy",
                instruction = "Chọn \"Không hạn chế pin\" để tránh hệ thống tự đóng tiến trình kết nối xe.",
                intentAction = Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS
            )
            OemFamily.GENERIC -> OemStep(
                title = "Tối ưu pin nền",
                instruction = "Cho phép Open Car Auto chạy nền không bị hạn chế.",
                intentAction = Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS
            )
        }

        return listOf(commonDevStep, wirelessAdbStep, oemExtraStep)
    }

    fun buildIntent(step: OemStep): Intent {
        step.fallbackComponent?.let { (pkg, cls) ->
            return Intent().apply {
                component = ComponentName(pkg, cls)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        return Intent(step.intentAction).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
}
