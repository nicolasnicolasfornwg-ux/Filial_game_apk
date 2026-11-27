package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PersistedTurboState
import com.example.data.TelemetryMonitor
import com.example.data.TurboPreferencesRepository
import com.example.model.CrosshairConfig
import com.example.model.DeviceTelemetry
import com.example.model.FilterAdjustments
import com.example.model.FiltroCacaMode
import com.example.model.GameProfile
import com.example.model.InstalledGameInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class TurboUiState(
    val persisted: PersistedTurboState = PersistedTurboState(),
    val telemetry: DeviceTelemetry = DeviceTelemetry(),
    val isPanelOpen: Boolean = true,
    val isComparingOriginal: Boolean = false,
    val isFineTuneExpanded: Boolean = false,
    val isFullscreenArena: Boolean = false,
    val installedGames: List<InstalledGameInfo> = emptyList(),
    val cacheTrimStatus: String? = null,
    val targetsMarked: Int = 0
)

class TurboViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TurboPreferencesRepository(application.applicationContext)
    private val telemetryMonitor = TelemetryMonitor(application.applicationContext)

    private val localUiState = MutableStateFlow(LocalUiControls())

    private data class LocalUiControls(
        val isPanelOpen: Boolean = true,
        val isComparingOriginal: Boolean = false,
        val isFineTuneExpanded: Boolean = false,
        val isFullscreenArena: Boolean = false,
        val installedGames: List<InstalledGameInfo> = emptyList(),
        val cacheTrimStatus: String? = null,
        val targetsMarked: Int = 0
    )

    val uiState: StateFlow<TurboUiState> = combine(
        repository.stateFlow,
        telemetryMonitor.observeTelemetry(),
        telemetryMonitor.observeLiveFps(),
        localUiState
    ) { persisted, telemetry, liveFps, local ->
        TurboUiState(
            persisted = persisted,
            telemetry = telemetry.copy(fps = liveFps),
            isPanelOpen = local.isPanelOpen,
            isComparingOriginal = local.isComparingOriginal,
            isFineTuneExpanded = local.isFineTuneExpanded,
            isFullscreenArena = local.isFullscreenArena,
            installedGames = local.installedGames,
            cacheTrimStatus = local.cacheTrimStatus,
            targetsMarked = local.targetsMarked
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = TurboUiState()
    )

    init {
        refreshInstalledGames()
    }

    fun selectFilterMode(mode: FiltroCacaMode) {
        viewModelScope.launch {
            repository.setMode(mode)
        }
    }

    fun updateAdjustments(adjustments: FilterAdjustments) {
        viewModelScope.launch {
            repository.setAdjustments(adjustments)
        }
    }

    fun resetAdjustments() {
        viewModelScope.launch {
            repository.setAdjustments(FilterAdjustments())
        }
    }

    fun updateCrosshair(config: CrosshairConfig) {
        viewModelScope.launch {
            repository.setCrosshair(config)
        }
    }

    fun setKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch {
            repository.setKeepScreenOn(enabled)
        }
    }

    fun setTacticalBrightness(enabled: Boolean, level: Float) {
        viewModelScope.launch {
            repository.setTacticalBrightness(enabled, level)
        }
    }

    fun setPanelOpen(open: Boolean) {
        localUiState.update { it.copy(isPanelOpen = open) }
    }

    fun setComparingOriginal(comparing: Boolean) {
        localUiState.update { it.copy(isComparingOriginal = comparing) }
    }

    fun toggleFineTune() {
        localUiState.update { it.copy(isFineTuneExpanded = !it.isFineTuneExpanded) }
    }

    fun setFullscreenArena(fullscreen: Boolean) {
        localUiState.update { it.copy(isFullscreenArena = fullscreen) }
    }

    fun onTargetAcquired() {
        localUiState.update { it.copy(targetsMarked = it.targetsMarked + 1) }
    }

    fun saveCurrentAsProfile(name: String, targetLabel: String) {
        val current = uiState.value.persisted
        val trimmedName = name.trim().ifEmpty { "Perfil Tático" }
        val trimmedTarget = targetLabel.trim().ifEmpty { "Geral" }
        val profile = GameProfile(
            id = UUID.randomUUID().toString(),
            name = trimmedName,
            targetLabel = trimmedTarget,
            mode = current.activeMode,
            adjustments = current.adjustments,
            crosshair = current.crosshair,
            keepScreenOn = current.keepScreenOn,
            tacticalBrightness = current.tacticalBrightnessEnabled
        )
        viewModelScope.launch {
            repository.saveProfile(profile)
        }
    }

    fun applyProfile(profile: GameProfile) {
        viewModelScope.launch {
            repository.applyProfile(profile)
            localUiState.update { it.copy(isPanelOpen = true) }
        }
    }

    fun deleteProfile(profileId: String) {
        viewModelScope.launch {
            repository.deleteProfile(profileId)
        }
    }

    fun runCacheAndMemoryTrim() {
        viewModelScope.launch(Dispatchers.IO) {
            val freedMb = telemetryMonitor.trimAppCacheAndReadDeltaMb()
            val message = if (freedMb > 0L) {
                "Cache limpo • +${freedMb} MB liberados"
            } else {
                "Cache temporário limpo • RAM otimizada"
            }
            localUiState.update { it.copy(cacheTrimStatus = message) }
        }
    }

    fun clearCacheTrimStatus() {
        localUiState.update { it.copy(cacheTrimStatus = null) }
    }

    fun refreshInstalledGames() {
        viewModelScope.launch(Dispatchers.IO) {
            val games = telemetryMonitor.findInstalledGames()
            localUiState.update { it.copy(installedGames = games) }
        }
    }

    fun launchGame(packageName: String): Boolean = telemetryMonitor.launchPackage(packageName)
}
