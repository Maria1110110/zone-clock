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
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ClockPreferences
import com.example.ui.theme.DeepSlateSurface
import com.example.ui.theme.MidnightCanvas
import com.example.ui.theme.SolarGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    preferences: ClockPreferences,
    onDismiss: () -> Unit,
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
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            SettingSwitchRow(
                title = stringResource(R.string.setting_24h_title),
                description = stringResource(R.string.setting_24h_desc),
                checked = preferences.is24Hour,
                onCheckedChange = on24HourChange,
                testTag = "switch_24h"
            )

            SettingSwitchRow(
                title = stringResource(R.string.setting_seconds_title),
                description = stringResource(R.string.setting_seconds_desc),
                checked = preferences.showSeconds,
                onCheckedChange = onShowSecondsChange,
                testTag = "switch_seconds"
            )

            SettingSwitchRow(
                title = stringResource(R.string.setting_analog_title),
                description = stringResource(R.string.setting_analog_desc),
                checked = preferences.showAnalogClock,
                onCheckedChange = onShowAnalogChange,
                testTag = "switch_analog"
            )

            SettingSwitchRow(
                title = stringResource(R.string.setting_shamsi_title),
                description = stringResource(R.string.setting_shamsi_desc),
                checked = preferences.showShamsiDate,
                onCheckedChange = onShowShamsiChange,
                testTag = "switch_shamsi"
            )

            SettingSwitchRow(
                title = stringResource(R.string.setting_persian_digits_title),
                description = stringResource(R.string.setting_persian_digits_desc),
                checked = preferences.usePersianDigits,
                onCheckedChange = onUsePersianDigitsChange,
                testTag = "switch_persian_digits"
            )

            SettingSwitchRow(
                title = stringResource(R.string.status_bar_clock_title),
                description = stringResource(R.string.status_bar_clock_desc),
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
                    text = stringResource(R.string.add_widget_action),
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
