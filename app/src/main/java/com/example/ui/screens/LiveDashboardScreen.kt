package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.DeviceThermostat
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AlertHistoryItem
import com.example.model.HistoryFilter
import com.example.model.LocationRiskZone
import com.example.model.MeghAlertUiState
import com.example.model.RiskFilter
import com.example.model.RiskLevel
import com.example.model.SafetyLanguage
import com.example.model.TalukStation
import com.example.model.WeatherFeedStatus
import com.example.ui.components.HistoryStatusPill
import com.example.ui.components.OutlinedSectionCard
import com.example.ui.components.RiskBadgePill
import com.example.ui.components.WeatherLightningMapCard
import com.example.ui.theme.MeghAlertTextStyles
import com.example.ui.theme.MeghAlertThemeTokens
import java.util.Locale

@Composable
fun LiveDashboardScreen(
    uiState: MeghAlertUiState,
    onSelectStation: (String) -> Unit,
    onToggleBuzzer: () -> Unit,
    onToggleLightningLayer: () -> Unit,
    onToggleStormCellLayer: () -> Unit,
    onToggleWindLayer: () -> Unit,
    onSelectMapTimeStep: (Int) -> Unit,
    onSelectMapPin: (String) -> Unit,
    onSelectLocationRiskFilter: (RiskFilter) -> Unit,
    onSelectHistoryFilter: (HistoryFilter) -> Unit,
    onSelectSafetyLanguage: (SafetyLanguage) -> Unit,
    onOpenAlerts: () -> Unit,
    onOpenSafety: () -> Unit,
    onRetryWeatherSync: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val station = uiState.selectedStation
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val activeJumpSection by remember {
        derivedStateOf {
            when (listState.firstVisibleItemIndex) {
                0, 1 -> 0 // Status
                2 -> 1    // Map
                3 -> 2    // Places
                else -> 3 // History / Bottom
            }
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 640.dp

        Column(modifier = Modifier.fillMaxSize()) {
            SectionQuickJumpBar(
                activeSection = activeJumpSection,
                onJumpTo = { sectionIndex ->
                    val targetItem = when (sectionIndex) {
                        0 -> 0 // hero_status
                        1 -> 2 // interactive_map
                        2 -> 3 // location_risk
                        else -> 5 // alert_history
                    }
                    coroutineScope.launch {
                        listState.animateScrollToItem(targetItem)
                    }
                },
            )

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item(key = "station_and_hero") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OpenWeatherFeedStatusStrip(
                            status = uiState.feedStatus,
                            onRetry = onRetryWeatherSync,
                        )
                        StationPillSwitcher(
                            stations = uiState.stations,
                            selectedStationId = station.id,
                            onSelectStation = onSelectStation,
                        )
                        MonitoringStatusHeroCard(
                            station = station,
                            isBuzzerActive = uiState.isBuzzerActive,
                            isWideLayout = isWide,
                            onToggleBuzzer = onToggleBuzzer,
                            onOpenAlerts = onOpenAlerts,
                        )
                    }
                }

                item(key = "esp_sensors") {
                    EspSensorCardsSection(
                        station = station,
                        isLiveFeed = uiState.feedStatus is WeatherFeedStatus.Live,
                        isWideLayout = isWide,
                    )
                }

                item(key = "interactive_map") {
                    WeatherLightningMapCard(
                        mapState = uiState.mapState,
                        pins = uiState.mapPins,
                        selectedPin = uiState.selectedMapPin,
                        lastUpdatedTime = uiState.lastUpdatedTime,
                        isWideLayout = isWide,
                        onToggleLightning = onToggleLightningLayer,
                        onToggleStormCell = onToggleStormCellLayer,
                        onToggleWind = onToggleWindLayer,
                        onSelectTimeStep = onSelectMapTimeStep,
                        onSelectPin = onSelectMapPin,
                    )
                }

                item(key = "location_risk") {
                    LocationRiskSection(
                        zones = uiState.filteredLocationRiskZones,
                        activeFilter = uiState.locationRiskFilter,
                        isWideLayout = isWide,
                        onSelectFilter = onSelectLocationRiskFilter,
                        onZoneClick = { pinId ->
                            onSelectMapPin(pinId)
                            coroutineScope.launch {
                                listState.animateScrollToItem(2)
                            }
                        },
                    )
                }

                item(key = "trend_and_safety") {
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            PressureTrendSixHourCard(
                                station = station,
                                modifier = Modifier.weight(1f),
                            )
                            BilingualFarmerSafetyCard(
                                language = uiState.safetyLanguage,
                                onSelectLanguage = onSelectSafetyLanguage,
                                onOpenSafety = onOpenSafety,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            PressureTrendSixHourCard(station = station)
                            BilingualFarmerSafetyCard(
                                language = uiState.safetyLanguage,
                                onSelectLanguage = onSelectSafetyLanguage,
                                onOpenSafety = onOpenSafety,
                            )
                        }
                    }
                }

                item(key = "alert_history") {
                    MonitoringAlertHistoryCard(
                        items = uiState.filteredAlertHistory,
                        activeFilter = uiState.historyFilter,
                        onSelectFilter = onSelectHistoryFilter,
                        onHistoryItemClick = onOpenAlerts,
                    )
                }

                item(key = "bottom_spacer") {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun SectionQuickJumpBar(
    activeSection: Int,
    onJumpTo: (Int) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val items = listOf(
        Triple(0, Icons.Outlined.Sensors, stringResource(R.string.jump_status)),
        Triple(1, Icons.Outlined.Map, stringResource(R.string.jump_map)),
        Triple(2, Icons.Outlined.LocationOn, stringResource(R.string.jump_places)),
        Triple(3, Icons.Outlined.History, stringResource(R.string.jump_history)),
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colorScheme.surfaceContainerLowest)
            .testTag("live_quick_jump_bar"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items.forEach { (idx, icon, label) ->
                val selected = activeSection == idx
                val pillBg by animateColorAsState(
                    targetValue = if (selected) colorScheme.surfaceVariant else Color.Transparent,
                    animationSpec = tween(durationMillis = 160),
                    label = "jump_bg_$idx",
                )
                val pillFg by animateColorAsState(
                    targetValue = if (selected) colorScheme.primary else colorScheme.onSurfaceVariant,
                    animationSpec = tween(durationMillis = 160),
                    label = "jump_fg_$idx",
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 38.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(pillBg)
                        .clickable(role = Role.Tab, onClick = { onJumpTo(idx) })
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                        .testTag("quick_jump_$idx"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = pillFg,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = pillFg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = colorScheme.outlineVariant)
    }
}

@Composable
private fun OpenWeatherFeedStatusStrip(
    status: WeatherFeedStatus,
    onRetry: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val extended = MeghAlertThemeTokens.extendedColors

    val (bg, fg, border, icon, text) = when (status) {
        is WeatherFeedStatus.Live -> FeedStripStyle(
            extended.successContainer,
            extended.onSuccessContainer,
            extended.success,
            Icons.Rounded.CloudDone,
            stringResource(R.string.owm_status_live, status.updatedAt),
        )
        is WeatherFeedStatus.Loading -> FeedStripStyle(
            colorScheme.surfaceContainerLow,
            colorScheme.onSurfaceVariant,
            colorScheme.outlineVariant,
            Icons.Rounded.Sync,
            stringResource(R.string.owm_status_syncing),
        )
        is WeatherFeedStatus.MissingApiKey -> FeedStripStyle(
            extended.warningContainer,
            extended.onWarningContainer,
            extended.warning,
            Icons.Rounded.CloudOff,
            stringResource(R.string.owm_status_missing_key),
        )
        is WeatherFeedStatus.Error -> FeedStripStyle(
            colorScheme.errorContainer,
            colorScheme.onErrorContainer,
            colorScheme.error,
            Icons.Rounded.CloudOff,
            status.message,
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("owm_feed_status_strip"),
        shape = RoundedCornerShape(6.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                modifier = Modifier.weight(1f),
            )
            if (status is WeatherFeedStatus.Error) {
                Text(
                    text = stringResource(R.string.owm_btn_retry),
                    style = MaterialTheme.typography.labelLarge,
                    color = fg,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable(role = Role.Button, onClick = onRetry)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("owm_retry_btn"),
                )
            }
        }
    }
}

private data class FeedStripStyle(
    val bg: Color,
    val fg: Color,
    val border: Color,
    val icon: ImageVector,
    val text: String,
)

@Composable
private fun StationPillSwitcher(
    stations: List<TalukStation>,
    selectedStationId: String,
    onSelectStation: (String) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(colorScheme.surfaceContainerLow)
            .border(1.dp, colorScheme.outlineVariant, RoundedCornerShape(8.dp))
            .padding(4.dp)
            .testTag("live_station_switcher"),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        stations.forEach { station ->
            val selected = station.id == selectedStationId
            val pillBg by animateColorAsState(
                targetValue = if (selected) colorScheme.primary else Color.Transparent,
                animationSpec = tween(durationMillis = 160),
                label = "station_bg_${station.id}",
            )
            val pillFg by animateColorAsState(
                targetValue = if (selected) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                animationSpec = tween(durationMillis = 160),
                label = "station_fg_${station.id}",
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(pillBg)
                    .clickable(role = Role.Tab, onClick = { onSelectStation(station.id) })
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .testTag("station_pill_${station.id}"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = station.shortName,
                    style = MaterialTheme.typography.labelLarge,
                    color = pillFg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun MonitoringStatusHeroCard(
    station: TalukStation,
    isBuzzerActive: Boolean,
    isWideLayout: Boolean,
    onToggleBuzzer: () -> Unit,
    onOpenAlerts: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val extended = MeghAlertThemeTokens.extendedColors
    val haptic = LocalHapticFeedback.current

    val (targetBg, targetFg, targetBorder, icon) = when (station.riskLevel) {
        RiskLevel.HIGH_RISK -> HeroStyle(
            colorScheme.errorContainer,
            colorScheme.onErrorContainer,
            colorScheme.error,
            Icons.Rounded.Bolt,
        )
        RiskLevel.WATCH -> HeroStyle(
            extended.warningContainer,
            extended.onWarningContainer,
            extended.warning,
            Icons.Rounded.Warning,
        )
        RiskLevel.CLEAR -> HeroStyle(
            extended.successContainer,
            extended.onSuccessContainer,
            extended.success,
            Icons.Rounded.CheckCircle,
        )
    }

    val bgColor by animateColorAsState(targetValue = targetBg, animationSpec = tween(200), label = "hero_bg")
    val fgColor by animateColorAsState(targetValue = targetFg, animationSpec = tween(200), label = "hero_fg")
    val borderColor by animateColorAsState(targetValue = targetBorder, animationSpec = tween(200), label = "hero_border")

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = 0.85f,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
            .testTag("live_hero_status_card"),
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        val actionButtons: @Composable () -> Unit = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = if (isWideLayout) Modifier else Modifier.fillMaxWidth(),
            ) {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggleBuzzer()
                    },
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.error,
                        contentColor = colorScheme.onError,
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    modifier = Modifier
                        .let { if (isWideLayout) it else it.weight(1f) }
                        .heightIn(min = 48.dp)
                        .testTag("live_buzzer_toggle_btn"),
                ) {
                    Icon(
                        imageVector = if (isBuzzerActive) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = if (isBuzzerActive) {
                            stringResource(R.string.live_btn_mute_buzzer)
                        } else {
                            stringResource(R.string.live_btn_sound_buzzer)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                    )
                }

                if (station.riskLevel != RiskLevel.CLEAR) {
                    OutlinedButton(
                        onClick = onOpenAlerts,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, borderColor),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = colorScheme.surfaceContainerLowest,
                            contentColor = colorScheme.onSurface,
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("live_open_alerts_btn"),
                    ) {
                        Text(
                            text = stringResource(R.string.btn_open_storm_alert),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        val heroTextBlock: @Composable (Modifier) -> Unit = { blockModifier ->
            Row(
                modifier = blockModifier,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fgColor,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(28.dp),
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = station.heroEyebrow.uppercase(Locale.US),
                        style = MaterialTheme.typography.labelSmall,
                        color = fgColor,
                    )
                    Text(
                        text = station.heroTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = fgColor,
                    )
                    Text(
                        text = station.heroCopy,
                        style = MaterialTheme.typography.bodyLarge,
                        color = fgColor,
                    )
                }
            }
        }

        if (isWideLayout) {
            Row(
                modifier = Modifier.padding(20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                heroTextBlock(Modifier.weight(1f))
                actionButtons()
            }
        } else {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                heroTextBlock(Modifier.fillMaxWidth())
                actionButtons()
            }
        }
    }
}

private data class HeroStyle(
    val bg: Color,
    val fg: Color,
    val border: Color,
    val icon: ImageVector,
)

@Composable
private fun EspSensorCardsSection(
    station: TalukStation,
    isLiveFeed: Boolean,
    isWideLayout: Boolean,
) {
    val colorScheme = MaterialTheme.colorScheme
    val tempVal = String.format(Locale.US, "%.1f °C", station.tempCelsius)
    val humVal = "${station.humidityPercent}% RH"
    val pressVal = String.format(Locale.US, "%.1f hPa", station.pressureHpa)
    val tempSub = if (isLiveFeed) {
        stringResource(R.string.owm_sensor_feed_live)
    } else {
        stringResource(R.string.live_sensor_temp_sub)
    }

    if (isWideLayout) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            EspSensorCard(
                label = stringResource(R.string.live_sensor_temp),
                value = tempVal,
                subtitle = tempSub,
                subtitleColor = colorScheme.onSurfaceVariant,
                icon = Icons.Outlined.DeviceThermostat,
                iconTint = colorScheme.primary,
                modifier = Modifier
                    .weight(1f)
                    .testTag("esp_card_temp"),
            )
            EspSensorCard(
                label = stringResource(R.string.live_sensor_humidity),
                value = humVal,
                subtitle = station.humiditySubLabel,
                subtitleColor = colorScheme.onSurfaceVariant,
                icon = Icons.Outlined.WaterDrop,
                iconTint = colorScheme.secondary,
                modifier = Modifier
                    .weight(1f)
                    .testTag("esp_card_humidity"),
            )
            EspSensorCard(
                label = stringResource(R.string.live_sensor_pressure),
                value = pressVal,
                subtitle = station.pressureSubLabel,
                subtitleColor = colorScheme.primary,
                icon = Icons.Outlined.Speed,
                iconTint = colorScheme.error,
                modifier = Modifier
                    .weight(1f)
                    .testTag("esp_card_pressure"),
            )
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            EspSensorCard(
                label = stringResource(R.string.live_sensor_temp),
                value = tempVal,
                subtitle = tempSub,
                subtitleColor = colorScheme.onSurfaceVariant,
                icon = Icons.Outlined.DeviceThermostat,
                iconTint = colorScheme.primary,
                modifier = Modifier.testTag("esp_card_temp"),
            )
            EspSensorCard(
                label = stringResource(R.string.live_sensor_humidity),
                value = humVal,
                subtitle = station.humiditySubLabel,
                subtitleColor = colorScheme.onSurfaceVariant,
                icon = Icons.Outlined.WaterDrop,
                iconTint = colorScheme.secondary,
                modifier = Modifier.testTag("esp_card_humidity"),
            )
            EspSensorCard(
                label = stringResource(R.string.live_sensor_pressure),
                value = pressVal,
                subtitle = station.pressureSubLabel,
                subtitleColor = colorScheme.primary,
                icon = Icons.Outlined.Speed,
                iconTint = colorScheme.error,
                modifier = Modifier.testTag("esp_card_pressure"),
            )
        }
    }
}

@Composable
private fun EspSensorCard(
    label: String,
    value: String,
    subtitle: String,
    subtitleColor: Color,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = colorScheme.onSurfaceVariant,
                )
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp),
                )
            }
            Text(
                text = value,
                style = MeghAlertTextStyles.monoLarge.copy(
                    fontSize = MaterialTheme.typography.displayLarge.fontSize,
                    lineHeight = MaterialTheme.typography.displayLarge.lineHeight,
                ),
                color = colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = subtitleColor,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LocationRiskSection(
    zones: List<LocationRiskZone>,
    activeFilter: RiskFilter,
    isWideLayout: Boolean,
    onSelectFilter: (RiskFilter) -> Unit,
    onZoneClick: (String) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme

    OutlinedSectionCard(modifier = Modifier.testTag("location_risk_section")) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.risk_section_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.risk_section_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(colorScheme.surfaceContainerLow)
                    .border(1.dp, colorScheme.outlineVariant, RoundedCornerShape(6.dp))
                    .padding(4.dp),
            ) {
                FilterSegmentPill(
                    label = stringResource(R.string.filter_all),
                    selected = activeFilter == RiskFilter.ALL,
                    onClick = { onSelectFilter(RiskFilter.ALL) },
                    modifier = Modifier.testTag("risk_filter_all"),
                )
                FilterSegmentPill(
                    label = stringResource(R.string.badge_high_risk),
                    selected = activeFilter == RiskFilter.HIGH,
                    onClick = { onSelectFilter(RiskFilter.HIGH) },
                    modifier = Modifier.testTag("risk_filter_high"),
                )
                FilterSegmentPill(
                    label = stringResource(R.string.badge_watch),
                    selected = activeFilter == RiskFilter.WATCH,
                    onClick = { onSelectFilter(RiskFilter.WATCH) },
                    modifier = Modifier.testTag("risk_filter_watch"),
                )
                FilterSegmentPill(
                    label = stringResource(R.string.badge_clear),
                    selected = activeFilter == RiskFilter.CLEAR,
                    onClick = { onSelectFilter(RiskFilter.CLEAR) },
                    modifier = Modifier.testTag("risk_filter_clear"),
                )
            }
        }

        if (isWideLayout) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                zones.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        pair.forEach { zone ->
                            LocationRiskTile(
                                zone = zone,
                                onClick = { onZoneClick(zone.mapPinId) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                zones.forEach { zone ->
                    LocationRiskTile(
                        zone = zone,
                        onClick = { onZoneClick(zone.mapPinId) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun LocationRiskTile(
    zone: LocationRiskZone,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val extended = MeghAlertThemeTokens.extendedColors
    val borderColor = when (zone.riskLevel) {
        RiskLevel.HIGH_RISK -> colorScheme.error
        RiskLevel.WATCH -> extended.warning
        RiskLevel.CLEAR -> colorScheme.outlineVariant
    }
    val statusColor = when (zone.riskLevel) {
        RiskLevel.HIGH_RISK -> colorScheme.error
        RiskLevel.WATCH -> colorScheme.primary
        RiskLevel.CLEAR -> colorScheme.secondary
    }

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .testTag("location_card_${zone.id}"),
        shape = RoundedCornerShape(6.dp),
        color = colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                ) {
                    Text(
                        text = zone.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onSurface,
                    )
                    Text(
                        text = zone.condition,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
                RiskBadgePill(riskLevel = zone.riskLevel)
            }
            Text(
                text = zone.statusLine,
                style = MeghAlertTextStyles.monoMedium,
                color = statusColor,
            )
        }
    }
}

@Composable
private fun PressureTrendSixHourCard(
    station: TalukStation,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val lineColor = colorScheme.primary
    val thresholdColor = colorScheme.error
    val thresholdDash = remember { PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f) }

    val targetPts = station.trendPointsNormalizedY
    val animPts = targetPts.mapIndexed { index, target ->
        animateFloatAsState(
            targetValue = target,
            animationSpec = spring(
                dampingRatio = 0.82f,
                stiffness = Spring.StiffnessMediumLow,
            ),
            label = "trend_pt_$index",
        ).value
    }

    OutlinedSectionCard(modifier = modifier.testTag("pressure_trend_card")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.live_section_trend),
                style = MaterialTheme.typography.titleLarge,
                color = colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.live_threshold_note),
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant,
            )
        }

        Surface(
            shape = RoundedCornerShape(6.dp),
            color = colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp),
                ) {
                    val w = size.width
                    val h = size.height
                    if (animPts.size < 2 || w <= 0f || h <= 0f) return@Canvas

                    val sy = h / 110f
                    val thresholdY = 70f * sy
                    drawLine(
                        color = thresholdColor,
                        start = Offset(0f, thresholdY),
                        end = Offset(w, thresholdY),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = thresholdDash,
                    )

                    val padX = 12.dp.toPx()
                    val stepX = (w - padX * 2f) / (animPts.size - 1)
                    val offsets = animPts.mapIndexed { index, svgY ->
                        Offset(padX + index * stepX, svgY * sy)
                    }

                    val path = Path().apply {
                        moveTo(offsets.first().x, offsets.first().y)
                        offsets.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    drawPath(
                        path = path,
                        color = lineColor,
                        style = Stroke(
                            width = 3.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )
                    drawCircle(
                        color = thresholdColor,
                        radius = 5.dp.toPx(),
                        center = offsets.last(),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.trend_6h_ago),
                        style = MeghAlertTextStyles.monoLabelSmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(R.string.trend_3h_ago),
                        style = MeghAlertTextStyles.monoLabelSmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(R.string.trend_now),
                        style = MeghAlertTextStyles.monoLabelSmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun BilingualFarmerSafetyCard(
    language: SafetyLanguage,
    onSelectLanguage: (SafetyLanguage) -> Unit,
    onOpenSafety: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val tips = if (language == SafetyLanguage.EN) {
        listOf(
            Triple(Icons.Rounded.CheckCircle, colorScheme.secondary, stringResource(R.string.live_safety_en_1)),
            Triple(Icons.Rounded.CheckCircle, colorScheme.secondary, stringResource(R.string.live_safety_en_2)),
            Triple(Icons.Rounded.Cancel, colorScheme.error, stringResource(R.string.live_safety_en_3)),
        )
    } else {
        listOf(
            Triple(Icons.Rounded.CheckCircle, colorScheme.secondary, stringResource(R.string.live_safety_kn_1)),
            Triple(Icons.Rounded.CheckCircle, colorScheme.secondary, stringResource(R.string.live_safety_kn_2)),
            Triple(Icons.Rounded.Cancel, colorScheme.error, stringResource(R.string.live_safety_kn_3)),
        )
    }

    OutlinedSectionCard(modifier = modifier.testTag("live_farmer_safety_card")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.live_safety_title),
                style = MaterialTheme.typography.titleLarge,
                color = colorScheme.onSurface,
            )

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .border(1.dp, colorScheme.outlineVariant, RoundedCornerShape(6.dp)),
            ) {
                Box(
                    modifier = Modifier
                        .heightIn(min = 36.dp)
                        .background(
                            if (language == SafetyLanguage.EN) {
                                colorScheme.primary
                            } else {
                                colorScheme.surfaceContainerLowest
                            },
                        )
                        .clickable(role = Role.Button, onClick = { onSelectLanguage(SafetyLanguage.EN) })
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("lang_en_btn"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.lang_en),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (language == SafetyLanguage.EN) {
                            colorScheme.onPrimary
                        } else {
                            colorScheme.onSurface
                        },
                    )
                }
                Box(
                    modifier = Modifier
                        .heightIn(min = 36.dp)
                        .background(
                            if (language == SafetyLanguage.KN) {
                                colorScheme.primary
                            } else {
                                colorScheme.surfaceContainerLowest
                            },
                        )
                        .clickable(role = Role.Button, onClick = { onSelectLanguage(SafetyLanguage.KN) })
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("lang_kn_btn"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.lang_kn),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (language == SafetyLanguage.KN) {
                            colorScheme.onPrimary
                        } else {
                            colorScheme.onSurface
                        },
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            tips.forEach { (icon, tint, text) ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp),
                    )
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        OutlinedButton(
            onClick = onOpenSafety,
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(1.dp, colorScheme.outlineVariant),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = colorScheme.surfaceContainerLow,
                contentColor = colorScheme.primary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("live_open_safety_guide_btn"),
        ) {
            Text(
                text = stringResource(R.string.btn_open_safety_guide),
                style = MaterialTheme.typography.labelLarge,
            )
            Spacer(modifier = Modifier.size(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MonitoringAlertHistoryCard(
    items: List<AlertHistoryItem>,
    activeFilter: HistoryFilter,
    onSelectFilter: (HistoryFilter) -> Unit,
    onHistoryItemClick: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme

    OutlinedSectionCard(modifier = Modifier.testTag("live_alert_history_card")) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.section_alert_history),
                    style = MaterialTheme.typography.titleLarge,
                    color = colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.live_history_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(colorScheme.surfaceContainerLow)
                    .border(1.dp, colorScheme.outlineVariant, RoundedCornerShape(6.dp))
                    .padding(4.dp),
            ) {
                FilterSegmentPill(
                    label = stringResource(R.string.filter_all),
                    selected = activeFilter == HistoryFilter.ALL,
                    onClick = { onSelectFilter(HistoryFilter.ALL) },
                    modifier = Modifier.testTag("history_filter_all"),
                )
                FilterSegmentPill(
                    label = stringResource(R.string.badge_high_risk),
                    selected = activeFilter == HistoryFilter.HIGH,
                    onClick = { onSelectFilter(HistoryFilter.HIGH) },
                    modifier = Modifier.testTag("history_filter_high"),
                )
                FilterSegmentPill(
                    label = stringResource(R.string.badge_watch),
                    selected = activeFilter == HistoryFilter.WATCH,
                    onClick = { onSelectFilter(HistoryFilter.WATCH) },
                    modifier = Modifier.testTag("history_filter_watch"),
                )
            }
        }

        Column {
            items.forEachIndexed { index, item ->
                if (index > 0) {
                    HorizontalDivider(thickness = 1.dp, color = colorScheme.outlineVariant)
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onHistoryItemClick)
                        .padding(vertical = 12.dp)
                        .testTag("live_history_row_${item.id}"),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = if (item.riskLevel == RiskLevel.HIGH_RISK) {
                                Icons.Rounded.Bolt
                            } else {
                                Icons.Rounded.Warning
                            },
                            contentDescription = null,
                            tint = if (item.riskLevel == RiskLevel.HIGH_RISK) {
                                colorScheme.error
                            } else {
                                colorScheme.primary
                            },
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(18.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = colorScheme.onSurface,
                            )
                            Text(
                                text = item.detail,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = item.timestampShort,
                            style = MeghAlertTextStyles.monoMedium,
                            color = colorScheme.onSurfaceVariant,
                        )
                        HistoryStatusPill(status = item.status)
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterSegmentPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val bgColor by animateColorAsState(
        targetValue = if (selected) colorScheme.primary else Color.Transparent,
        animationSpec = tween(durationMillis = 150),
        label = "filter_bg",
    )
    val fgColor by animateColorAsState(
        targetValue = if (selected) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
        animationSpec = tween(durationMillis = 150),
        label = "filter_fg",
    )
    Box(
        modifier = modifier
            .heightIn(min = 36.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(bgColor)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fgColor,
            maxLines = 1,
        )
    }
}
