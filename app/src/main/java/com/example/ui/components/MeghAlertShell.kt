package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.OfflinePin
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AlertHistoryStatus
import com.example.model.MeghAlertTab
import com.example.model.RiskLevel
import com.example.ui.theme.MeghAlertTextStyles
import com.example.ui.theme.MeghAlertThemeTokens

@Composable
fun MeghAlertTopBar(
    selectedTab: MeghAlertTab,
    overallRisk: RiskLevel,
    isRefreshing: Boolean,
    onRefreshClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val extended = MeghAlertThemeTokens.extendedColors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colorScheme.surface)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Thunderstorm,
                        contentDescription = stringResource(R.string.cd_brand_icon),
                        tint = colorScheme.onPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MeghAlertTextStyles.brandTitle,
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (selectedTab == MeghAlertTab.LIVE) {
                            stringResource(R.string.live_header_subtitle)
                        } else {
                            stringResource(R.string.region_subtitle)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (selectedTab == MeghAlertTab.SAFETY) {
                    StatusPill(
                        text = stringResource(R.string.badge_offline_ready),
                        containerColor = extended.successContainer,
                        contentColor = extended.onSuccessContainer,
                        leadingIcon = Icons.Outlined.OfflinePin,
                        modifier = Modifier.testTag("header_offline_ready_badge"),
                    )
                } else {
                    RiskBadgePill(
                        riskLevel = overallRisk,
                        showBoltIcon = overallRisk == RiskLevel.HIGH_RISK,
                        modifier = Modifier.testTag("header_risk_badge"),
                    )

                    val refreshDesc = stringResource(R.string.cd_refresh_alerts)
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(
                                role = Role.Button,
                                onClick = onRefreshClick,
                            )
                            .semantics { contentDescription = refreshDesc }
                            .testTag("refresh_alerts_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(colorScheme.surfaceContainerLowest)
                                .border(
                                    width = 1.dp,
                                    color = colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(6.dp),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            SpinningRefreshIcon(
                                isRefreshing = isRefreshing,
                                tint = colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
        HorizontalDivider(
            thickness = 1.dp,
            color = colorScheme.outlineVariant,
        )
    }
}

@Composable
private fun SpinningRefreshIcon(
    isRefreshing: Boolean,
    tint: Color,
) {
    if (isRefreshing) {
        val infiniteTransition = rememberInfiniteTransition(label = "refresh_spin")
        val spinDegrees by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "refresh_angle",
        )
        Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .size(18.dp)
                .graphicsLayer { rotationZ = spinDegrees },
        )
    } else {
        Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
fun MeghAlertBottomBar(
    selectedTab: MeghAlertTab,
    onSelectTab: (MeghAlertTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colorScheme.surfaceContainerLowest),
    ) {
        HorizontalDivider(
            thickness = 1.dp,
            color = colorScheme.outlineVariant,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BottomNavTabItem(
                label = stringResource(R.string.nav_live),
                selected = selectedTab == MeghAlertTab.LIVE,
                selectedIcon = Icons.Rounded.Sensors,
                unselectedIcon = Icons.Outlined.Sensors,
                onClick = { onSelectTab(MeghAlertTab.LIVE) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("nav_tab_live"),
            )
            BottomNavTabItem(
                label = stringResource(R.string.nav_alerts),
                selected = selectedTab == MeghAlertTab.ALERTS,
                selectedIcon = Icons.Rounded.Warning,
                unselectedIcon = Icons.Outlined.WarningAmber,
                onClick = { onSelectTab(MeghAlertTab.ALERTS) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("nav_tab_alerts"),
            )
            BottomNavTabItem(
                label = stringResource(R.string.nav_safety),
                selected = selectedTab == MeghAlertTab.SAFETY,
                selectedIcon = Icons.Rounded.Shield,
                unselectedIcon = Icons.Outlined.Shield,
                onClick = { onSelectTab(MeghAlertTab.SAFETY) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("nav_tab_safety"),
            )
        }
    }
}

@Composable
private fun BottomNavTabItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val contentColor by animateColorAsState(
        targetValue = if (selected) colorScheme.primary else colorScheme.onSurfaceVariant,
        animationSpec = tween(durationMillis = 160),
        label = "nav_tab_color",
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "nav_tab_scale",
    )
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier
                .size(20.dp)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                },
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1,
        )
    }
}

@Composable
fun MeghAlertNavigationRail(
    selectedTab: MeghAlertTab,
    onSelectTab: (MeghAlertTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    NavigationRail(
        modifier = modifier,
        containerColor = colorScheme.surfaceContainerLowest,
    ) {
        val itemColors = NavigationRailItemDefaults.colors(
            selectedIconColor = colorScheme.primary,
            selectedTextColor = colorScheme.primary,
            indicatorColor = colorScheme.surfaceVariant,
            unselectedIconColor = colorScheme.onSurfaceVariant,
            unselectedTextColor = colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))
        NavigationRailItem(
            selected = selectedTab == MeghAlertTab.LIVE,
            onClick = { onSelectTab(MeghAlertTab.LIVE) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == MeghAlertTab.LIVE) Icons.Rounded.Sensors else Icons.Outlined.Sensors,
                    contentDescription = stringResource(R.string.nav_live),
                )
            },
            label = { Text(stringResource(R.string.nav_live)) },
            colors = itemColors,
            modifier = Modifier.testTag("rail_tab_live"),
        )
        NavigationRailItem(
            selected = selectedTab == MeghAlertTab.ALERTS,
            onClick = { onSelectTab(MeghAlertTab.ALERTS) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == MeghAlertTab.ALERTS) Icons.Rounded.Warning else Icons.Outlined.WarningAmber,
                    contentDescription = stringResource(R.string.nav_alerts),
                )
            },
            label = { Text(stringResource(R.string.nav_alerts)) },
            colors = itemColors,
            modifier = Modifier.testTag("rail_tab_alerts"),
        )
        NavigationRailItem(
            selected = selectedTab == MeghAlertTab.SAFETY,
            onClick = { onSelectTab(MeghAlertTab.SAFETY) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == MeghAlertTab.SAFETY) Icons.Rounded.Shield else Icons.Outlined.Shield,
                    contentDescription = stringResource(R.string.nav_safety),
                )
            },
            label = { Text(stringResource(R.string.nav_safety)) },
            colors = itemColors,
            modifier = Modifier.testTag("rail_tab_safety"),
        )
    }
}

