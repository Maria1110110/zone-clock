package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.ClockPreferences
import com.example.ui.theme.DeepSlateSurface
import com.example.ui.theme.ElevatedCardSurface
import com.example.ui.theme.MidnightCanvas
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SolarGoldContainer
import com.example.ui.theme.SolarGoldSoft

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    preferences: ClockPreferences,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    on24HourChange: (Boolean) -> Unit,
    onShowSecondsChange: (Boolean) -> Unit,
    onShowAnalogChange: (Boolean) -> Unit,
    onShowShamsiChange: (Boolean) -> Unit,
    onUsePersianDigitsChange: (Boolean) -> Unit,
    onShowStatusBarClockChange: (Boolean) -> Unit,
    onRequestAddWidget: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DeepSlateSurface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = strings.settingsTitle,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            // Bilingual Language Switcher (Persian / English)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Language,
                        contentDescription = null,
                        tint = SolarGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = strings.settingLanguageTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = strings.settingLanguageDesc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val isFa = preferences.language == AppLanguage.FA
                    val isEn = preferences.language == AppLanguage.EN

                    FilterChip(
                        selected = isFa,
                        onClick = { onLanguageChange(AppLanguage.FA) },
                        label = {
                            Text(
                                text = "فارسی",
                                style = MaterialTheme.typography.titleMedium
                            )
                        },
                        leadingIcon = if (isFa) {
                            {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SolarGoldContainer,
                            selectedLabelColor = SolarGoldSoft,
                            selectedLeadingIconColor = SolarGold,
                            containerColor = ElevatedCardSurface,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isFa,
                            borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                            selectedBorderColor = SolarGold.copy(alpha = 0.75f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("lang_chip_fa")
                    )

                    FilterChip(
                        selected = isEn,
                        onClick = { onLanguageChange(AppLanguage.EN) },
                        label = {
                            Text(
                                text = "English",
                                style = MaterialTheme.typography.titleMedium
                            )
                        },
                        leadingIcon = if (isEn) {
                            {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SolarGoldContainer,
                            selectedLabelColor = SolarGoldSoft,
                            selectedLeadingIconColor = SolarGold,
                            containerColor = ElevatedCardSurface,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isEn,
                            borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                            selectedBorderColor = SolarGold.copy(alpha = 0.75f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("lang_chip_en")
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

            SettingSwitchRow(
                title = strings.setting24hTitle,
                description = strings.setting24hDesc,
                checked = preferences.is24Hour,
                onCheckedChange = on24HourChange,
                testTag = "switch_24h"
            )

            SettingSwitchRow(
                title = strings.settingSecondsTitle,
                description = strings.settingSecondsDesc,
                checked = preferences.showSeconds,
                onCheckedChange = onShowSecondsChange,
                testTag = "switch_seconds"
            )

            SettingSwitchRow(
                title = strings.settingAnalogTitle,
                description = strings.settingAnalogDesc,
                checked = preferences.showAnalogClock,
                onCheckedChange = onShowAnalogChange,
                testTag = "switch_analog"
            )

            if (preferences.language == AppLanguage.FA) {
                SettingSwitchRow(
                    title = strings.settingShamsiTitle,
                    description = strings.settingShamsiDesc,
                    checked = preferences.showShamsiDate,
                    onCheckedChange = onShowShamsiChange,
                    testTag = "switch_shamsi"
                )

                SettingSwitchRow(
                    title = strings.settingPersianDigitsTitle,
                    description = strings.settingPersianDigitsDesc,
                    checked = preferences.usePersianDigits,
                    onCheckedChange = onUsePersianDigitsChange,
                    testTag = "switch_persian_digits"
                )
            }

            SettingSwitchRow(
                title = strings.statusBarClockTitle,
                description = strings.statusBarClockDesc,
                checked = preferences.showStatusBarClock,
                onCheckedChange = onShowStatusBarClockChange,
                testTag = "switch_status_bar_clock_settings"
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

            Button(
                onClick = {
                    onDismiss()
                    onRequestAddWidget()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("settings_add_widget_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Widgets,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.addWidgetAction,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MidnightCanvas,
                checkedTrackColor = SolarGold
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
