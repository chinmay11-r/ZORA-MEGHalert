package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.remember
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.MapState
import com.example.model.MapStationPin
import com.example.model.RiskLevel
import com.example.ui.theme.ManropeFontFamily
import com.example.ui.theme.MeghAlertTextStyles
import com.example.ui.theme.MeghAlertThemeTokens
import kotlin.math.roundToInt

private const val MAP_W = 640f
private const val MAP_H = 300f

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WeatherLightningMapCard(
    mapState: MapState,
    pins: List<MapStationPin>,
    selectedPin: MapStationPin,
    lastUpdatedTime: String,
    isWideLayout: Boolean,
    onToggleLightning: () -> Unit,
    onToggleStormCell: () -> Unit,
    onToggleWind: () -> Unit,
    onSelectTimeStep: (Int) -> Unit,
    onSelectPin: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val extended = MeghAlertThemeTokens.extendedColors

    OutlinedSectionCard(modifier = modifier.testTag("weather_lightning_map_card")) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.map_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.map_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Weather layers toggle group
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(colorScheme.surfaceContainerLow)
                        .border(1.dp, colorScheme.outlineVariant, RoundedCornerShape(6.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    MapToggleChip(
                        label = stringResource(R.string.map_layer_lightning),
                        selected = mapState.showLightning,
                        selectedBg = colorScheme.primary,
                        selectedFg = colorScheme.onPrimary,
                        onClick = onToggleLightning,
                        modifier = Modifier.testTag("map_layer_lightning_btn"),
                    )
                    MapToggleChip(
                        label = stringResource(R.string.map_layer_storm),
                        selected = mapState.showStormCell,
                        selectedBg = colorScheme.primary,
                        selectedFg = colorScheme.onPrimary,
                        onClick = onToggleStormCell,
                        modifier = Modifier.testTag("map_layer_storm_btn"),
                    )
                    MapToggleChip(
                        label = stringResource(R.string.map_layer_wind),
                        selected = mapState.showWind,
                        selectedBg = colorScheme.primary,
                        selectedFg = colorScheme.onPrimary,
                        onClick = onToggleWind,
                        modifier = Modifier.testTag("map_layer_wind_btn"),
                    )
                }

                // Nowcast time steps group
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(colorScheme.surfaceContainerLow)
                        .border(1.dp, colorScheme.outlineVariant, RoundedCornerShape(6.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    MapToggleChip(
                        label = stringResource(R.string.map_step_now),
                        selected = mapState.timeStepIndex == 0,
                        selectedBg = colorScheme.secondary,
                        selectedFg = colorScheme.onSecondary,
                        onClick = { onSelectTimeStep(0) },
                        modifier = Modifier.testTag("map_step_now_btn"),
                    )
                    MapToggleChip(
                        label = stringResource(R.string.map_step_30m),
                        selected = mapState.timeStepIndex == 1,
                        selectedBg = colorScheme.secondary,
                        selectedFg = colorScheme.onSecondary,
                        onClick = { onSelectTimeStep(1) },
                        modifier = Modifier.testTag("map_step_30m_btn"),
                    )
                    MapToggleChip(
                        label = stringResource(R.string.map_step_60m),
                        selected = mapState.timeStepIndex == 2,
                        selectedBg = colorScheme.secondary,
                        selectedFg = colorScheme.onSecondary,
                        onClick = { onSelectTimeStep(2) },
                        modifier = Modifier.testTag("map_step_60m_btn"),
                    )
                }
            }

            if (isWideLayout) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    MapCanvasBox(
                        mapState = mapState,
                        pins = pins,
                        lastUpdatedTime = lastUpdatedTime,
                        onSelectPin = onSelectPin,
                        modifier = Modifier.weight(0.65f),
                    )
                    SelectedPinInspector(
                        pin = selectedPin,
                        modifier = Modifier.weight(0.35f),
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    MapCanvasBox(
                        mapState = mapState,
                        pins = pins,
                        lastUpdatedTime = lastUpdatedTime,
                        onSelectPin = onSelectPin,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    SelectedPinInspector(
                        pin = selectedPin,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun MapToggleChip(
    label: String,
    selected: Boolean,
    selectedBg: Color,
    selectedFg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val bgColor by animateColorAsState(
        targetValue = if (selected) selectedBg else Color.Transparent,
        animationSpec = tween(durationMillis = 150),
        label = "map_chip_bg",
    )
    val fgColor by animateColorAsState(
        targetValue = if (selected) selectedFg else colorScheme.onSurfaceVariant,
        animationSpec = tween(durationMillis = 150),
        label = "map_chip_fg",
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MapCanvasBox(
    mapState: MapState,
    pins: List<MapStationPin>,
    lastUpdatedTime: String,
    onSelectPin: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val extended = MeghAlertThemeTokens.extendedColors

    val targetOffsetX = when (mapState.timeStepIndex) {
        1 -> 65f
        2 -> 135f
        else -> 0f
    }
    val targetOffsetY = when (mapState.timeStepIndex) {
        1 -> 18f
        2 -> 28f
        else -> 0f
    }
    val stormShiftX by animateFloatAsState(
        targetValue = targetOffsetX,
        animationSpec = spring(
            dampingRatio = 0.82f,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "storm_shift_x",
    )
    val stormShiftY by animateFloatAsState(
        targetValue = targetOffsetY,
        animationSpec = spring(
            dampingRatio = 0.82f,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "storm_shift_y",
    )

    val riverDashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f) }
    val stormDashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f) }

    val gridColor = colorScheme.surfaceContainerHighest
    val regionFill = colorScheme.surface
    val regionStroke = colorScheme.outlineVariant
    val riverColor = colorScheme.secondaryContainer
    val outerStormFill = extended.warningContainer.copy(alpha = 0.65f)
    val outerStormStroke = colorScheme.primaryContainer
    val innerStormFill = colorScheme.errorContainer.copy(alpha = 0.78f)
    val innerStormStroke = colorScheme.error
    val windColor = colorScheme.secondary
    val boltErrorColor = colorScheme.error
    val boltPrimaryColor = colorScheme.primary

    val timeLabel = when (mapState.timeStepIndex) {
        1 -> stringResource(R.string.map_nowcast_30m)
        2 -> stringResource(R.string.map_nowcast_60m)
        else -> stringResource(R.string.map_nowcast_live, lastUpdatedTime)
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(MAP_W / MAP_H),
            ) {
                val widthPx = constraints.maxWidth.toFloat()
                val heightPx = constraints.maxHeight.toFloat()

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val sx = size.width / MAP_W
                    val sy = size.height / MAP_H
                    fun px(x: Float, y: Float) = Offset(x * sx, y * sy)

                    // Subtle coordinate grid
                    listOf(75f, 150f, 225f).forEach { y ->
                        drawLine(
                            color = gridColor,
                            start = px(0f, y),
                            end = px(MAP_W, y),
                            strokeWidth = 1.dp.toPx(),
                        )
                    }
                    listOf(160f, 320f, 480f).forEach { x ->
                        drawLine(
                            color = gridColor,
                            start = px(x, 0f),
                            end = px(x, MAP_H),
                            strokeWidth = 1.dp.toPx(),
                        )
                    }

                    // North Karnataka silhouette polygon
                    val regionPath = Path().apply {
                        moveTo(55f * sx, 190f * sy)
                        lineTo(95f * sx, 85f * sy)
                        lineTo(220f * sx, 45f * sy)
                        lineTo(395f * sx, 35f * sy)
                        lineTo(545f * sx, 80f * sy)
                        lineTo(585f * sx, 175f * sy)
                        lineTo(510f * sx, 255f * sy)
                        lineTo(340f * sx, 270f * sy)
                        lineTo(185f * sx, 250f * sy)
                        close()
                    }
                    drawPath(path = regionPath, color = regionFill)
                    drawPath(
                        path = regionPath,
                        color = regionStroke,
                        style = Stroke(width = 2.dp.toPx()),
                    )

                    // River paths (Krishna & Bhima)
                    val river1 = Path().apply {
                        moveTo(90f * sx, 210f * sy)
                        quadraticTo(240f * sx, 175f * sy, 370f * sx, 195f * sy)
                        quadraticTo(465f * sx, 208f * sy, 555f * sx, 155f * sy)
                    }
                    drawPath(
                        path = river1,
                        color = riverColor,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                    )

                    val river2 = Path().apply {
                        moveTo(180f * sx, 65f * sy)
                        quadraticTo(290f * sx, 105f * sy, 430f * sx, 90f * sy)
                        quadraticTo(495f * sx, 85f * sy, 560f * sx, 120f * sy)
                    }
                    drawPath(
                        path = river2,
                        color = riverColor,
                        style = Stroke(
                            width = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = riverDashEffect,
                        ),
                    )

                    // Storm Cell layer
                    if (mapState.showStormCell) {
                        val outerCx = (220f + stormShiftX) * sx
                        val outerCy = (115f + stormShiftY) * sy
                        val outerRx = 95f * sx
                        val outerRy = 58f * sy
                        drawOval(
                            color = outerStormFill,
                            topLeft = Offset(outerCx - outerRx, outerCy - outerRy),
                            size = Size(outerRx * 2f, outerRy * 2f),
                        )
                        drawOval(
                            color = outerStormStroke,
                            topLeft = Offset(outerCx - outerRx, outerCy - outerRy),
                            size = Size(outerRx * 2f, outerRy * 2f),
                            style = Stroke(
                                width = 1.5.dp.toPx(),
                                pathEffect = stormDashEffect,
                            ),
                        )

                        val innerCx = (205f + stormShiftX) * sx
                        val innerCy = (112f + stormShiftY) * sy
                        val innerRx = 52f * sx
                        val innerRy = 32f * sy
                        drawOval(
                            color = innerStormFill,
                            topLeft = Offset(innerCx - innerRx, innerCy - innerRy),
                            size = Size(innerRx * 2f, innerRy * 2f),
                        )
                        drawOval(
                            color = innerStormStroke,
                            topLeft = Offset(innerCx - innerRx, innerCy - innerRy),
                            size = Size(innerRx * 2f, innerRy * 2f),
                            style = Stroke(width = 1.5.dp.toPx()),
                        )
                    }

                    // Wind flow arrows layer
                    if (mapState.showWind) {
                        val arrows = listOf(
                            listOf(85f to 95f, 155f to 112f, 146f to 105f, 145f to 117f),
                            listOf(145f to 165f, 220f to 182f, 211f to 175f, 210f to 187f),
                            listOf(270f to 70f, 345f to 88f, 336f to 81f, 335f to 93f),
                            listOf(350f to 145f, 425f to 162f, 416f to 155f, 415f to 167f),
                        )
                        arrows.forEach { pts ->
                            val start = px(pts[0].first, pts[0].second)
                            val tip = px(pts[1].first, pts[1].second)
                            val wing1 = px(pts[2].first, pts[2].second)
                            val wing2 = px(pts[3].first, pts[3].second)
                            drawLine(
                                color = windColor,
                                start = start,
                                end = tip,
                                strokeWidth = 1.8.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                            drawLine(
                                color = windColor,
                                start = wing1,
                                end = tip,
                                strokeWidth = 1.8.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                            drawLine(
                                color = windColor,
                                start = wing2,
                                end = tip,
                                strokeWidth = 1.8.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                        }
                    }

                    // Lightning strike bolts layer
                    if (mapState.showLightning) {
                        fun drawBolt(pts: List<Pair<Float, Float>>, color: Color) {
                            val boltPath = Path().apply {
                                val first = pts.first()
                                moveTo((first.first + stormShiftX) * sx, (first.second + stormShiftY) * sy)
                                pts.drop(1).forEach { (bx, by) ->
                                    lineTo((bx + stormShiftX) * sx, (by + stormShiftY) * sy)
                                }
                                close()
                            }
                            drawPath(path = boltPath, color = color)
                        }

                        drawBolt(
                            listOf(185f to 95f, 177f to 111f, 184f to 111f, 179f to 124f, 193f to 107f, 186f to 107f),
                            boltErrorColor,
                        )
                        drawBolt(
                            listOf(222f to 108f, 214f to 124f, 221f to 124f, 216f to 137f, 230f to 120f, 223f to 120f),
                            boltErrorColor,
                        )
                        drawBolt(
                            listOf(155f to 128f, 148f to 142f, 154f to 142f, 150f to 153f, 162f to 138f, 156f to 138f),
                            boltPrimaryColor,
                        )
                    }
                }

                // Tappable & accessible station pins positioned at exact SVG coordinates
                pins.forEach { pin ->
                    val isSelected = pin.id == mapState.selectedPinId
                    val pinScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.18f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                        label = "pin_scale_${pin.id}",
                    )
                    val (ringFill, strokeColor) = when (pin.riskLevel) {
                        RiskLevel.HIGH_RISK -> colorScheme.errorContainer to colorScheme.error
                        RiskLevel.WATCH -> extended.warningContainer to extended.warning
                        RiskLevel.CLEAR -> extended.successContainer to extended.success
                    }
                    val pinX = (pin.x / MAP_W) * widthPx
                    val pinY = (pin.y / MAP_H) * heightPx

                    Row(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (pinX - 24.dp.toPx()).roundToInt(),
                                    y = (pinY - 24.dp.toPx()).roundToInt(),
                                )
                            }
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .clickable(
                                role = Role.Button,
                                onClick = { onSelectPin(pin.id) },
                            )
                            .semantics {
                                contentDescription = "${pin.fullName}, ${pin.riskLevel.name}"
                            }
                            .testTag("map_pin_${pin.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier.size(48.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .graphicsLayer {
                                        scaleX = pinScale
                                        scaleY = pinScale
                                    }
                                    .clip(CircleShape)
                                    .background(ringFill)
                                    .border(
                                        width = if (isSelected) 2.2.dp else 1.8.dp,
                                        color = strokeColor,
                                        shape = CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(strokeColor),
                                )
                            }
                        }
                        Text(
                            text = pin.label,
                            fontFamily = ManropeFontFamily,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = colorScheme.onSurface,
                            modifier = Modifier
                                .offset(x = (-6).dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(colorScheme.surface.copy(alpha = 0.85f))
                                .padding(horizontal = 4.dp, vertical = 1.dp),
                        )
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = colorScheme.outlineVariant)

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LegendDot(color = colorScheme.error, label = stringResource(R.string.badge_high_risk))
                    LegendDot(color = extended.warning, label = stringResource(R.string.badge_watch))
                    LegendDot(color = extended.success, label = stringResource(R.string.badge_clear))
                }
                Text(
                    text = timeLabel,
                    style = MeghAlertTextStyles.monoLabelSmall,
                    color = colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("map_nowcast_time_label"),
                )
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SelectedPinInspector(
    pin: MapStationPin,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val extended = MeghAlertThemeTokens.extendedColors
    val etaColor = when (pin.riskLevel) {
        RiskLevel.HIGH_RISK -> colorScheme.error
        RiskLevel.WATCH -> extended.warning
        RiskLevel.CLEAR -> extended.success
    }

    Surface(
        modifier = modifier.testTag("map_pin_inspector"),
        shape = RoundedCornerShape(6.dp),
        color = colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = pin.nodeLabel,
                        style = MeghAlertTextStyles.monoLabelSmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                    RiskBadgePill(riskLevel = pin.riskLevel)
                }
                Text(
                    text = pin.fullName,
                    style = MaterialTheme.typography.titleLarge,
                    color = colorScheme.onSurface,
                )
                Text(
                    text = pin.coordinates,
                    style = MeghAlertTextStyles.monoMedium,
                    color = colorScheme.onSurfaceVariant,
                )
            }

            Column {
                HorizontalDivider(thickness = 1.dp, color = colorScheme.outlineVariant)
                InspectorMetricRow(
                    label = stringResource(R.string.map_inspector_strike),
                    value = pin.nearestStrike,
                    valueColor = colorScheme.onSurface,
                )
                HorizontalDivider(thickness = 1.dp, color = colorScheme.outlineVariant)
                InspectorMetricRow(
                    label = stringResource(R.string.map_inspector_wind),
                    value = pin.windVector,
                    valueColor = colorScheme.onSurface,
                )
                HorizontalDivider(thickness = 1.dp, color = colorScheme.outlineVariant)
                InspectorMetricRow(
                    label = stringResource(R.string.map_inspector_eta),
                    value = pin.stormArrival,
                    valueColor = etaColor,
                )
                HorizontalDivider(thickness = 1.dp, color = colorScheme.outlineVariant)
            }

            Text(
                text = pin.advice,
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun InspectorMetricRow(
    label: String,
    value: String,
    valueColor: Color,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MeghAlertTextStyles.monoMedium,
            color = valueColor,
        )
    }
}
