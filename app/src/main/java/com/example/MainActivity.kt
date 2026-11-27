package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.FilterBAndW
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.FilterBAndW
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.ArenaScreen
import com.example.ui.screens.ProfilesScreen
import com.example.ui.screens.TurboToolsScreen
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.FiltroCacaTheme
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TurboCrimson
import com.example.ui.theme.TurboCrimsonDim
import com.example.viewmodel.TurboViewModel

private sealed class AppDestination(
    val route: String,
    @StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    data object Arena : AppDestination(
        route = "arena",
        labelRes = R.string.nav_arena,
        selectedIcon = Icons.Filled.FilterBAndW,
        unselectedIcon = Icons.Outlined.FilterBAndW
    )

    data object Turbo : AppDestination(
        route = "turbo",
        labelRes = R.string.nav_turbo,
        selectedIcon = Icons.Filled.Speed,
        unselectedIcon = Icons.Outlined.Speed
    )

    data object Profiles : AppDestination(
        route = "profiles",
        labelRes = R.string.nav_profiles,
        selectedIcon = Icons.Filled.Bookmarks,
        unselectedIcon = Icons.Outlined.Bookmarks
    )

    companion object {
        val tabs = listOf(Arena, Turbo, Profiles)
    }
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        setContent {
            FiltroCacaTheme {
                val viewModel: TurboViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                // Apply real window flags & brightness
                val keepScreenOn = uiState.persisted.keepScreenOn
                val brightnessEnabled = uiState.persisted.tacticalBrightnessEnabled
                val brightnessLevel = uiState.persisted.tacticalBrightnessLevel

                LaunchedEffect(keepScreenOn, brightnessEnabled, brightnessLevel) {
                    if (keepScreenOn) {
                        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    } else {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    }
                    val attrs = window.attributes
                    attrs.screenBrightness = if (brightnessEnabled) {
                        brightnessLevel.coerceIn(0.15f, 1.0f)
                    } else {
                        WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                    }
                    window.attributes = attrs
                }

                FiltroCacaAppShell(
                    viewModel = viewModel,
                    uiState = uiState
                )
            }
        }
    }
}

@Composable
private fun FiltroCacaAppShell(
    viewModel: TurboViewModel,
    uiState: com.example.viewmodel.TurboUiState
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val navigateToTab: (AppDestination) -> Unit = { dest ->
        navController.navigate(dest.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavigationRail && !uiState.isFullscreenArena) {
                    NavigationBar(
                        containerColor = CarbonSurface,
                        tonalElevation = 6.dp
                    ) {
                        AppDestination.tabs.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(dest) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                modifier = Modifier.testTag("nav_tab_${dest.route}"),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = TurboCrimson,
                                    selectedTextColor = TurboCrimson,
                                    indicatorColor = TurboCrimsonDim,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail && !uiState.isFullscreenArena) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = CarbonSurface
                    ) {
                        AppDestination.tabs.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(dest) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                modifier = Modifier.testTag("nav_rail_${dest.route}"),
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = TurboCrimson,
                                    selectedTextColor = TurboCrimson,
                                    indicatorColor = TurboCrimsonDim,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = AppDestination.Arena.route,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(AppDestination.Arena.route) {
                        ArenaScreen(
                            uiState = uiState,
                            onSelectMode = viewModel::selectFilterMode,
                            onAdjustmentsChange = viewModel::updateAdjustments,
                            onResetAdjustments = viewModel::resetAdjustments,
                            onComparePressChange = viewModel::setComparingOriginal,
                            onToggleFineTune = viewModel::toggleFineTune,
                            onSetPanelOpen = viewModel::setPanelOpen,
                            onSetFullscreen = viewModel::setFullscreenArena,
                            onTargetHit = viewModel::onTargetAcquired,
                            onSaveProfile = viewModel::saveCurrentAsProfile
                        )
                    }
                    composable(AppDestination.Turbo.route) {
                        TurboToolsScreen(
                            uiState = uiState,
                            onCrosshairChange = viewModel::updateCrosshair,
                            onKeepScreenOnChange = viewModel::setKeepScreenOn,
                            onTacticalBrightnessChange = viewModel::setTacticalBrightness,
                            onTrimMemory = viewModel::runCacheAndMemoryTrim,
                            onLaunchGame = { pkg -> viewModel.launchGame(pkg) },
                            onOpenArena = { navigateToTab(AppDestination.Arena) }
                        )
                    }
                    composable(AppDestination.Profiles.route) {
                        ProfilesScreen(
                            uiState = uiState,
                            onSaveCurrentProfile = viewModel::saveCurrentAsProfile,
                            onApplyProfile = { profile ->
                                viewModel.applyProfile(profile)
                                navigateToTab(AppDestination.Arena)
                            },
                            onDeleteProfile = viewModel::deleteProfile
                        )
                    }
                }
            }
        }
    }
}
