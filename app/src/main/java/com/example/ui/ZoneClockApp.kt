package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.ui.theme.DeepSlateSurface
import com.example.ui.theme.MidnightCanvas
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SolarGoldContainer
import com.example.ui.theme.SolarGoldSoft
import com.example.widget.ZoneClockWidgetProvider
import kotlinx.coroutines.launch

private data class NavDestination(
    val tab: ClockTab,
    val labelOf: (AppStrings) -> String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navDestinations = listOf(
    NavDestination(
        tab = ClockTab.CLOCK,
        labelOf = { it.navClock },
        selectedIcon = Icons.Filled.Schedule,
        unselectedIcon = Icons.Outlined.Schedule,
        testTag = "nav_tab_clock"
    ),
    NavDestination(
        tab = ClockTab.ZONES,
        labelOf = { it.navZones },
        selectedIcon = Icons.Filled.Public,
        unselectedIcon = Icons.Outlined.Public,
        testTag = "nav_tab_zones"
    ),
    NavDestination(
        tab = ClockTab.CONVERTER,
        labelOf = { it.navConverter },
        selectedIcon = Icons.Filled.SwapHoriz,
        unselectedIcon = Icons.Outlined.SwapHoriz,
        testTag = "nav_tab_converter"
    )
)

@Composable
fun ZoneClockApp(viewModel: ZoneClockViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val strings = uiState.strings
    val lang = uiState.preferences.language
    val layoutDirection = if (lang == AppLanguage.EN) LayoutDirection.Ltr else LayoutDirection.Rtl

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { _ -> }
    )

    val statusBarPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (granted) {
                viewModel.setShowStatusBarClock(true)
                scope.launch {
                    snackbarHostState.showSnackbar(
                        message = strings.statusBarClockPinnedToast(uiState.primarySnapshot.item.cityName(lang)),
                        duration = SnackbarDuration.Short
                    )
                }
            } else {
                viewModel.setShowStatusBarClock(false)
                scope.launch {
                    snackbarHostState.showSnackbar(
                        message = strings.statusBarClockPermissionNeeded,
                        duration = SnackbarDuration.Long
                    )
                }
            }
        }
    )

    val handleToggleStatusBarClock: (Boolean) -> Unit = { enabled ->
        if (!enabled) {
            viewModel.setShowStatusBarClock(false)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            statusBarPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.setShowStatusBarClock(true)
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = strings.statusBarClockPinnedToast(uiState.primarySnapshot.item.cityName(lang)),
                    duration = SnackbarDuration.Short
                )
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.pomodoroEvents.collect { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Long
            )
        }
    }

    val handleTogglePomodoro: () -> Unit = {
        if (!uiState.pomodoro.isRunning && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!hasPermission) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        viewModel.togglePomodoroTimer()
    }

    val handleRequestAddWidget: () -> Unit = {
        val dispatched = ZoneClockWidgetProvider.requestPinWidget(context)
        scope.launch {
            snackbarHostState.showSnackbar(
                message = if (dispatched) strings.widgetAddedToast else strings.widgetManualHint,
                duration = SnackbarDuration.Long
            )
        }
    }

    // Back press from secondary tabs returns gracefully to main Clock screen
    BackHandler(enabled = uiState.activeTab != ClockTab.CLOCK) {
        viewModel.selectTab(ClockTab.CLOCK)
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MidnightCanvas,
                            DeepSlateSurface
                        )
                    )
                )
        ) {
            val useNavigationRail = maxWidth >= 720.dp

            Scaffold(
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useNavigationRail) {
                        NavigationBar(
                            containerColor = DeepSlateSurface,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            navDestinations.forEach { dest ->
                                val selected = uiState.activeTab == dest.tab
                                val label = dest.labelOf(strings)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = SolarGold,
                                        selectedTextColor = SolarGoldSoft,
                                        indicatorColor = SolarGoldContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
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
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = DeepSlateSurface,
                            modifier = Modifier.statusBarsPadding()
                        ) {
                            navDestinations.forEach { dest ->
                                val selected = uiState.activeTab == dest.tab
                                val label = dest.labelOf(strings)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = SolarGold,
                                        selectedTextColor = SolarGoldSoft,
                                        indicatorColor = SolarGoldContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when (uiState.activeTab) {
                            ClockTab.CLOCK -> ClockHomeScreen(
                                uiState = uiState,
                                onToggleLanguage = viewModel::setLanguage,
                                onOpenZonesPicker = viewModel::openZonesPicker,
                                onSelectFavoriteAsPrimary = { zoneId ->
                                    viewModel.selectPrimaryZone(zoneId, navigateToClock = false)
                                },
                                onRemoveFavorite = viewModel::removeFavoriteZone,
                                onOpenSettings = { viewModel.setSettingsOpen(true) },
                                onRequestAddWidget = handleRequestAddWidget,
                                onTogglePomodoroTimer = handleTogglePomodoro,
                                onPomodoroDurationChange = viewModel::setPomodoroDuration,
                                onTestPomodoroSound = viewModel::testPomodoroSound,
                                onResetTodayPomodoro = viewModel::resetTodayPomodoroStudy,
                                onClearAllPomodoroHistory = viewModel::clearAllPomodoroHistory,
                                onToggleStatusBarClock = handleToggleStatusBarClock
                            )

                            ClockTab.ZONES -> TimeZoneExplorerScreen(
                                uiState = uiState,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onSelectRegion = viewModel::selectRegion,
                                onSelectPrimaryZone = { zoneId ->
                                    viewModel.selectPrimaryZone(zoneId, navigateToClock = true)
                                },
                                onToggleFavoriteZone = viewModel::toggleFavoriteZone
                            )

                            ClockTab.CONVERTER -> TimeConverterScreen(
                                uiState = uiState,
                                onMinuteChange = viewModel::updateConverterMinute,
                                onResetToLive = viewModel::resetConverterToLive
                            )
                        }
                    }
                }
            }

            if (uiState.isSettingsOpen) {
                SettingsBottomSheet(
                    preferences = uiState.preferences,
                    strings = strings,
                    onDismiss = { viewModel.setSettingsOpen(false) },
                    onLanguageChange = viewModel::setLanguage,
                    on24HourChange = viewModel::set24Hour,
                    onShowSecondsChange = viewModel::setShowSeconds,
                    onShowAnalogChange = viewModel::setShowAnalogClock,
                    onShowShamsiChange = viewModel::setShowShamsiDate,
                    onUsePersianDigitsChange = viewModel::setUsePersianDigits,
                    onShowStatusBarClockChange = handleToggleStatusBarClock,
                    onRequestAddWidget = handleRequestAddWidget
                )
            }
        }
    }
}
