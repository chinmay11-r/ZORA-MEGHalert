package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AlertHistoryItem
import com.example.model.MeghAlertUiState
import com.example.model.NowcastWindow
import com.example.model.RiskLevel
import com.example.model.TalukStation
import com.example.ui.components.HistoryStatusPill
import com.example.ui.components.OutlinedSectionCard
import com.example.ui.components.RiskBadgePill
import com.example.ui.theme.MeghAlertTextStyles
import com.example.ui.theme.MeghAlertThemeTokens
import java.util.Locale

@Composable
fun StormAlertScreen(
    uiState: MeghAlertUiState,
    onAcknowledgeClick: () -> Unit,
    onSafetyStepsClick: () -> Unit,
    onTalukClick: (String) -> Unit,
    onBackToLive: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBackToLive)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "hero_warning") {
            CriticalStormWarningHero(
                isAcknowledged = uiState.isAlertAcknowledged,
                isBuzzerActive = uiState.isBuzzerActive,
                onAcknowledgeClick = onAcknowledgeClick,
                onSafetyStepsClick = onSafetyStepsClick,
            )
        }

        item(key = "nowcast_timeline") {
            NowcastTimelineCard(windows = uiState.nowcastWindows)
        }

        item(key = "affected_taluks") {
            AffectedTaluksCard(
                stations = uiState.stations,
                onTalukClick = onTalukClick,
            )
        }

        item(key = "alert_history") {
            AlertHistoryCard(history = uiState.alertHistory)
        }

        item(key = "bottom_spacer") {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun CriticalStormWarningHero(
    isAcknowledged: Boolean,
    isBuzzerActive: Boolean,
    onAcknowledgeClick: () -> Unit,
    onSafetyStepsClick: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("storm_warning_hero"),
        shape = RoundedCornerShape(8.dp),
        color = colorScheme.errorContainer,
        border = BorderStroke(1.dp, colorScheme.error),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = stringResource(R.string.cd_lightning_warning),
                    tint = colorScheme.onErrorContainer,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(28.dp),
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.alert_eyebrow),
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onErrorContainer,
                    )
                    Text(
                        text = stringResource(R.string.alert_headline),
                        style = MaterialTheme.typography.displayLarge,
                        color = colorScheme.onErrorContainer,
                    )
                }
            }

            Text(
                text = stringResource(R.string.alert_body),
                style = MaterialTheme.typography.bodyLarge,
                color = colorScheme.onErrorContainer,
            )

            HorizontalDivider(
                thickness = 1.dp,
                color = colorScheme.error,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.alert_estimated_arrival),
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onErrorContainer,
                    )
                    Text(
                        text = stringResource(R.string.alert_eta_value),
                        style = MeghAlertTextStyles.monoLarge,
                        color = colorScheme.onErrorContainer,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.alert_local_buzzer),
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onErrorContainer,
                    )
                    AnimatedContent(
                        targetState = isBuzzerActive,
                        label = "buzzer_status_transition",
                    ) { active ->
                        Text(
                            text = if (active) {
                                stringResource(R.string.buzzer_active)
                            } else {
                                stringResource(R.string.buzzer_muted)
                            },
                            style = MeghAlertTextStyles.monoLarge,
                            color = colorScheme.onErrorContainer,
                            modifier = Modifier.testTag("siren_status_text"),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onAcknowledgeClick()
                    },
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.error,
                        contentColor = colorScheme.onError,
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("acknowledge_alert_button"),
                ) {
                    Text(
                        text = if (isAcknowledged) {
                            stringResource(R.string.btn_alert_acknowledged)
                        } else {
                            stringResource(R.string.btn_acknowledge_alert)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                OutlinedButton(
                    onClick = onSafetyStepsClick,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, colorScheme.error),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colorScheme.surfaceContainerLowest,
                        contentColor = colorScheme.onSurface,
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("safety_steps_button"),
                ) {
                    Text(
                        text = stringResource(R.string.btn_safety_steps),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun NowcastTimelineCard(windows: List<NowcastWindow>) {
    val colorScheme = MaterialTheme.colorScheme
    val extended = MeghAlertThemeTokens.extendedColors

    OutlinedSectionCard(modifier = Modifier.testTag("nowcast_timeline_card")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.section_nowcast_timeline),
                style = MaterialTheme.typography.titleLarge,
                color = colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.label_radar_pressure),
                style = MeghAlertTextStyles.monoLabelSmall,
                color = colorScheme.onSurfaceVariant,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            windows.forEach { window ->
                val (rowBg, rowFg) = when (window.severity) {
                    RiskLevel.HIGH_RISK -> colorScheme.errorContainer to colorScheme.onErrorContainer
                    RiskLevel.WATCH -> extended.warningContainer to extended.onWarningContainer
                    RiskLevel.CLEAR -> colorScheme.surfaceContainerLow to colorScheme.onSurface
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(rowBg)
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = window.timeLabel,
                        style = MeghAlertTextStyles.monoMedium,
                        color = rowFg,
                        maxLines = 1,
                    )
                    Text(
                        text = window.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = rowFg,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${window.probabilityPercent}%",
                        style = MeghAlertTextStyles.tabularLabelSmall,
                        color = rowFg,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun AffectedTaluksCard(
    stations: List<TalukStation>,
    onTalukClick: (String) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme

    OutlinedSectionCard(modifier = Modifier.testTag("affected_taluks_card")) {
        Text(
            text = stringResource(R.string.section_affected_taluks),
            style = MaterialTheme.typography.titleLarge,
            color = colorScheme.onSurface,
        )

        Column {
            stations.forEachIndexed { index, station ->
                if (index > 0) {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = colorScheme.outlineVariant,
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clickable { onTalukClick(station.id) }
                        .padding(vertical = 8.dp)
                        .testTag("taluk_row_${station.id}"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                    ) {
                        Text(
                            text = station.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = colorScheme.onSurface,
                        )
                        Text(
                            text = String.format(
                                Locale.US,
                                "%s · %.1f hPa",
                                station.stationCode,
                                station.pressureHpa,
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorScheme.onSurfaceVariant,
                        )
                    }
                    RiskBadgePill(riskLevel = station.riskLevel)
                }
            }
        }
    }
}

@Composable
private fun AlertHistoryCard(history: List<AlertHistoryItem>) {
    val colorScheme = MaterialTheme.colorScheme

    OutlinedSectionCard(modifier = Modifier.testTag("alert_history_card")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.section_alert_history),
                style = MaterialTheme.typography.titleLarge,
                color = colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.label_last_48_hrs),
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant,
            )
        }

        Column {
            history.forEachIndexed { index, item ->
                if (index > 0) {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = colorScheme.outlineVariant,
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .testTag("history_row_${item.id}"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = colorScheme.onSurface,
                        )
                        Text(
                            text = item.timestampMeta,
                            style = MeghAlertTextStyles.monoLabelSmall,
                            color = colorScheme.onSurfaceVariant,
                        )
                    }
                    HistoryStatusPill(status = item.status)
                }
            }
        }
    }
}
