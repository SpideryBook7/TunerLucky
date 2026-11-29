package com.spiderybook.tunerlucky.ui.overlay

import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.provider.Settings
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spiderybook.tunerlucky.data.AppContainer
import com.spiderybook.tunerlucky.data.PerformanceProfile
import com.spiderybook.tunerlucky.data.StatsData
import com.spiderybook.tunerlucky.domain.managers.PerformanceManager
import com.spiderybook.tunerlucky.ui.state.OverlayState
import com.spiderybook.tunerlucky.ui.theme.AccentBlue
import kotlinx.coroutines.launch

@Composable
internal fun PerformanceTab(stats: StatsData) {
    val hudConfig by OverlayState.hudConfig.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val libraryManager = remember { AppContainer.libraryManager(context) }

    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Rendimiento", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)

        GameHubStatRow("FPS", stats.fps, "CPU", stats.cpuFreq)
        GameHubStatRow("GPU", stats.gpuFreq, "RAM", stats.ramUsed)
        GameHubStatRow("TMP", stats.temperature, "BAT", stats.battery)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Mostrar HUD en Juego", color = Color.White, fontSize = 16.sp)
                Switch(
                    checked = hudConfig.isEnabled,
                    onCheckedChange = { isEnabled ->
                        OverlayState.hudConfig.value = hudConfig.copy(isEnabled = isEnabled)
                        scope.launch { libraryManager.setFpsCounter(isEnabled) }
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = AccentBlue)
                )
            }

            if (hudConfig.isEnabled) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        HudCheckbox("CPU", hudConfig.showCpu) { OverlayState.hudConfig.value = hudConfig.copy(showCpu = it) }
                        HudCheckbox("TMP", hudConfig.showTmp) { OverlayState.hudConfig.value = hudConfig.copy(showTmp = it) }
                        HudCheckbox("BAT", hudConfig.showBat) { OverlayState.hudConfig.value = hudConfig.copy(showBat = it) }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        HudCheckbox("GPU", hudConfig.showGpu) { OverlayState.hudConfig.value = hudConfig.copy(showGpu = it) }
                        HudCheckbox("FPS", hudConfig.showFps) { OverlayState.hudConfig.value = hudConfig.copy(showFps = it) }
                        HudCheckbox("RAM", hudConfig.showRam) { OverlayState.hudConfig.value = hudConfig.copy(showRam = it) }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
