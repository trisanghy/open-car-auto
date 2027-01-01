package com.trisanghy.opencarauto.car

import android.content.Context

data class CarAppCandidate(
    val packageName: String,
    val label: String,
    val category: String
)

/**
 * Automatically detects popular navigation and media apps installed on the phone
 * so the 3 scenes are pre-populated with zero manual setup.
 */
object InstalledAppScanner {

    val knownApps: List<CarAppCandidate> = listOf(
        CarAppCandidate("com.google.android.apps.maps", "Google Maps", "MAP"),
        CarAppCandidate("vn.vietmap.live", "VietMap Live", "MAP"),
        CarAppCandidate("com.waze", "Waze", "MAP"),
        CarAppCandidate("com.google.android.youtube", "YouTube", "VIDEO"),
        CarAppCandidate("com.google.android.apps.youtube.music", "YouTube Music", "MUSIC"),
        CarAppCandidate("com.spotify.music", "Spotify", "MUSIC"),
        CarAppCandidate("com.zing.mp3", "Zing MP3", "MUSIC"),
        CarAppCandidate("com.android.chrome", "Chrome", "BROWSER")
    )

    fun scanInstalled(context: Context): List<CarAppCandidate> {
        val pm = context.packageManager
        return knownApps.filter { candidate ->
            runCatching {
                pm.getPackageInfo(candidate.packageName, 0)
            }.isSuccess
        }
    }

    fun pickDefaultForScene(
        installed: List<CarAppCandidate>,
        scene: CarScene
    ): List<CarAppCandidate> = when (scene) {
        CarScene.LAI_XE -> {
            val maps = installed.filter { it.category == "MAP" }.take(2)
            val audio = installed.filter { it.category == "MUSIC" }
                .ifEmpty { installed.filter { it.category == "VIDEO" } }
                .take(1)
            maps + audio
        }
        CarScene.NHAC -> {
            val media = installed.filter { it.category == "MUSIC" }
                .ifEmpty { installed.filter { it.category == "VIDEO" } }
                .take(1)
            val map = installed.filter { it.category == "MAP" }.take(1)
            media + map
        }
        CarScene.DO_XE -> {
            val video = installed.filter { it.category == "VIDEO" || it.category == "BROWSER" }.take(2)
            if (video.isNotEmpty()) video else installed.take(2)
        }
    }
}
