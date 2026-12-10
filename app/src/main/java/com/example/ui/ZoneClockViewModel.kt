package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.AppStringsProvider
import com.example.data.ClockPreferences
import com.example.data.ClockPreferencesRepository
import com.example.data.TimeZoneCatalog
import com.example.data.TimeZoneEngine
import com.example.data.TimeZoneItem
import com.example.data.WorldRegion
import com.example.data.ZoneClockSnapshot
import com.example.pomodoro.PomodoroController
import com.example.pomodoro.PomodoroRepository
import com.example.pomodoro.PomodoroSoundPlayer
import com.example.pomodoro.PomodoroState
import com.example.statusbar.StatusBarClockService
import com.example.widget.ZoneClockWidgetProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.TimeZone

enum class ClockTab {
    CLOCK,
    ZONES,
    CONVERTER
}

data class FavoriteZoneState(
    val snapshot: ZoneClockSnapshot,
    val isPrimary: Boolean,
    val diffFromPrimary: String,
    val relativeDay: String
)

data class ExplorerZoneState(
    val item: TimeZoneItem,
    val timeText: String,
    val amPmLabel: String,
    val utcOffsetText: String,
    val isPrimary: Boolean,
    val isFavorite: Boolean,
    val dayPhase: com.example.data.DayPhase
)

data class ZoneClockUiState(
    val activeTab: ClockTab = ClockTab.CLOCK,
    val preferences: ClockPreferences = ClockPreferences(),
    val strings: AppStrings = AppStringsProvider.forLanguage(AppLanguage.FA),
    val primarySnapshot: ZoneClockSnapshot = TimeZoneEngine.snapshotForZone(
        ClockPreferences.DEFAULT_PRIMARY_ZONE,
        System.currentTimeMillis(),
        is24Hour = true,
        usePersianDigits = false,
        language = AppLanguage.FA
    ),
    val deviceSnapshot: ZoneClockSnapshot = TimeZoneEngine.snapshotForZone(
        TimeZone.getDefault().id,
        System.currentTimeMillis(),
        is24Hour = true,
        usePersianDigits = false,
        language = AppLanguage.FA
    ),
    val diffFromDevice: String = "",
    val isSameAsDeviceOffset: Boolean = false,
    val relativeDayFromDevice: String = "امروز",
    val favoriteZones: List<FavoriteZoneState> = emptyList(),
    val searchQuery: String = "",
    val selectedRegion: WorldRegion = WorldRegion.ALL,
    val explorerZones: List<ExplorerZoneState> = emptyList(),
    val isSettingsOpen: Boolean = false,
    val converterMinuteOfDay: Int? = null,
    val converterPrimarySnapshot: ZoneClockSnapshot = primarySnapshot,
    val converterFavoriteZones: List<FavoriteZoneState> = emptyList(),
    val converterDeviceSnapshot: ZoneClockSnapshot = deviceSnapshot,
    val converterDeviceDiff: String = "",
    val converterDeviceRelativeDay: String = "امروز",
    val pomodoro: PomodoroUiState = PomodoroUiState()
)

class ZoneClockViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ClockPreferencesRepository(application.applicationContext)
    private val appContext = application.applicationContext

    init {
        StatusBarClockService.refreshIfEnabled(appContext)
    }

    private val activeTabFlow = MutableStateFlow(ClockTab.CLOCK)
    private val searchQueryFlow = MutableStateFlow("")
    private val selectedRegionFlow = MutableStateFlow(WorldRegion.ALL)
    private val isSettingsOpenFlow = MutableStateFlow(false)
    private val converterMinuteFlow = MutableStateFlow<Int?>(null)

    private val _pomodoroEvents = MutableSharedFlow<String>(extraBufferCapacity = 2)
    val pomodoroEvents: SharedFlow<String> = _pomodoroEvents.asSharedFlow()

    private val tickerFlow = flow {
        while (true) {
            val now = System.currentTimeMillis()
            if (PomodoroController.handleCompletionIfDue(appContext)) {
                val config = ClockPreferencesRepository.readWidgetSnapshot(appContext)
                val stats = PomodoroRepository.computeStudyStats(
                    sessions = PomodoroRepository.readState(appContext).sessions,
                    zoneId = config.zoneId,
                    nowEpochMillis = now,
                    language = config.language
                )
                val todayText = PomodoroRepository.formatStudyDuration(
                    totalMinutes = stats.todayMinutes,
                    language = config.language,
                    usePersianDigits = config.language == AppLanguage.FA
                )
                val strings = AppStringsProvider.forLanguage(config.language)
                _pomodoroEvents.tryEmit(strings.pomodoroFinishedBanner(todayText))
            }
            emit(now)
            delay(250L)
        }
    }

    private data class UiControlState(
        val activeTab: ClockTab,
        val searchQuery: String,
        val selectedRegion: WorldRegion,
        val isSettingsOpen: Boolean,
        val converterMinute: Int?
    )

    private val controlStateFlow = combine(
        activeTabFlow,
        searchQueryFlow,
        selectedRegionFlow,
        isSettingsOpenFlow,
        converterMinuteFlow
    ) { tab, query, region, settingsOpen, converterMin ->
        UiControlState(tab, query, region, settingsOpen, converterMin)
    }

    val uiState: StateFlow<ZoneClockUiState> = combine(
        repository.preferencesFlow,
        tickerFlow,
        controlStateFlow,
        PomodoroRepository.observeState(appContext)
    ) { prefs, nowMillis, controls, pomodoroRaw ->
        val lang = prefs.language
        val strings = AppStringsProvider.forLanguage(lang)

        val primarySnapshot = TimeZoneEngine.snapshotForZone(
            zoneId = prefs.selectedZoneId,
            epochMillis = nowMillis,
            is24Hour = prefs.is24Hour,
            usePersianDigits = prefs.usePersianDigits,
            language = lang
        )

        val deviceZoneId = TimeZone.getDefault().id
        val deviceSnapshot = TimeZoneEngine.snapshotForZone(
            zoneId = deviceZoneId,
            epochMillis = nowMillis,
            is24Hour = prefs.is24Hour,
            usePersianDigits = prefs.usePersianDigits,
            language = lang
        )

        val isSameAsDeviceOffset = TimeZoneEngine.isSameOffset(
            targetZoneId = prefs.selectedZoneId,
            referenceZoneId = deviceZoneId,
            epochMillis = nowMillis
        )
        val diffFromDevice = TimeZoneEngine.formatDifference(
            targetZoneId = prefs.selectedZoneId,
            referenceZoneId = deviceZoneId,
            epochMillis = nowMillis,
            usePersianDigits = prefs.usePersianDigits,
            language = lang
        )
        val relativeDayFromDevice = TimeZoneEngine.relativeDayLabel(
            target = primarySnapshot,
            reference = deviceSnapshot,
            language = lang
        )

        val favoriteCards = prefs.favoriteZoneIds.map { favId ->
            val snap = TimeZoneEngine.snapshotForZone(
                zoneId = favId,
                epochMillis = nowMillis,
                is24Hour = prefs.is24Hour,
                usePersianDigits = prefs.usePersianDigits,
                language = lang
            )
            FavoriteZoneState(
                snapshot = snap,
                isPrimary = favId == prefs.selectedZoneId,
                diffFromPrimary = TimeZoneEngine.formatDifference(
                    targetZoneId = favId,
                    referenceZoneId = prefs.selectedZoneId,
                    epochMillis = nowMillis,
                    usePersianDigits = prefs.usePersianDigits,
                    language = lang
                ),
                relativeDay = TimeZoneEngine.relativeDayLabel(
                    target = snap,
                    reference = primarySnapshot,
                    language = lang
                )
            )
        }

        val favoriteSet = prefs.favoriteZoneIds.toSet()
        val explorerRows = if (controls.activeTab == ClockTab.ZONES) {
            TimeZoneCatalog.search(controls.searchQuery, controls.selectedRegion, nowMillis)
                .map { item ->
                    val snap = TimeZoneEngine.snapshotForZone(
                        zoneId = item.zoneId,
                        epochMillis = nowMillis,
                        is24Hour = prefs.is24Hour,
                        usePersianDigits = prefs.usePersianDigits,
                        language = lang
                    )
                    ExplorerZoneState(
                        item = item,
                        timeText = snap.timeText,
                        amPmLabel = snap.amPmLabel,
                        utcOffsetText = snap.utcOffsetText,
                        isPrimary = item.zoneId == prefs.selectedZoneId,
                        isFavorite = item.zoneId in favoriteSet,
                        dayPhase = snap.dayPhase
                    )
                }
        } else {
            emptyList()
        }

        // Converter state (live or simulated minute in primary zone)
        val converterEpoch = controls.converterMinute?.let { min ->
            TimeZoneEngine.epochForMinuteOfDayInZone(prefs.selectedZoneId, nowMillis, min)
        } ?: nowMillis

        val converterPrimary = TimeZoneEngine.snapshotForZone(
            zoneId = prefs.selectedZoneId,
            epochMillis = converterEpoch,
            is24Hour = prefs.is24Hour,
            usePersianDigits = prefs.usePersianDigits,
            language = lang
        )
        val converterDevice = TimeZoneEngine.snapshotForZone(
            zoneId = deviceZoneId,
            epochMillis = converterEpoch,
            is24Hour = prefs.is24Hour,
            usePersianDigits = prefs.usePersianDigits,
            language = lang
        )
        val converterFavorites = prefs.favoriteZoneIds
            .filter { it != prefs.selectedZoneId }
            .map { favId ->
                val snap = TimeZoneEngine.snapshotForZone(
                    zoneId = favId,
                    epochMillis = converterEpoch,
                    is24Hour = prefs.is24Hour,
                    usePersianDigits = prefs.usePersianDigits,
                    language = lang
                )
                FavoriteZoneState(
                    snapshot = snap,
                    isPrimary = false,
                    diffFromPrimary = TimeZoneEngine.formatDifference(
                        targetZoneId = favId,
                        referenceZoneId = prefs.selectedZoneId,
                        epochMillis = converterEpoch,
                        usePersianDigits = prefs.usePersianDigits,
                        language = lang
                    ),
                    relativeDay = TimeZoneEngine.relativeDayLabel(
                        target = snap,
                        reference = converterPrimary,
                        language = lang
                    )
                )
            }

        val pomodoroUi = buildPomodoroUiState(
            raw = pomodoroRaw,
            zoneId = prefs.selectedZoneId,
            nowMillis = nowMillis,
            usePersianDigits = prefs.usePersianDigits,
            language = lang
        )

        ZoneClockUiState(
            activeTab = controls.activeTab,
            preferences = prefs,
            strings = strings,
            primarySnapshot = primarySnapshot,
            deviceSnapshot = deviceSnapshot,
            diffFromDevice = diffFromDevice,
            isSameAsDeviceOffset = isSameAsDeviceOffset,
            relativeDayFromDevice = relativeDayFromDevice,
            favoriteZones = favoriteCards,
            searchQuery = controls.searchQuery,
            selectedRegion = controls.selectedRegion,
            explorerZones = explorerRows,
            isSettingsOpen = controls.isSettingsOpen,
            converterMinuteOfDay = controls.converterMinute,
            converterPrimarySnapshot = converterPrimary,
            converterFavoriteZones = converterFavorites,
            converterDeviceSnapshot = converterDevice,
            converterDeviceDiff = TimeZoneEngine.formatDifference(
                targetZoneId = deviceZoneId,
                referenceZoneId = prefs.selectedZoneId,
                epochMillis = converterEpoch,
                usePersianDigits = prefs.usePersianDigits,
                language = lang
            ),
            converterDeviceRelativeDay = TimeZoneEngine.relativeDayLabel(
                target = converterDevice,
                reference = converterPrimary,
                language = lang
            ),
            pomodoro = pomodoroUi
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ZoneClockUiState()
    )

    private fun buildPomodoroUiState(
        raw: PomodoroState,
        zoneId: String,
        nowMillis: Long,
        usePersianDigits: Boolean,
        language: AppLanguage
    ): PomodoroUiState {
        val remaining = raw.remainingMillis(nowMillis)
        val stats = PomodoroRepository.computeStudyStats(
            sessions = raw.sessions,
            zoneId = zoneId,
            nowEpochMillis = nowMillis,
            language = language
        )
        val effectivePersianDigits = usePersianDigits && language == AppLanguage.FA
        val statPersianDigits = language == AppLanguage.FA
        return PomodoroUiState(
            isRunning = raw.isRunning,
            durationMinutes = raw.durationMinutes,
            todayMinutes = stats.todayMinutes,
            todaySessions = stats.todaySessions,
            weeklyMinutes = stats.weeklyMinutes,
            weeklySessions = stats.weeklySessions,
            monthlyMinutes = stats.monthlyMinutes,
            monthlySessions = stats.monthlySessions,
            todayFormatted = PomodoroRepository.formatStudyDuration(stats.todayMinutes, language, statPersianDigits),
            weeklyFormatted = PomodoroRepository.formatStudyDuration(stats.weeklyMinutes, language, statPersianDigits),
            monthlyFormatted = PomodoroRepository.formatStudyDuration(stats.monthlyMinutes, language, statPersianDigits),
            last7Days = stats.last7Days,
            countdownText = PomodoroRepository.formatCountdown(remaining, effectivePersianDigits),
            progress = raw.progressFraction(nowMillis)
        )
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.setLanguage(language)
            ZoneClockWidgetProvider.updateAllWidgets(appContext)
            StatusBarClockService.refreshIfEnabled(appContext)
        }
    }

    fun togglePomodoroTimer() {
        PomodoroController.toggleTimer(appContext)
    }

    fun setPomodoroDuration(minutes: Int) {
        PomodoroController.setDurationMinutes(appContext, minutes)
    }

    fun testPomodoroSound() {
        PomodoroSoundPlayer.playCompletionMelody(appContext)
    }

    fun resetTodayPomodoroStudy() {
        PomodoroController.resetTodayStudy(appContext)
    }

    fun clearAllPomodoroHistory() {
        PomodoroController.clearAllStudyHistory(appContext)
    }

    fun selectTab(tab: ClockTab) {
        activeTabFlow.value = tab
    }

    fun openZonesPicker() {
        activeTabFlow.value = ClockTab.ZONES
    }

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun selectRegion(region: WorldRegion) {
        selectedRegionFlow.value = region
    }

    fun selectPrimaryZone(zoneId: String, navigateToClock: Boolean = true) {
        viewModelScope.launch {
            repository.selectPrimaryZone(zoneId)
            ZoneClockWidgetProvider.updateAllWidgets(appContext)
            PomodoroController.scheduleNextMidnightWidgetRefresh(appContext)
            StatusBarClockService.refreshIfEnabled(appContext)
            if (navigateToClock) {
                activeTabFlow.value = ClockTab.CLOCK
            }
        }
    }

    fun toggleFavoriteZone(zoneId: String) {
        viewModelScope.launch {
            repository.toggleFavoriteZone(zoneId)
        }
    }

    fun removeFavoriteZone(zoneId: String) {
        viewModelScope.launch {
            repository.removeFavoriteZone(zoneId)
        }
    }

    fun setSettingsOpen(open: Boolean) {
        isSettingsOpenFlow.value = open
    }

    fun set24Hour(enabled: Boolean) {
        viewModelScope.launch {
            repository.set24Hour(enabled)
            ZoneClockWidgetProvider.updateAllWidgets(appContext)
            StatusBarClockService.refreshIfEnabled(appContext)
        }
    }

    fun setShowSeconds(enabled: Boolean) {
        viewModelScope.launch {
            repository.setShowSeconds(enabled)
        }
    }

    fun setShowAnalogClock(enabled: Boolean) {
        viewModelScope.launch {
            repository.setShowAnalogClock(enabled)
        }
    }

    fun setShowShamsiDate(enabled: Boolean) {
        viewModelScope.launch {
            repository.setShowShamsiDate(enabled)
            ZoneClockWidgetProvider.updateAllWidgets(appContext)
            StatusBarClockService.refreshIfEnabled(appContext)
        }
    }

    fun setUsePersianDigits(enabled: Boolean) {
        viewModelScope.launch {
            repository.setUsePersianDigits(enabled)
            ZoneClockWidgetProvider.updateAllWidgets(appContext)
            StatusBarClockService.refreshIfEnabled(appContext)
        }
    }

    fun setShowStatusBarClock(enabled: Boolean) {
        viewModelScope.launch {
            if (enabled) {
                repository.setShowStatusBarClock(true)
                val started = StatusBarClockService.startOrUpdate(appContext)
                if (!started) {
                    repository.setShowStatusBarClock(false)
                }
            } else {
                repository.setShowStatusBarClock(false)
                StatusBarClockService.stop(appContext)
            }
        }
    }

    fun updateConverterMinute(minuteOfDay: Int) {
        converterMinuteFlow.value = minuteOfDay.coerceIn(0, 1439)
    }

    fun resetConverterToLive() {
        converterMinuteFlow.value = null
    }
}
