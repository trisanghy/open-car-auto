package com.trisanghy.opencarauto.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.trisanghy.opencarauto.banking.BankingShieldManager
import com.trisanghy.opencarauto.car.CarScene
import com.trisanghy.opencarauto.car.SceneCatalog
import com.trisanghy.opencarauto.coach.FloatingCoachService
import com.trisanghy.opencarauto.oem.OemPlaybook

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                OpenCarAutoHome()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OpenCarAutoHome() {
    val context = LocalContext.current
    val oem = remember { OemPlaybook.detect() }
    val steps = remember(oem) { OemPlaybook.stepsFor(oem) }
    var state by remember { mutableStateOf(BankingShieldManager.readState(context)) }
    var isPrimary by remember { mutableStateOf(BankingShieldManager.isPrimaryPhone(context)) }
    var selectedScene by remember { mutableStateOf(CarScene.LAI_XE) }
    var selectedLayout by remember { mutableStateOf(SceneCatalog.layouts[3].id) }
    var feedback by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Open Car Auto", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Device & OEM readiness
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Thiết bị nhận diện: ${oem.displayName}", fontWeight = FontWeight.SemiBold)
                    Text("Tùy chọn nhà phát triển: ${if (state.devOptionsEnabled) "Đã bật" else "Đang tắt"}")
                    Text("Gỡ lỗi không dây: ${if (state.wirelessDebuggingEnabled) "Đã bật" else "Đang tắt"}")
                    Text("Quyền WRITE_SECURE_SETTINGS: ${if (state.hasWriteSecureSettings) "Sẵn sàng" else "Chưa cấp (tự cấp sau ghép nối 6 số)"}")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(onClick = {
                            context.startForegroundService(Intent(context, FloatingCoachService::class.java))
                            runCatching { context.startActivity(OemPlaybook.buildIntent(steps[1])) }
                            feedback = "Đã mở Cài đặt kèm Coach theo dõi tự động."
                        }) {
                            Text("Chỉ đến tận răng")
                        }
                        OutlinedButton(onClick = {
                            state = BankingShieldManager.readState(context)
                        }) {
                            Text("Kiểm tra lại")
                        }
                    }
                }
            }

            // Banking Shield
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Banking Shield (TT 77/2025/TT-NHNN)", fontWeight = FontWeight.SemiBold)
                    Text(
                        if (state.isBankingSafe) {
                            "An toàn mở app ngân hàng (VCB, TCB, BIDV, VPBank)."
                        } else {
                            "Đang bật cờ gỡ lỗi — nên tắt trước khi mở app ngân hàng."
                        }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(if (isPrimary) "Chế độ: Máy chính" else "Chế độ: Máy phụ để trên xe")
                        Switch(
                            checked = isPrimary,
                            onCheckedChange = {
                                isPrimary = it
                                BankingShieldManager.setPrimaryPhone(context, it)
                            }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            val ok = BankingShieldManager.engageShield(context)
                            state = BankingShieldManager.readState(context)
                            feedback = if (ok) {
                                "Đã tắt sạch cả 3 cờ gỡ lỗi."
                            } else {
                                "Cần ghép nối ADB 6 số 1 lần để tự cấp WRITE_SECURE_SETTINGS."
                            }
                        }) {
                            Text("Tắt gỡ lỗi (Mở bank)")
                        }
                        OutlinedButton(onClick = {
                            val ok = BankingShieldManager.restoreForCar(context)
                            state = BankingShieldManager.readState(context)
                            feedback = if (ok) {
                                "Đã bật lại Gỡ lỗi không dây."
                            } else {
                                "Chưa có quyền WRITE_SECURE_SETTINGS."
                            }
                        }) {
                            Text("Bật lại khi lên xe")
                        }
                    }
                }
            }

            // 3 scenes + 6 layouts
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("3 cảnh sử dụng & 6 bố cục", fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SceneCatalog.scenes.forEach { scene ->
                            FilterChip(
                                selected = selectedScene == scene,
                                onClick = { selectedScene = scene },
                                label = { Text(scene.label) }
                            )
                        }
                    }
                    Text(selectedScene.description, style = MaterialTheme.typography.bodySmall)
                    SceneCatalog.layouts.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { layout ->
                                FilterChip(
                                    selected = selectedLayout == layout.id,
                                    onClick = { selectedLayout = layout.id },
                                    label = { Text(layout.label) }
                                )
                            }
                        }
                    }
                }
            }

            // OEM Steps
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Các bước cho ${oem.displayName}", fontWeight = FontWeight.SemiBold)
                    steps.forEachIndexed { idx, step ->
                        Text("${idx + 1}. ${step.title}: ${step.instruction}")
                    }
                }
            }

            // Vietnam car notes
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Lưu ý đầu xe phổ biến tại Việt Nam", fontWeight = FontWeight.SemiBold)
                    SceneCatalog.vietnamVehicleNotes.forEach { item ->
                        Text("• ${item.brand}: ${item.note}")
                    }
                }
            }

            feedback?.let {
                Text(it, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
