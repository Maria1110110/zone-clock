package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.DayPhase
import com.example.data.formatDigits
import com.example.ui.theme.DaylightContainer
import com.example.ui.theme.DaylightEmerald
import com.example.ui.theme.ElevatedCardSurface
import com.example.ui.theme.HighCardSurface
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LunarContainer
import com.example.ui.theme.LunarIce
import com.example.ui.theme.MidnightCanvas
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SolarGoldContainer
import com.example.ui.theme.SolarGoldSoft
import com.example.ui.theme.TwilightContainer
import com.example.ui.theme.TwilightCoral
import com.example.ui.theme.VazirmatnFontFamily

@Composable
fun ClockHomeScreen(
    uiState: ZoneClockUiState,
    onToggleLanguage: (AppLanguage) -> Unit,
    onOpenZonesPicker: () -> Unit,
    onSelectFavoriteAsPrimary: (String) -> Unit,
    onRemoveFavorite: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onRequestAddWidget: () -> Unit,
    onTogglePomodoroTimer: () -> Unit,
    onPomodoroDurationChange: (Int) -> Unit,
    onTestPomodoroSound: () -> Unit,
    onResetTodayPomodoro: () -> Unit,
    onClearAllPomodoroHistory: () -> Unit,
    onToggleStatusBarClock: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = uiState.primarySnapshot
    val prefs = uiState.preferences
    val strings = uiState.strings
    val lang = prefs.language
    val effectivePersianDigits = prefs.usePersianDigits && lang == AppLanguage.FA

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top App Header with 1-tap Bilingual Switcher
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.appTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = strings.independentBadge,
                            style = MaterialTheme.typography.labelMedium,
                            color = SolarGoldSoft,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val nextLang = if (lang == AppLanguage.FA) AppLanguage.EN else AppLanguage.FA
                        val toggleLabel = if (lang == AppLanguage.FA) "EN" else "فارسی"
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SolarGoldContainer.copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, SolarGold.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onToggleLanguage(nextLang) }
                                .testTag("language_toggle_header_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Language,
                                    contentDescription = strings.settingLanguageTitle,
                                    tint = SolarGold,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = toggleLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SolarGoldSoft,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        IconButton(
                            onClick = onRequestAddWidget,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("add_widget_header_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Widgets,
                                contentDescription = strings.addWidgetAction,
                                tint = SolarGold
                            )
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = strings.settingsTitle,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Hero Independent Timezone Clock Card
            item(key = "hero_clock") {
                HeroClockCard(
                    uiState = uiState,
                    onChangeTimezone = onOpenZonesPicker
                )
            }

            // Interactive Tomato Pomodoro Study Timer Card
            item(key = "pomodoro_tomato") {
                PomodoroTomatoCard(
                    pomodoro = uiState.pomodoro,
                    strings = strings,
                    usePersianDigits = prefs.usePersianDigits,
                    onToggleTomatoTimer = onTogglePomodoroTimer,
                    onDurationChange = onPomodoroDurationChange,
                    onTestSound = onTestPomodoroSound,
                    onResetTodayStudy = onResetTodayPomodoro,
                    onClearAllStudyHistory = onClearAllPomodoroHistory
                )
            }

            // Permanent Status Bar Clock Toggle Card (live clock in phone's top bar)
            item(key = "status_bar_clock_card") {
                val statusBarEnabled = prefs.showStatusBarClock
                val previewHour = if (prefs.is24Hour) primary.hour24 else primary.hour12
                val previewHourText = String.format(java.util.Locale.US, "%02d", previewHour)
                val previewMinText = String.format(java.util.Locale.US, "%02d", primary.minute)

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (statusBarEnabled) LunarContainer else ElevatedCardSurface,
                    border = BorderStroke(
                        width = if (statusBarEnabled) 1.25.dp else 1.dp,
                        color = if (statusBarEnabled) LunarIce.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onToggleStatusBarClock(!statusBarEnabled) }
                        .testTag("status_bar_clock_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Live miniature preview of the stacked status bar icon
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MidnightCanvas),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = previewHourText,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 13.sp,
                                            lineHeight = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (statusBarEnabled) LunarIce else MaterialTheme.colorScheme.onBackground
                                        )
                                        Text(
                                            text = previewMinText,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 13.sp,
                                            lineHeight = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (statusBarEnabled) LunarIce else MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.statusBarClockTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (statusBarEnabled) {
                                        strings.statusBarClockActiveSub(primary.item.cityName(lang))
                                    } else {
                                        strings.statusBarClockDesc
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (statusBarEnabled) LunarIce else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Switch(
                            checked = statusBarEnabled,
                            onCheckedChange = onToggleStatusBarClock,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MidnightCanvas,
                                checkedTrackColor = LunarIce
                            ),
                            modifier = Modifier.testTag("switch_status_bar_clock_home")
                        )
                    }
                }
            }

            // Compact Live Widget Pin Banner
            item(key = "widget_banner") {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = SolarGoldContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, SolarGold.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable(onClick = onRequestAddWidget)
                        .testTag("add_widget_banner_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SolarGold.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Widgets,
                                    contentDescription = null,
                                    tint = SolarGold,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = strings.addWidgetAction,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = strings.addWidgetSubtitle(primary.item.cityName(lang)),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = strings.addWidgetAction,
                            tint = SolarGold
                        )
                    }
                }
            }

            // Saved Favorite Cities & Live Comparison Section Header
            item(key = "favorites_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = strings.pinnedZonesTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Surface(
                            shape = CircleShape,
                            color = HighCardSurface
                        ) {
                            Text(
                                text = uiState.favoriteZones.size.toString()
                                    .formatDigits(effectivePersianDigits),
                                style = MaterialTheme.typography.labelMedium,
                                color = SolarGold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }

                    FilledTonalButton(
                        onClick = onOpenZonesPicker,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("add_favorite_city_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = strings.addZone,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            if (uiState.favoriteZones.isEmpty()) {
                item(key = "favorites_empty") {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ElevatedCardSurface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Public,
                                contentDescription = null,
                                tint = SolarGold,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = strings.emptyFavoritesTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = strings.emptyFavoritesDesc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = onOpenZonesPicker,
                                modifier = Modifier.testTag("empty_add_city_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.emptyFavoritesBtn)
                            }
                        }
                    }
                }
            } else {
                items(
                    items = uiState.favoriteZones,
                    key = { it.snapshot.item.zoneId }
                ) { fav ->
                    FavoriteCityComparisonCard(
                        favorite = fav,
                        strings = strings,
                        primaryCityName = primary.item.cityName(lang),
                        is24Hour = prefs.is24Hour,
                        usePersianDigits = effectivePersianDigits,
                        onSelectAsPrimary = { onSelectFavoriteAsPrimary(fav.snapshot.item.zoneId) },
                        onRemove = { onRemoveFavorite(fav.snapshot.item.zoneId) }
                    )
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun HeroClockCard(
    uiState: ZoneClockUiState,
    onChangeTimezone: () -> Unit
) {
    val snapshot = uiState.primarySnapshot
    val prefs = uiState.preferences
    val strings = uiState.strings
    val lang = prefs.language
    val effectivePersianDigits = prefs.usePersianDigits && lang == AppLanguage.FA
    val phaseAccent = dayPhaseColor(snapshot.dayPhase)
    val phaseBg = dayPhaseContainer(snapshot.dayPhase)

    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = ElevatedCardSurface),
        border = BorderStroke(1.2.dp, phaseAccent.copy(alpha = 0.40f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_clock_card")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle generated world horizon artwork blended softly into background
            Image(
                painter = painterResource(id = R.drawable.img_world_horizon_1796835615048),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(0.28f)
            )

            // Gradient scrim for guaranteed contrast and horological depth
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MidnightCanvas.copy(alpha = 0.55f),
                                ElevatedCardSurface.copy(alpha = 0.82f),
                                MidnightCanvas.copy(alpha = 0.94f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Status chips row: Live independent badge + DayPhase + UTC Offset
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = DaylightContainer,
                            border = BorderStroke(1.dp, DaylightEmerald.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(DaylightEmerald)
                                )
                                Text(
                                    text = strings.liveBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DaylightEmerald,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = phaseBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = dayPhaseIcon(snapshot.dayPhase),
                                    contentDescription = null,
                                    tint = phaseAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = snapshot.dayPhase.label(lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = phaseAccent
                                )
                            }
                        }
                    }

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = HighCardSurface.copy(alpha = 0.90f),
                            border = BorderStroke(1.dp, phaseAccent.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = snapshot.utcOffsetText,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = phaseAccent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                // Selected City & Change Timezone CTA
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = snapshot.item.displayTitle(lang),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("selected_zone_title")
                        )
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = snapshot.item.zoneId,
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedButton(
                        onClick = onChangeTimezone,
                        border = BorderStroke(1.dp, SolarGold.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SolarGoldSoft),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("change_timezone_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Public,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.changeTimezone,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                // Optional Horological Analog Dial
                AnimatedVisibility(
                    visible = prefs.showAnalogClock,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AnalogClockDial(
                            hour24 = snapshot.hour24,
                            minute = snapshot.minute,
                            second = snapshot.second,
                            dayPhase = snapshot.dayPhase,
                            showSeconds = prefs.showSeconds,
                            modifier = Modifier.size(176.dp)
                        )
                    }
                }

                // Giant Crisp Digital Clock Readout (strictly LTR, resilient to Android 14 200% font scale)
                val digitFont = if (effectivePersianDigits) VazirmatnFontFamily else JetBrainsMonoFontFamily
                val currentDensity = LocalDensity.current
                val clampedClockDensity = Density(
                    density = currentDensity.density,
                    fontScale = currentDensity.fontScale.coerceAtMost(1.25f)
                )
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CompositionLocalProvider(
                        LocalLayoutDirection provides LayoutDirection.Ltr,
                        LocalDensity provides clampedClockDensity
                    ) {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.testTag("hero_digital_time")
                        ) {
                            Text(
                                text = snapshot.timeText,
                                fontFamily = digitFont,
                                fontSize = 54.sp,
                                lineHeight = 58.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                letterSpacing = (-1).sp,
                                maxLines = 1,
                                softWrap = false
                            )
                            if (prefs.showSeconds) {
                                Text(
                                    text = ":${snapshot.secondsText}",
                                    fontFamily = digitFont,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = phaseAccent,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(bottom = 7.dp, start = 2.dp)
                                )
                            }
                            if (!prefs.is24Hour) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = phaseBg,
                                    modifier = Modifier.padding(bottom = 10.dp)
                                ) {
                                    Text(
                                        text = snapshot.amPmLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = phaseAccent,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Selected timezone's exact Shamsi (FA mode) & Gregorian dates
                    if (prefs.showShamsiDate && lang == AppLanguage.FA) {
                        Text(
                            text = snapshot.shamsiDateFa,
                            style = MaterialTheme.typography.titleMedium,
                            color = SolarGoldSoft
                        )
                    }
                    Text(
                        text = snapshot.gregorianDateText,
                        style = if (lang == AppLanguage.EN) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
                        color = if (lang == AppLanguage.EN) SolarGoldSoft else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Bottom metadata strip: DST status + comparison against device timezone
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MidnightCanvas.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Schedule,
                                contentDescription = null,
                                tint = LunarIce,
                                modifier = Modifier.size(16.dp)
                            )
                            val diffSummary = if (uiState.isSameAsDeviceOffset) {
                                strings.sameAsDevice
                            } else {
                                strings.deviceDiffSummary(uiState.diffFromDevice, uiState.relativeDayFromDevice)
                            }
                            Text(
                                text = diffSummary,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (snapshot.isDstActive) {
                                strings.dstActive
                            } else {
                                strings.dstStandard
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (snapshot.isDstActive) SolarGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoriteCityComparisonCard(
    favorite: FavoriteZoneState,
    strings: AppStrings,
    primaryCityName: String,
    is24Hour: Boolean,
    usePersianDigits: Boolean,
    onSelectAsPrimary: () -> Unit,
    onRemove: () -> Unit
) {
    val snap = favorite.snapshot
    val lang = strings.language
    val phaseAccent = dayPhaseColor(snap.dayPhase)
    val digitFont = if (usePersianDigits) VazirmatnFontFamily else JetBrainsMonoFontFamily

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (favorite.isPrimary) HighCardSurface else ElevatedCardSurface
        ),
        border = BorderStroke(
            width = if (favorite.isPrimary) 1.5.dp else 1.dp,
            color = if (favorite.isPrimary) SolarGold.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onSelectAsPrimary)
            .testTag("favorite_zone_card_${snap.item.zoneId}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Start side: City info & comparison delta
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(dayPhaseContainer(snap.dayPhase)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = dayPhaseIcon(snap.dayPhase),
                        contentDescription = snap.dayPhase.label(lang),
                        tint = phaseAccent,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = snap.item.displayTitle(lang),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (favorite.isPrimary) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = if (lang == AppLanguage.EN) "Primary timezone" else "تایم‌زون اصلی",
                                tint = SolarGold,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    val comparisonLine = if (favorite.isPrimary) {
                        strings.primaryActiveLabel(snap.utcOffsetText)
                    } else {
                        strings.comparedToPrimary(favorite.relativeDay, favorite.diffFromPrimary, primaryCityName)
                    }
                    Text(
                        text = comparisonLine,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (favorite.isPrimary) SolarGoldSoft else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // End side: Live time readout + remove button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Column(horizontalAlignment = Alignment.End) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = snap.timeText,
                                fontFamily = digitFont,
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (favorite.isPrimary) SolarGold else MaterialTheme.colorScheme.onSurface
                            )
                            if (!is24Hour) {
                                Text(
                                    text = " ${snap.amPmLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = phaseAccent,
                                    modifier = Modifier.padding(bottom = 3.dp)
                                )
                            }
                        }
                        Text(
                            text = snap.utcOffsetText,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("remove_favorite_${snap.item.zoneId}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = if (lang == AppLanguage.EN) "Remove from favorites" else "حذف از منتخب‌ها",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

fun dayPhaseColor(phase: DayPhase): Color = when (phase) {
    DayPhase.MORNING, DayPhase.AFTERNOON -> SolarGold
    DayPhase.DAWN, DayPhase.EVENING -> TwilightCoral
    DayPhase.NIGHT -> LunarIce
}

fun dayPhaseContainer(phase: DayPhase): Color = when (phase) {
    DayPhase.MORNING, DayPhase.AFTERNOON -> SolarGoldContainer
    DayPhase.DAWN, DayPhase.EVENING -> TwilightContainer
    DayPhase.NIGHT -> LunarContainer
}

fun dayPhaseIcon(phase: DayPhase): ImageVector = when (phase) {
    DayPhase.MORNING, DayPhase.AFTERNOON -> Icons.Outlined.LightMode
    DayPhase.DAWN, DayPhase.EVENING -> Icons.Outlined.WbTwilight
    DayPhase.NIGHT -> Icons.Outlined.DarkMode
}
