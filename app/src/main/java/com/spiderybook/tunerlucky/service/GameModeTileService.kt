package com.spiderybook.tunerlucky.service

import android.content.Intent
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.spiderybook.tunerlucky.data.AppContainer
import com.spiderybook.tunerlucky.data.PerformanceProfile
import com.spiderybook.tunerlucky.shizuku.ShizukuManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Quick Settings Tile to toggle Extreme 144Hz Gaming Mode & Overlay directly from the status bar.
 */
class GameModeTileService : TileService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onStartListening() {
        super.onStartListening()
        updateTileState(qsTile?.state == Tile.STATE_ACTIVE)
    }

    override fun onClick() {
        super.onClick()
        val tile = qsTile ?: return
        val nextActive = tile.state != Tile.STATE_ACTIVE
        updateTileState(nextActive)

        scope.launch {
            val pm = AppContainer.performanceManager
            if (nextActive) {
                if (ShizukuManager.isServiceConnected.value) {
                    pm.applyProfile(PerformanceProfile.EXTREME)
                }
                if (android.provider.Settings.canDrawOverlays(this@GameModeTileService)) {
                    startForegroundService(Intent(this@GameModeTileService, OverlayService::class.java))
                }
            } else {
                if (ShizukuManager.isServiceConnected.value) {
                    pm.applyProfile(PerformanceProfile.BALANCED)
                }
                stopService(Intent(this@GameModeTileService, OverlayService::class.java))
            }
        }
    }

    private fun updateTileState(active: Boolean) {
        qsTile?.apply {
            state = if (active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            label = if (active) "Lucky 144Hz ON" else "Lucky Game Mode"
            updateTile()
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}

