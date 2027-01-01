package com.trisanghy.opencarauto.car

enum class CarScene(val label: String, val description: String) {
    LAI_XE("Lái xe", "Bản đồ chính + bản đồ phụ / tốc độ + thẻ nhạc gọn"),
    NHAC("Nhạc", "YouTube / Spotify / Zing MP3 lớn + bản đồ thu nhỏ"),
    DO_XE("Đỗ xe", "Toàn màn hình video, trình duyệt hoặc bất kỳ app nào")
}

data class CarLayoutPreset(
    val id: String,
    val label: String,
    val slots: Int
)

data class VehicleQuirkNote(
    val brand: String,
    val note: String
)

object SceneCatalog {
    val scenes: List<CarScene> = CarScene.entries

    val layouts: List<CarLayoutPreset> = listOf(
        CarLayoutPreset("focus", "Tập trung (1 ô)", 1),
        CarLayoutPreset("balanced", "Cân đôi (50/50)", 2),
        CarLayoutPreset("drive_main", "Bản đồ lớn + Nhạc (70/30)", 2),
        CarLayoutPreset("dual_map_music", "2 Bản đồ + Nhạc", 3),
        CarLayoutPreset("wide_cockpit", "Buồng lái siêu rộng", 3),
        CarLayoutPreset("grid_4", "Đa nhiệm 4 ô", 4)
    )

    val vietnamVehicleNotes: List<VehicleQuirkNote> = listOf(
        VehicleQuirkNote("VinFast VF 8 / VF 9", "Dùng cổng USB-A phía ghế lái để truyền dữ liệu (tránh cổng ghế phụ)."),
        VehicleQuirkNote("Hyundai / Kia", "NX4E cần gửi 1 khung AAP mỗi lần truyền USB; rút cắm lại nếu đổi cert."),
        VehicleQuirkNote("Mazda", "CMU7 yêu cầu chứng chỉ AA mới; ép H.264 Baseline để không đen màn."),
        VehicleQuirkNote("Toyota / Ford", "Tự tải chứng chỉ AA mới nhất (tránh cert cũ hết hạn 31/12/2026).")
    )
}
