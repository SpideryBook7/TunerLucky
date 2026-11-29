package com.spiderybook.tunerlucky.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spiderybook.tunerlucky.data.AppContainer
import com.spiderybook.tunerlucky.data.StatsData
import com.spiderybook.tunerlucky.domain.managers.PerformanceManager
import com.spiderybook.tunerlucky.shizuku.ShizukuManager
import com.spiderybook.tunerlucky.ui.overlay.LSFGTab
import com.spiderybook.tunerlucky.ui.overlay.PerformanceTab
import com.spiderybook.tunerlucky.ui.overlay.ProfilesTab
import com.spiderybook.tunerlucky.ui.overlay.SettingsTab
import com.spiderybook.tunerlucky.ui.overlay.TabIcon

@Composable
fun OverlayMenu(
    stats: StatsData,
    onClose: () -> Unit,
    onExpandedChange: (Boolean) -> Unit = {}
) {
    val performanceManager = remember { AppContainer.performanceManager }
    var isExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = if (isExpanded) Modifier.fillMaxSize() else Modifier.wrapContentSize(),
        contentAlignment = Alignment.CenterEnd
    ) {
        if (isExpanded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            isExpanded = false
                            onExpandedChange(false)
                        }
                    )
            )

            Box(
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
            ) {
                GameHubPanel(
                    stats = stats,
                    performanceManager = performanceManager,
                    onClose = {
                        isExpanded = false
                        onExpandedChange(false)
                    },
                    onExit = onClose
                )
            }
        } else {
            EdgeSwipeTrigger(
                onClick = {
                    isExpanded = true
                    onExpandedChange(true)
                }
            )
        }
    }
}

@Composable
private fun EdgeSwipeTrigger(onClick: () -> Unit) {
    var lastSwipeTime by remember { mutableStateOf(0L) }

    Box(
        modifier = Modifier
            .width(8.dp)
            .height(90.dp)
            .clip(RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color(0xFF4F7BFF).copy(alpha = 0.3f),
                        Color(0xFF9A57FF).copy(alpha = 0.5f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    listOf(
                        Color(0xFF4F7BFF).copy(alpha = 0.4f),
                        Color(0xFF9A57FF).copy(alpha = 0.4f)
                    )
                ),
                shape = RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp)
            )
            .pointerInput(Unit) {
                detectHorizontalDragGestures { _, dragAmount ->
                    if (dragAmount < -3) {
                        val now = System.currentTimeMillis()
                        if (now - lastSwipeTime < 1000) {
                            onClick()
                            lastSwipeTime = 0L
                        } else {
                            lastSwipeTime = now
                        }
                    }
                }
            }
            .clickable {
                val now = System.currentTimeMillis()
                if (now - lastSwipeTime < 1000) {
                    onClick()
                    lastSwipeTime = 0L
                } else {
                    lastSwipeTime = now
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(1.5.dp)
                .height(30.dp)
                .clip(RoundedCornerShape(1.dp))
                .background(Color.White.copy(alpha = 0.7f))
        )
    }
}

@Composable
private fun GameHubPanel(
    stats: StatsData,
    performanceManager: PerformanceManager,
    onClose: () -> Unit,
    onExit: () -> Unit
) {
    var currentTab by remember { mutableIntStateOf(0) }
    val shizukuConnected by ShizukuManager.isServiceConnected.collectAsState()

    Row(
        modifier = Modifier
            .fillMaxHeight()
            .width(360.dp)
            .clip(RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp))
            .background(Color(0xFF0A0F1D).copy(alpha = 0.95f))
    ) {
        Column(
            modifier = Modifier
                .width(60.dp)
                .fillMaxHeight()
                .background(Color(0xFF131A2B)),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Minimize", tint = Color.White)
            }
            Spacer(modifier = Modifier.weight(1f))

            TabIcon(Icons.Default.MonitorHeart, currentTab == 0) { currentTab = 0 }
            TabIcon(Icons.Default.Settings, currentTab == 1) { currentTab = 1 }
            TabIcon(Icons.Default.Analytics, currentTab == 2) { currentTab = 2 }
            TabIcon(Icons.Default.Layers, currentTab == 3) { currentTab = 3 }

            Spacer(modifier = Modifier.weight(1f))
        }

        Box(modifier = Modifier.weight(1f).padding(16.dp)) {
            Column(modifier = Modifier.fillMaxSize()) {
                if (!shizukuConnected) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF8B0000).copy(alpha = 0.20f))
                            .border(1.dp, Color(0xFFFF375F).copy(alpha = 0.40f), RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = Color(0xFFFF375F),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Shizuku desconectado. Optimización de hardware limitada.",
                            color = Color(0xFFFFC0C0),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (currentTab) {
                        0 -> PerformanceTab(stats)
                        1 -> SettingsTab(stats, performanceManager)
                        2 -> ProfilesTab(stats, performanceManager)
                        3 -> LSFGTab()
                    }
                }
            }

            Text(
                text = "SALIR",
                color = Color.Red.copy(alpha = 0.9f),
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onExit)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}
