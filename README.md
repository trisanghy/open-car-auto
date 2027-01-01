# Open Car Auto

Ứng dụng thay thế Android Auto **All-in-One** (1 APK duy nhất, không cần root, **không cần cài thêm Shizuku**).

## Mục tiêu kiến trúc
- **Lõi giao thức Android Auto (AAP):** Kế thừa từ [prototux/AARE](https://github.com/prototux/AARE) (GPL-3.0-or-later), hỗ trợ USB AOA & Wireless AA, ép H.264 Baseline, cơ chế tải chứng chỉ động thay cert Google `CarService` hết hạn ngày 31/12/2026.
- **Không cần Shizuku:** Nhúng ADB không dây 6 số (`Kadb` / `ADBeesh`) + `ShellDaemon` nội bộ (`app_process` UID 2000) giao tiếp qua `LocalServerSocket`.
- **Đa màn hình ảo (`VirtualDisplay`):** Fallback 4 tầng an toàn cho Android 12–16+ (`ADD_TRUSTED_DISPLAY`), chạy song song 2 bản đồ + nhạc/YouTube.
- **3 cảnh sử dụng & 6 bố cục:** *Lái xe*, *Nhạc*, *Đỗ xe*.
- **Banking Shield (Thông tư 77/2025/TT-NHNN):** Tự tắt `adb_enabled`, `adb_wifi_enabled`, `development_settings_enabled` qua `WRITE_SECURE_SETTINGS` khi rời xe, tự bật lại khi lên xe, kèm nhịp giữ khóa 5 ngày/lần tránh hết hạn 7 ngày.
- **OEM Coach ("Chỉ đến tận răng"):** Tự nhận diện hãng máy tại Việt Nam (Xiaomi/HyperOS, Samsung One UI, OPPO/realme/OnePlus ColorOS, vivo) để nhảy thẳng đúng trang Cài đặt và theo dõi công tắc theo thời gian thực.

## Trạng thái
- **Giai đoạn 1 (Hiện tại):** Khung dự án Android Kotlin + Jetpack Compose, `OemPlaybook`, `ShellBootstrapConfig`, `ShellDaemon`, `BankingShieldManager`, `FloatingCoachService`, `SceneLayout`, `MainActivity` tiếng Việt, unit test và GitHub Actions CI build APK tự động.
