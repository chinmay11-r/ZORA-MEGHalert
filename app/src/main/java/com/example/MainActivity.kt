package com.example

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.MeghAlertTab
import com.example.ui.components.MeghAlertBottomBar
import com.example.ui.components.MeghAlertNavigationRail
import com.example.ui.components.MeghAlertTopBar
import com.example.ui.screens.LiveDashboardScreen
import com.example.ui.screens.SafetyTipsScreen
import com.example.ui.screens.StormAlertScreen
import com.example.ui.theme.MeghAlertTheme
import com.example.viewmodel.MeghAlertViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableHighRefreshRate()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                scrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.light(
                scrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT,
            ),
        )
        setContent {
            MeghAlertTheme(darkTheme = false) {
                MeghAlertApp()
            }
        }
    }

    private fun enableHighRefreshRate() {
        val currentDisplay = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            display
        } else {
            @Suppress("DEPRECATION")
            windowManager.defaultDisplay
        } ?: return

        val activeMode = currentDisplay.mode
        val highestRateMode = currentDisplay.supportedModes
            .filter {
                it.physicalWidth == activeMode.physicalWidth &&
                    it.physicalHeight == activeMode.physicalHeight
            }
            .maxByOrNull { it.refreshRate }

        if (highestRateMode != null && highestRateMode.refreshRate > activeMode.refreshRate) {
            val params = window.attributes
            params.preferredDisplayModeId = highestRateMode.modeId
            params.preferredRefreshRate = highestRateMode.refreshRate
            window.attributes = params
        } else if (highestRateMode != null) {
            val params = window.attributes
            params.preferredRefreshRate = highestRateMode.refreshRate
            window.attributes = params
        }
    }
}

@Composable
fun MeghAlertApp(
    viewModel: MeghAlertViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colorScheme = MaterialTheme.colorScheme

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.surface),
    ) {
        val useNavigationRail = maxWidth >= 700.dp

        if (useNavigationRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                MeghAlertNavigationRail(
                    selectedTab = uiState.selectedTab,
                    onSelectTab = viewModel::selectTab,
                )
                VerticalDivider(
                    thickness = 1.dp,
                    color = colorScheme.outlineVariant,
                    modifier = Modifier.fillMaxHeight(),
                )
                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = colorScheme.surface,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    topBar = {
                        MeghAlertTopBar(
                            selectedTab = uiState.selectedTab,
                            overallRisk = uiState.overallRisk,
                            isRefreshing = uiState.isRefreshing,
                            onRefreshClick = viewModel::refreshAlerts,
                        )
                    },
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        MeghAlertScreenContent(
                            viewModel = viewModel,
                            modifier = Modifier.widthIn(
                                max = if (uiState.selectedTab == MeghAlertTab.LIVE) 960.dp else 600.dp,
                            ),
                        )
                    }
                }
            }
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = colorScheme.surface,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    MeghAlertTopBar(
                        selectedTab = uiState.selectedTab,
                        overallRisk = uiState.overallRisk,
                        isRefreshing = uiState.isRefreshing,
                        onRefreshClick = viewModel::refreshAlerts,
                    )
                },
                bottomBar = {
                    MeghAlertBottomBar(
                        selectedTab = uiState.selectedTab,
                        onSelectTab = viewModel::selectTab,
                    )
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    MeghAlertScreenContent(
                        viewModel = viewModel,
                        modifier = Modifier.widthIn(max = 600.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MeghAlertScreenContent(
    viewModel: MeghAlertViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = uiState.selectedTab,
        transitionSpec = {
            (fadeIn(animationSpec = tween(180, easing = FastOutSlowInEasing)) +
                scaleIn(
                    initialScale = 0.985f,
                    animationSpec = tween(180, easing = FastOutSlowInEasing),
                ))
                .togetherWith(
                    fadeOut(animationSpec = tween(120, easing = FastOutSlowInEasing)),
                )
        },
        label = "tab_transition",
        modifier = modifier.fillMaxSize(),
    ) { tab ->
        when (tab) {
            MeghAlertTab.ALERTS -> StormAlertScreen(
                uiState = uiState,
                onAcknowledgeClick = viewModel::acknowledgeAlert,
                onSafetyStepsClick = { viewModel.selectTab(MeghAlertTab.SAFETY) },
                onTalukClick = viewModel::openStationInLive,
                onBackToLive = { viewModel.selectTab(MeghAlertTab.LIVE) },
            )
            MeghAlertTab.LIVE -> LiveDashboardScreen(
                uiState = uiState,
                onSelectStation = viewModel::selectStation,
                onToggleBuzzer = viewModel::toggleBuzzer,
                onToggleLightningLayer = viewModel::toggleLightningLayer,
                onToggleStormCellLayer = viewModel::toggleStormCellLayer,
                onToggleWindLayer = viewModel::toggleWindLayer,
                onSelectMapTimeStep = viewModel::selectMapTimeStep,
                onSelectMapPin = viewModel::selectMapPin,
                onSelectLocationRiskFilter = viewModel::selectLocationRiskFilter,
                onSelectHistoryFilter = viewModel::selectHistoryFilter,
                onSelectSafetyLanguage = viewModel::selectSafetyLanguage,
                onOpenAlerts = { viewModel.selectTab(MeghAlertTab.ALERTS) },
                onOpenSafety = { viewModel.selectTab(MeghAlertTab.SAFETY) },
                onRetryWeatherSync = viewModel::refreshAlerts,
            )
            MeghAlertTab.SAFETY -> SafetyTipsScreen(
                onBackToAlerts = { viewModel.selectTab(MeghAlertTab.LIVE) },
            )
        }
    }
}
