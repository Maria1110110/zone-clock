package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.formatDigits
import com.example.pomodoro.DailyStudyBar
import com.example.pomodoro.PomodoroRepository
import com.example.ui.theme.ElevatedCardSurface
import com.example.ui.theme.HighCardSurface
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LunarIce
import com.example.ui.theme.MidnightCanvas
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SolarGoldSoft
import com.example.ui.theme.TomatoContainer
import com.example.ui.theme.TomatoGlow
import com.example.ui.theme.TomatoRed
import com.example.ui.theme.TomatoSoftText
import com.example.ui.theme.VazirmatnFontFamily
import kotlin.math.roundToInt

data class PomodoroUiState(
    val isRunning: Boolean = false,
    val durationMinutes: Int = PomodoroRepository.DEFAULT_DURATION_MINUTES,
    val todayMinutes: Int = 0,
    val todaySessions: Int = 0,
    val weeklyMinutes: Int = 0,
    val weeklySessions: Int = 0,
    val monthlyMinutes: Int = 0,
    val monthlySessions: Int = 0,
    val todayFormatted: String = "۰ دقیقه",
    val weeklyFormatted: String = "۰ دقیقه",
    val monthlyFormatted: String = "۰ دقیقه",
    val last7Days: List<DailyStudyBar> = emptyList(),
    val countdownText: String = "25:00",
    val progress: Float = 0f
)

private val presetDurations = listOf(15, 25, 35, 45)

