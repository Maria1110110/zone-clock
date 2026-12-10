package com.example.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.data.WorldRegion
import com.example.ui.theme.ElevatedCardSurface
import com.example.ui.theme.HighCardSurface
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SolarGoldContainer
import com.example.ui.theme.SolarGoldSoft
import com.example.ui.theme.VazirmatnFontFamily

@Composable
fun TimeZoneExplorerScreen(
    uiState: ZoneClockUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectRegion: (WorldRegion) -> Unit,
    onSelectPrimaryZone: (String) -> Unit,
    onToggleFavoriteZone: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = uiState.preferences
    val strings = uiState.strings
    val lang = prefs.language
    val effectivePersianDigits = prefs.usePersianDigits && lang == AppLanguage.FA

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(top = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.navZones,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = strings.explorerSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Bilingual Search Input
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            text = strings.searchPlaceholder,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = SolarGold
                        )
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier.testTag("clear_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = if (lang == AppLanguage.EN) "Clear search" else "پاک کردن جستجو"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ElevatedCardSurface,
                        unfocusedContainerColor = ElevatedCardSurface,
                        focusedBorderColor = SolarGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("timezone_search_input")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Region Filter Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(WorldRegion.entries, key = { it.name }) { region ->
                    val selected = uiState.selectedRegion == region
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectRegion(region) },
                        label = {
                            Text(
                                text = region.title(lang),
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SolarGoldContainer,
                            selectedLabelColor = SolarGoldSoft,
                            containerColor = ElevatedCardSurface,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                            selectedBorderColor = SolarGold.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier.testTag("region_chip_${region.name.lowercase()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (uiState.explorerZones.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SearchOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = strings.noZonesFound,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = strings.noZonesHint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = uiState.explorerZones,
                        key = { it.item.zoneId }
                    ) { row ->
                        ExplorerZoneRow(
                            row = row,
                            language = lang,
                            is24Hour = prefs.is24Hour,
                            usePersianDigits = effectivePersianDigits,
                            onSelectPrimary = { onSelectPrimaryZone(row.item.zoneId) },
                            onToggleFavorite = { onToggleFavoriteZone(row.item.zoneId) }
                        )
                    }
                    item(key = "explorer_bottom_spacer") {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ExplorerZoneRow(
    row: ExplorerZoneState,
    language: AppLanguage,
    is24Hour: Boolean,
    usePersianDigits: Boolean,
    onSelectPrimary: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val phaseColor = dayPhaseColor(row.dayPhase)
    val digitFont = if (usePersianDigits) VazirmatnFontFamily else JetBrainsMonoFontFamily

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (row.isPrimary) HighCardSurface else ElevatedCardSurface
        ),
        border = BorderStroke(
            width = if (row.isPrimary) 1.5.dp else 1.dp,
            color = if (row.isPrimary) SolarGold.copy(alpha = 0.75f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onSelectPrimary)
            .testTag("explorer_zone_${row.item.zoneId}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 6.dp, top = 11.dp, bottom = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(dayPhaseContainer(row.dayPhase)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = dayPhaseIcon(row.dayPhase),
                        contentDescription = row.dayPhase.label(language),
                        tint = phaseColor,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = row.item.displayTitle(language),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (row.isPrimary) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = if (language == AppLanguage.EN) "Selected" else "انتخاب شده",
                                tint = SolarGold,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = "${row.item.zoneId} • ${row.utcOffsetText}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = row.timeText,
                            fontFamily = digitFont,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (row.isPrimary) SolarGold else MaterialTheme.colorScheme.onSurface
                        )
                        if (!is24Hour) {
                            Text(
                                text = " ${row.amPmLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = phaseColor,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("star_zone_${row.item.zoneId}")
                ) {
                    Icon(
                        imageVector = if (row.isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                        contentDescription = if (row.isFavorite) {
                            if (language == AppLanguage.EN) "Remove from favorites" else "حذف از منتخب‌ها"
                        } else {
                            if (language == AppLanguage.EN) "Add to favorites" else "افزودن به منتخب‌ها"
                        },
                        tint = if (row.isFavorite) SolarGold else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
