package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.ZoneClockSnapshot
import com.example.ui.theme.DaylightContainer
import com.example.ui.theme.DaylightEmerald
import com.example.ui.theme.ElevatedCardSurface
import com.example.ui.theme.HighCardSurface
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LunarContainer
import com.example.ui.theme.LunarIce
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SolarGoldContainer
import com.example.ui.theme.SolarGoldSoft
import com.example.ui.theme.VazirmatnFontFamily
import kotlin.math.roundToInt

@Composable
fun TimeConverterScreen(
    uiState: ZoneClockUiState,
    onMinuteChange: (Int) -> Unit,
    onResetToLive: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = uiState.preferences
    val strings = uiState.strings
    val lang = prefs.language
    val primary = uiState.converterPrimarySnapshot
    val isLive = uiState.converterMinuteOfDay == null
    val currentSliderMinute = uiState.converterMinuteOfDay ?: (primary.hour24 * 60 + primary.minute)
    val effectivePersianDigits = prefs.usePersianDigits && lang == AppLanguage.FA
    val digitFont = if (effectivePersianDigits) VazirmatnFontFamily else JetBrainsMonoFontFamily

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "converter_header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = strings.converterTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = strings.converterSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Primary timezone interactive time scrubber
            item(key = "converter_scrubber_card") {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = HighCardSurface),
                    border = BorderStroke(1.2.dp, SolarGold.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = primary.item.displayTitle(lang),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (prefs.showShamsiDate && lang == AppLanguage.FA) {
                                        primary.shamsiDateFa
                                    } else {
                                        primary.gregorianDateText
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isLive) DaylightContainer else SolarGoldContainer
                            ) {
                                Text(
                                    text = if (isLive) {
                                        strings.converterLiveBadge
                                    } else {
                                        strings.converterPreviewBadge
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isLive) DaylightEmerald else SolarGoldSoft,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Text(
                                    text = primary.timeText,
                                    fontFamily = digitFont,
                                    fontSize = 42.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SolarGold
                                )
                                if (!prefs.is24Hour) {
                                    Text(
                                        text = " ${primary.amPmLabel}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SolarGoldSoft,
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    )
                                }
                            }

                            Slider(
                                value = currentSliderMinute.toFloat(),
                                onValueChange = { raw ->
                                    val snapped = ((raw / 15f).roundToInt() * 15).coerceIn(0, 1425)
                                    onMinuteChange(snapped)
                                },
                                valueRange = 0f..1425f,
                                colors = SliderDefaults.colors(
                                    thumbColor = SolarGold,
                                    activeTrackColor = SolarGold,
                                    inactiveTrackColor = MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("converter_time_slider")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("00:00", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("06:00", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("12:00", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("18:00", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("23:45", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        if (!isLive) {
                            FilledTonalButton(
                                onClick = onResetToLive,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("converter_reset_live_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.RestartAlt,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = strings.converterResetLive)
                            }
                        }
                    }
                }
            }

            // Device's own timezone reference card (strictly for comparison)
            item(key = "converter_device_card") {
                ConverterComparisonCard(
                    title = uiState.converterDeviceSnapshot.item.displayTitle(lang),
                    subtitle = "${strings.converterDeviceZoneLabel} • ${uiState.converterDeviceRelativeDay}",
                    snapshot = uiState.converterDeviceSnapshot,
                    diffLabel = uiState.converterDeviceDiff,
                    is24Hour = prefs.is24Hour,
                    usePersianDigits = effectivePersianDigits,
                    isDeviceZone = true
                )
            }

            // All saved favorite cities compared against the selected primary hour
            items(
                items = uiState.converterFavoriteZones,
                key = { it.snapshot.item.zoneId }
            ) { fav ->
                ConverterComparisonCard(
                    title = fav.snapshot.item.displayTitle(lang),
                    subtitle = "${fav.relativeDay} • ${fav.snapshot.item.zoneId}",
                    snapshot = fav.snapshot,
                    diffLabel = fav.diffFromPrimary,
                    is24Hour = prefs.is24Hour,
                    usePersianDigits = effectivePersianDigits,
                    isDeviceZone = false
                )
            }

            item(key = "converter_bottom_spacer") {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ConverterComparisonCard(
    title: String,
    subtitle: String,
    snapshot: ZoneClockSnapshot,
    diffLabel: String,
    is24Hour: Boolean,
    usePersianDigits: Boolean,
    isDeviceZone: Boolean
) {
    val phaseColor = dayPhaseColor(snapshot.dayPhase)
    val digitFont = if (usePersianDigits) VazirmatnFontFamily else JetBrainsMonoFontFamily

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = ElevatedCardSurface),
        border = BorderStroke(
            width = 1.dp,
            color = if (isDeviceZone) LunarIce.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        ),
        modifier = Modifier.fillMaxWidth()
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
                        .background(if (isDeviceZone) LunarContainer else dayPhaseContainer(snapshot.dayPhase)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isDeviceZone) Icons.Filled.PhoneAndroid else dayPhaseIcon(snapshot.dayPhase),
                        contentDescription = null,
                        tint = if (isDeviceZone) LunarIce else phaseColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isDeviceZone) LunarIce else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = diffLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = snapshot.timeText,
                            fontFamily = digitFont,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (!is24Hour) {
                            Text(
                                text = " ${snapshot.amPmLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = phaseColor,
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = snapshot.utcOffsetText,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