@Composable
fun PomodoroTomatoCard(
    pomodoro: PomodoroUiState,
    strings: AppStrings,
    usePersianDigits: Boolean,
    onToggleTomatoTimer: () -> Unit,
    onDurationChange: (Int) -> Unit,
    onTestSound: () -> Unit,
    onResetTodayStudy: () -> Unit,
    onClearAllStudyHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAdjustPanel by remember { mutableStateOf(false) }
    val animatedProgress by animateFloatAsState(
        targetValue = pomodoro.progress,
        label = "pomodoro_ring_progress"
    )
    val isFa = strings.language == AppLanguage.FA
    val digitFont = if (usePersianDigits && isFa) VazirmatnFontFamily else JetBrainsMonoFontFamily

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (pomodoro.isRunning) TomatoContainer else ElevatedCardSurface
        ),
        border = BorderStroke(
            width = if (pomodoro.isRunning) 1.5.dp else 1.dp,
            color = if (pomodoro.isRunning) TomatoGlow.copy(alpha = 0.8f) else TomatoRed.copy(alpha = 0.42f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("pomodoro_tomato_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top interactive tomato + live countdown row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(94.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleTomatoTimer)
                        .testTag("pomodoro_tomato_button")
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 5.dp.toPx()
                        drawCircle(
                            color = TomatoRed.copy(alpha = 0.22f),
                            style = Stroke(width = strokeWidth)
                        )
                        if (pomodoro.isRunning) {
                            drawArc(
                                color = TomatoGlow,
                                startAngle = -90f,
                                sweepAngle = (animatedProgress * 360f).coerceAtLeast(6f),
                                useCenter = false,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(MidnightCanvas.copy(alpha = 0.65f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_tomato),
                            contentDescription = strings.pomodoroCardTitle,
                            modifier = Modifier
                                .size(54.dp)
                                .padding(bottom = 8.dp)
                        )

                        // Today's 24h cumulative study time overlaid right on the Tomato
                        val currentDensity = LocalDensity.current
                        val badgeDensity = Density(
                            density = currentDensity.density,
                            fontScale = currentDensity.fontScale.coerceAtMost(1.15f)
                        )
                        CompositionLocalProvider(LocalDensity provides badgeDensity) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MidnightCanvas.copy(alpha = 0.90f),
                                border = BorderStroke(0.8.dp, TomatoGlow.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 4.dp)
                            ) {
                                Text(
                                    text = pomodoro.todayFormatted,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TomatoSoftText,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                        .testTag("pomodoro_total_on_tomato")
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.pomodoroCardTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = TomatoRed.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, TomatoGlow.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { showAdjustPanel = !showAdjustPanel }
                                .testTag("pomodoro_toggle_customize_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Tune,
                                    contentDescription = strings.pomodoroDurationSetting,
                                    tint = TomatoSoftText,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = strings.pomodoroMinutesFull(pomodoro.durationMinutes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TomatoSoftText,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = pomodoro.countdownText,
                                fontFamily = digitFont,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (pomodoro.isRunning) SolarGold else MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.testTag("pomodoro_countdown_text")
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (pomodoro.isRunning) TomatoRed else TomatoRed.copy(alpha = 0.22f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onToggleTomatoTimer)
                                .testTag("pomodoro_start_stop_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (pomodoro.isRunning) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (pomodoro.isRunning) strings.pomodoroStop else strings.pomodoroStart,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Text(
                        text = if (pomodoro.isRunning) {
                            strings.pomodoroRunningHint
                        } else {
                            strings.pomodoroAutoResetHint
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (pomodoro.isRunning) SolarGoldSoft else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Always-visible Daily (24h) / Weekly (7d) / Monthly (30d) Pomodoro Totals Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StudyStatTile(
                    label = strings.pomodoroStatToday,
                    durationText = pomodoro.todayFormatted,
                    sessionsLabel = strings.pomodoroTomatoesCount(pomodoro.todaySessions),
                    accentColor = TomatoGlow,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pomodoro_stat_today_tile")
                )
                StudyStatTile(
                    label = strings.pomodoroStatWeekly,
                    durationText = pomodoro.weeklyFormatted,
                    sessionsLabel = strings.pomodoroTomatoesCount(pomodoro.weeklySessions),
                    accentColor = SolarGold,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pomodoro_stat_weekly_tile")
                )
                StudyStatTile(
                    label = strings.pomodoroStatMonthly,
                    durationText = pomodoro.monthlyFormatted,
                    sessionsLabel = strings.pomodoroTomatoesCount(pomodoro.monthlySessions),
                    accentColor = LunarIce,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pomodoro_stat_monthly_tile")
                )
            }

            // Expandable 7-day chart + 15..45 min duration configurator + test chime + reset actions
            AnimatedVisibility(
                visible = showAdjustPanel,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

                    // Mini 7-Day Study Breakdown Chart
                    if (pomodoro.last7Days.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.BarChart,
                                    contentDescription = null,
                                    tint = SolarGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = strings.pomodoroWeeklyChartTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            WeeklyPomodoroBarChart(
                                days = pomodoro.last7Days,
                                usePersianDigits = isFa
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.pomodoroDurationSetting,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = strings.pomodoroMinutesFull(pomodoro.durationMinutes),
                            style = MaterialTheme.typography.titleMedium,
                            color = SolarGold,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Slider(
                            value = pomodoro.durationMinutes.toFloat(),
                            onValueChange = { onDurationChange(it.roundToInt()) },
                            valueRange = PomodoroRepository.MIN_DURATION_MINUTES.toFloat()..PomodoroRepository.MAX_DURATION_MINUTES.toFloat(),
                            steps = PomodoroRepository.MAX_DURATION_MINUTES - PomodoroRepository.MIN_DURATION_MINUTES - 1,
                            colors = SliderDefaults.colors(
                                thumbColor = TomatoGlow,
                                activeTrackColor = TomatoRed,
                                inactiveTrackColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pomodoro_duration_slider")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        presetDurations.forEach { preset ->
                            val selected = pomodoro.durationMinutes == preset
                            FilterChip(
                                selected = selected,
                                onClick = { onDurationChange(preset) },
                                label = {
                                    Text(
                                        text = strings.pomodoroMinutesShort(preset),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TomatoRed.copy(alpha = 0.35f),
                                    selectedLabelColor = TomatoSoftText
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pomodoro_preset_$preset")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onTestSound,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            border = BorderStroke(1.dp, SolarGold.copy(alpha = 0.5f)),
                            modifier = Modifier.testTag("pomodoro_test_sound_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MusicNote,
                                contentDescription = null,
                                tint = SolarGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.pomodoroTestSound,
                                style = MaterialTheme.typography.labelMedium,
                                color = SolarGoldSoft
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            if (pomodoro.todayMinutes > 0) {
                                TextButton(
                                    onClick = onResetTodayStudy,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("pomodoro_reset_today_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = null,
                                        tint = TomatoSoftText,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = strings.pomodoroResetToday,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TomatoSoftText
                                    )
                                }
                            }
                            if (pomodoro.monthlyMinutes > 0) {
                                TextButton(
                                    onClick = onClearAllStudyHistory,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("pomodoro_clear_all_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = strings.pomodoroClearAll,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudyStatTile(
    label: String,
    durationText: String,
    sessionsLabel: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MidnightCanvas.copy(alpha = 0.62f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = durationText,
                style = MaterialTheme.typography.labelLarge,
                color = accentColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = sessionsLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun WeeklyPomodoroBarChart(
    days: List<DailyStudyBar>,
    usePersianDigits: Boolean
) {
    val maxMinutes = (days.maxOfOrNull { it.minutes } ?: 0).coerceAtLeast(25)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MidnightCanvas.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            days.forEach { bar ->
                val heightRatio = if (bar.minutes == 0) 0.08f else (bar.minutes.toFloat() / maxMinutes.toFloat()).coerceIn(0.14f, 1f)
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (bar.minutes > 0) "${bar.minutes}".formatDigits(usePersianDigits) else "0".formatDigits(usePersianDigits),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (bar.isToday) SolarGold else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Box(
                        modifier = Modifier
                            .height(54.dp)
                            .width(18.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height((54f * heightRatio).dp)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 3.dp, bottomEnd = 3.dp))
                                .background(
                                    when {
                                        bar.minutes == 0 -> HighCardSurface
                                        bar.isToday -> TomatoGlow
                                        else -> SolarGold.copy(alpha = 0.78f)
                                    }
                                )
                        )
                    }
                    Text(
                        text = bar.dayLabelFa,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (bar.isToday) TomatoSoftText else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (bar.isToday) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
