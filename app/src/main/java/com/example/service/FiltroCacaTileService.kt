package com.example.service

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.example.MainActivity
import com.example.data.TurboPreferencesRepository
import com.example.model.FiltroCacaMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class FiltroCacaTileService : TileService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onStartListening() {
        super.onStartListening()
        scope.launch {
            val repo = TurboPreferencesRepository(applicationContext)
            val state = repo.stateFlow.first()
            updateTile(state.activeMode)
        }
    }

    override fun onClick() {
        super.onClick()
        scope.launch {
            val repo = TurboPreferencesRepository(applicationContext)
            val current = repo.stateFlow.first().activeMode
            val cycle = listOf(
                FiltroCacaMode.CACADOR,
                FiltroCacaMode.VISAO_NOTURNA,
                FiltroCacaMode.OLHO_DE_AGUIA,
                FiltroCacaMode.ULTRATRANSPARENTE,
                FiltroCacaMode.ORIGINAL
            )
            val next = cycle[(cycle.indexOf(current) + 1) % cycle.size]
            repo.setMode(next)
            updateTile(next)
        }
    }

    private fun updateTile(mode: FiltroCacaMode) {
        val tile = qsTile ?: return
        tile.state = if (mode == FiltroCacaMode.ORIGINAL) Tile.STATE_INACTIVE else Tile.STATE_ACTIVE
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = getString(mode.titleRes)
        }
        tile.label = "Filtro Caça"
        tile.updateTile()
    }

    fun launchAppFromTile() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val pendingIntent = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE
            )
            startActivityAndCollapse(pendingIntent)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }
}