@Composable
fun OutlinedSectionCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}

@Composable
fun RiskBadgePill(
    riskLevel: RiskLevel,
    showBoltIcon: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val extended = MeghAlertThemeTokens.extendedColors
    val (bgColor, fgColor, labelText) = when (riskLevel) {
        RiskLevel.HIGH_RISK -> Triple(
            colorScheme.errorContainer,
            colorScheme.onErrorContainer,
            stringResource(R.string.badge_high_risk),
        )
        RiskLevel.WATCH -> Triple(
            extended.warningContainer,
            extended.onWarningContainer,
            stringResource(R.string.badge_watch),
        )
        RiskLevel.CLEAR -> Triple(
            extended.successContainer,
            extended.onSuccessContainer,
            stringResource(R.string.badge_clear),
        )
    }
    StatusPill(
        text = labelText,
        containerColor = bgColor,
        contentColor = fgColor,
        leadingIcon = if (showBoltIcon) Icons.Rounded.Bolt else null,
        modifier = modifier,
    )
}

@Composable
fun HistoryStatusPill(
    status: AlertHistoryStatus,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val extended = MeghAlertThemeTokens.extendedColors
    when (status) {
        AlertHistoryStatus.ACTIVE -> StatusPill(
            text = stringResource(R.string.badge_active),
            containerColor = colorScheme.errorContainer,
            contentColor = colorScheme.onErrorContainer,
            modifier = modifier,
        )
        AlertHistoryStatus.RESOLVED -> StatusPill(
            text = stringResource(R.string.badge_resolved),
            containerColor = extended.successContainer,
            contentColor = extended.onSuccessContainer,
            modifier = modifier,
        )
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    leadingIcon: ImageVector? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(containerColor)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(14.dp),
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1,
        )
    }
}
