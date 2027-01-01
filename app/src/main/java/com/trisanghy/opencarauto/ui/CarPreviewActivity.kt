package com.trisanghy.opencarauto.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trisanghy.opencarauto.car.CarAppCandidate
import com.trisanghy.opencarauto.car.CarScene
import com.trisanghy.opencarauto.car.InstalledAppScanner
import com.trisanghy.opencarauto.car.SceneCatalog

/**
 * Full-screen landscape Car OS preview so the user can test all 3 scenes,
 * 6 split-screen layouts, passenger mode, and launch auto-detected apps directly on the phone.
 */
class CarPreviewActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initialScene = intent.getStringExtra("scene")
            ?.let { name -> CarScene.entries.firstOrNull { it.name == name } }
            ?: CarScene.LAI_XE
        val initialLayout = intent.getStringExtra("layout") ?: "dual_map_music"
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Color(0xFF0F1117),
                    surface = Color(0xFF171A23),
                    primary = Color(0xFF7C5CFF),
                    secondary = Color(0xFF38BDF8)
                )
            ) {
                CarPreviewShell(
                    initialScene = initialScene,
                    initialLayout = initialLayout,
                    onExit = { finish() }
                )
            }
        }
    }
}

@Composable
private fun CarPreviewShell(
    initialScene: CarScene,
    initialLayout: String,
    onExit: () -> Unit
) {
    val context = LocalContext.current
    val installed = remember { InstalledAppScanner.scanInstalled(context) }
    var scene by remember { mutableStateOf(initialScene) }
    var layoutId by remember { mutableStateOf(initialLayout) }
    var passengerMode by remember { mutableStateOf(false) }

    val layout = SceneCatalog.layouts.firstOrNull { it.id == layoutId } ?: SceneCatalog.layouts[0]
    val defaultApps = remember(installed, scene) {
        InstalledAppScanner.pickDefaultForScene(installed, scene)
    }

    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF0F1117)) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Left vertical dock
            Column(
                modifier = Modifier
                    .width(96.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF161A24))
                    .border(1.dp, Color(0xFF282F42), RoundedCornerShape(14.dp))
                    .padding(8.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SceneCatalog.scenes.forEach { item ->
                        val active = scene == item
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (active) Color(0x387C5CFF) else Color.Transparent
                                )
                                .border(
                                    1.dp,
                                    if (active) Color(0xFF7C5CFF) else Color.Transparent,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { scene = item }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item.label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else Color(0xFF9CA3AF)
                            )
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = { passengerMode = !passengerMode },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (passengerMode) "HK: BẬT" else "HK: TẮT", fontSize = 10.sp)
                    }
                    OutlinedButton(onClick = onExit, modifier = Modifier.fillMaxWidth()) {
                        Text("Thoát", fontSize = 10.sp)
                    }
                }
            }

            // Main split-screen slots
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${scene.label} — ${layout.label}",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    SceneCatalog.layouts.forEach { preset ->
                        val active = layoutId == preset.id
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) Color(0xFF7C5CFF) else Color(0xFF1F2431))
                                .clickable { layoutId = preset.id }
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Text("${preset.slots} ô", fontSize = 11.sp, color = Color.White)
                        }
                    }
                }

                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    repeat(layout.slots) { index ->
                        val app: CarAppCandidate? = defaultApps.getOrNull(index)
                        val hideVideo = app?.category == "VIDEO" && scene != CarScene.DO_XE && !passengerMode
                        Column(
                            modifier = Modifier
                                .weight(if (index == 0 && layout.slots >= 2) 1.5f else 1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF181C27))
                                .border(1.dp, Color(0xFF2B3347), RoundedCornerShape(14.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Ô ${index + 1} • ${app?.label ?: "Chưa gán app"}",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF38BDF8)
                            )
                            Text(
                                text = when {
                                    hideVideo -> "Đang ẩn hình giữ tiếng khi xe chạy (bật Chế độ hành khách để xem)."
                                    app != null -> "Đã nhận diện gói: ${app.packageName}"
                                    else -> "Chưa tìm thấy app phù hợp trên máy — cài thêm Google Maps / VietMap / Spotify."
                                },
                                fontSize = 13.sp,
                                color = Color(0xFFE5E7EB)
                            )
                            if (app != null) {
                                Button(onClick = {
                                    val launch = context.packageManager.getLaunchIntentForPackage(app.packageName)
                                    if (launch != null) {
                                        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        context.startActivity(launch)
                                    }
                                }) {
                                    Text("Mở ${app.label}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
