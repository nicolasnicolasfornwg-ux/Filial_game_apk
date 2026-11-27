package com.example.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.display.DisplayManager
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.view.Choreographer
import android.view.Display
import com.example.model.DeviceTelemetry
import com.example.model.InstalledGameInfo
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import java.io.File
import kotlin.math.roundToInt

class TelemetryMonitor(private val context: Context) {

    fun observeTelemetry(): Flow<DeviceTelemetry> = flow {
        while (true) {
            val ramInfo = readMemoryInfo()
            val battery = readBatteryInfo()
            val refreshHz = readRefreshRateHz()
            val thermalLabel = readThermalStatusLabel()
            emit(
                DeviceTelemetry(
                    fps = currentMeasuredFps,
                    refreshRateHz = refreshHz,
                    availableRamMb = ramInfo.first,
                    totalRamMb = ramInfo.second,
                    batteryPercent = battery.percent,
                    batteryTempC = battery.tempCelsius,
                    isCharging = battery.isCharging,
                    thermalStatusLabel = thermalLabel
                )
            )
            delay(1000L)
        }
    }

    @Volatile
    private var currentMeasuredFps: Int = 60

    fun observeLiveFps(): Flow<Int> = callbackFlow {
        var frameCount = 0
        var lastWindowNs = 0L
        val choreographer = Choreographer.getInstance()

        val callback = object : Choreographer.FrameCallback {
            override fun doFrame(frameTimeNanos: Long) {
                if (lastWindowNs == 0L) {
                    lastWindowNs = frameTimeNanos
                }
                frameCount++
                val elapsedNs = frameTimeNanos - lastWindowNs
                if (elapsedNs >= 500_000_000L) {
                    val fps = ((frameCount * 1_000_000_000.0) / elapsedNs).roundToInt()
                    currentMeasuredFps = fps.coerceAtLeast(1)
                    trySend(currentMeasuredFps)
                    frameCount = 0
                    lastWindowNs = frameTimeNanos
                }
                choreographer.postFrameCallback(this)
            }
        }

        choreographer.postFrameCallback(callback)
        awaitClose {
            choreographer.removeFrameCallback(callback)
        }
    }

    private fun readMemoryInfo(): Pair<Long, Long> {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            ?: return 0L to 0L
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        val availMb = memInfo.availMem / (1024L * 1024L)
        val totalMb = memInfo.totalMem / (1024L * 1024L)
        return availMb to totalMb
    }

    private data class BatteryReading(
        val percent: Int,
        val tempCelsius: Float,
        val isCharging: Boolean
    )

    private fun readBatteryInfo(): BatteryReading {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        if (intent == null) return BatteryReading(100, 0f, false)

        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        val percent = if (level >= 0) ((level * 100f) / scale).roundToInt() else 100
        val tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0)
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        return BatteryReading(
            percent = percent.coerceIn(0, 100),
            tempCelsius = tempTenths / 10f,
            isCharging = isCharging
        )
    }

    private fun readRefreshRateHz(): Int {
        val dm = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
        val display = dm?.getDisplay(Display.DEFAULT_DISPLAY)
        return display?.mode?.refreshRate?.roundToInt() ?: 60
    }

    private fun readThermalStatusLabel(): String {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return "Estável"
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            ?: return "Estável"
        return when (pm.currentThermalStatus) {
            PowerManager.THERMAL_STATUS_NONE -> "Frio"
            PowerManager.THERMAL_STATUS_LIGHT -> "Normal"
            PowerManager.THERMAL_STATUS_MODERATE -> "Moderado"
            PowerManager.THERMAL_STATUS_SEVERE -> "Aquecido"
            PowerManager.THERMAL_STATUS_CRITICAL,
            PowerManager.THERMAL_STATUS_EMERGENCY,
            PowerManager.THERMAL_STATUS_SHUTDOWN -> "Crítico"
            else -> "Normal"
        }
    }

    fun trimAppCacheAndReadDeltaMb(): Long {
        val before = readMemoryInfo().first
        deleteCacheChildren(context.cacheDir)
        System.gc()
        val after = readMemoryInfo().first
        return (after - before).coerceAtLeast(0L)
    }

    private fun deleteCacheChildren(dir: File?) {
        if (dir == null || !dir.exists()) return
        dir.listFiles()?.forEach { child ->
            if (child.isDirectory) {
                deleteCacheChildren(child)
            }
            child.delete()
        }
    }

    fun findInstalledGames(): List<InstalledGameInfo> {
        val knownPackages = listOf(
            "com.dts.freefireth" to "Free Fire",
            "com.dts.freefiremax" to "Free Fire MAX",
            "com.tencent.ig" to "PUBG Mobile",
            "com.activision.callofduty.shooter" to "Call of Duty: Mobile"
        )
        val pm = context.packageManager
        return knownPackages.mapNotNull { (pkg, fallbackName) ->
            try {
                val appInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getApplicationInfo(pkg, 0)
                }
                val label = pm.getApplicationLabel(appInfo).toString().ifBlank { fallbackName }
                InstalledGameInfo(pkg, label)
            } catch (_: PackageManager.NameNotFoundException) {
                null
            }
        }
    }

    fun launchPackage(packageName: String): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        return true
    }
}