internal fun SettingsTab(stats: StatsData, performanceManager: PerformanceManager) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val currentHz = remember(stats) { readDisplayRefreshRate(context) }

    val isWifiOptEnabled = remember(stats) {
        Settings.Global.getInt(context.contentResolver, "wifi_suspend_optimizations_enabled", 1) == 0
    }

    val notificationManager = remember { context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager }
    val isDndActive = remember(stats) {
        notificationManager.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL
    }
    val isRotationLocked = remember(stats) {
        Settings.System.getInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 1) == 0
    }
    val isTouchBoosted = remember(stats) {
        Settings.System.getInt(context.contentResolver, "pointer_speed", 0) >= 5
    }

    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Ajustes de Sistema", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .padding(16.dp)
        ) {
            Text("Tasa de Refresco de Pantalla", color = Color.White, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HzButton("60Hz", currentHz == 60, Modifier.weight(1f)) {
                    scope.launch { performanceManager.set60Hz() }
                }
                HzButton("90Hz", currentHz == 90, Modifier.weight(1f)) {
                    scope.launch { performanceManager.set90Hz() }
                }
                HzButton("120Hz", currentHz in 115..125, Modifier.weight(1f)) {
                    scope.launch { performanceManager.set120Hz() }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            HzButton("144Hz Extremo", currentHz >= 140, Modifier.fillMaxWidth()) {
                scope.launch { performanceManager.set144Hz() }
            }
        }

        GameHubToggleRow(
            title = "Optimización de WiFi",
            checked = isWifiOptEnabled,
            onCheckedChange = { enable ->
                scope.launch {
                    if (enable) performanceManager.enableWifiGaming() else performanceManager.disableWifiGaming()
                }
            }
        )

        GameHubToggleRow(
            title = "Modo No Molestar (DND)",
            checked = isDndActive,
            onCheckedChange = { enable ->
                scope.launch {
                    if (enable) performanceManager.enableDoNotDisturb() else performanceManager.disableDoNotDisturb()
                }
            }
        )

        GameHubToggleRow(
            title = "Bloquear Rotación",
            checked = isRotationLocked,
            onCheckedChange = { locked ->
                scope.launch { performanceManager.setRotationLocked(locked) }
            }
        )

        GameHubToggleRow(
            title = "Respuesta Táctil Máxima",
            checked = isTouchBoosted,
            onCheckedChange = { boosted ->
                scope.launch { performanceManager.setTouchSensitivityBoost(boosted) }
            }
        )

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { scope.launch { performanceManager.clearRam() } }
                .background(AccentBlue.copy(alpha = 0.1f))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.Memory, contentDescription = null, tint = AccentBlue)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Liberar Memoria RAM Instante", color = AccentBlue, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
internal fun ProfilesTab(stats: StatsData, performanceManager: PerformanceManager) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val currentHz = remember(stats) { readDisplayRefreshRate(context) }

    val isWifiOptEnabled = remember(stats) {
        Settings.Global.getInt(context.contentResolver, "wifi_suspend_optimizations_enabled", 1) == 0
    }

    val activeProfile = remember(currentHz, isWifiOptEnabled) {
        when {
            currentHz == 60 -> PerformanceProfile.BATTERY
            currentHz >= 140 && isWifiOptEnabled -> PerformanceProfile.EXTREME
            currentHz >= 115 -> PerformanceProfile.PERFORMANCE
            else -> PerformanceProfile.BALANCED
        }
    }

    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Perfiles Inteligentes", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text("Aplica configuraciones completas de hardware al instante para optimizar tu sesión.", color = Color.Gray, fontSize = 12.sp)

        GameHubActionRow(
            title = "Ahorro de Batería",
            subtitle = "60Hz, Rendimiento Económico",
            icon = Icons.Default.Tune,
            isActive = activeProfile == PerformanceProfile.BATTERY,
            onClick = { scope.launch { performanceManager.applyProfile(PerformanceProfile.BATTERY) } }
        )
        GameHubActionRow(
            title = "Equilibrado",
            subtitle = "120Hz, Optimización Estándar",
            icon = Icons.Default.Tune,
            isActive = activeProfile == PerformanceProfile.BALANCED,
            onClick = { scope.launch { performanceManager.applyProfile(PerformanceProfile.BALANCED) } }
        )
        GameHubActionRow(
            title = "Rendimiento",
            subtitle = "120Hz, Modo Fijo de CPU Activo",
            icon = Icons.Default.Speed,
            isActive = activeProfile == PerformanceProfile.PERFORMANCE,
            onClick = { scope.launch { performanceManager.applyProfile(PerformanceProfile.PERFORMANCE) } }
        )
        GameHubActionRow(
            title = "Gaming Extremo",
            subtitle = "144Hz, Optimización WiFi y CPU al Máximo",
            icon = Icons.Default.Memory,
            isActive = activeProfile == PerformanceProfile.EXTREME,
            onClick = { scope.launch { performanceManager.applyProfile(PerformanceProfile.EXTREME) } }
        )
        GameHubActionRow(
            title = "Modo Esports (Competición)",
            subtitle = "144Hz + DNS 1.1.1.1 + Touch Boost + 0ms UI",
            icon = Icons.Default.Speed,
            isActive = false,
            onClick = { scope.launch { performanceManager.enableEsportsMode() } }
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
internal fun LSFGTab() {
    var isLsfgEnabled by remember { mutableStateOf(false) }
    var performanceMode by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Frame Generation", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text("Lossless Scaling Frame Generation (LSFG). Interpolate frames to double the smoothness.", color = Color.Gray, fontSize = 12.sp)

        GameHubToggleRow(
            title = "Enable LSFG (Beta)",
            checked = isLsfgEnabled,
            onCheckedChange = { isLsfgEnabled = it }
        )

        if (isLsfgEnabled) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .padding(16.dp)
            ) {
                Text("Optical Flow Mode", color = Color.White, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HzButton("Performance", performanceMode, Modifier.weight(1f)) {
                        performanceMode = true
                    }
                    HzButton("Quality", !performanceMode, Modifier.weight(1f)) {
                        performanceMode = false
                    }
                }
            }

            GameHubActionRow(
                title = "Vulkan Compute API",
                subtitle = "Engine: Ready",
                icon = Icons.Default.Layers,
                isActive = false,
                onClick = {}
            )

            Text(
                "Note: This feature is currently in architectural preview. The NDK interpolation engine will be connected in a future update.",
                color = AccentBlue,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

private fun readDisplayRefreshRate(context: Context): Int =
    runCatching {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        @Suppress("DEPRECATION")
        val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            context.display
        } else {
            wm.defaultDisplay
        }
        display?.refreshRate?.toInt() ?: 60
    }.getOrDefault(60)

