package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.HistoryFilter
import com.example.model.MeghAlertTab
import com.example.model.MeghAlertUiState
import com.example.model.RiskFilter
import com.example.model.SafetyLanguage
import com.example.model.WeatherFeedStatus
import com.example.network.WeatherFetchResult
import com.example.network.WeatherRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MeghAlertViewModel(
    private val repository: WeatherRepository = WeatherRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(MeghAlertUiState())
    val uiState: StateFlow<MeghAlertUiState> = _uiState.asStateFlow()

    init {
        refreshAlerts()
        startLiveOpenWeatherPolling()
    }

    private fun startLiveOpenWeatherPolling() {
        viewModelScope.launch {
            while (true) {
                delay(60_000L)
                if (repository.isApiKeyConfigured()) {
                    fetchLiveWeatherInternal(showSpinner = false)
                }
            }
        }
    }

    private suspend fun fetchLiveWeatherInternal(showSpinner: Boolean) {
        if (showSpinner) {
            _uiState.update { it.copy(isRefreshing = true) }
        }
        val currentBuzzer = _uiState.value.isBuzzerActive
        val result = withContext(Dispatchers.IO) {
            repository.fetchLiveWeather(isBuzzerActive = currentBuzzer)
        }
        when (result) {
            is WeatherFetchResult.MissingApiKey -> {
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        feedStatus = WeatherFeedStatus.MissingApiKey,
                    )
                }
            }
            is WeatherFetchResult.Success -> {
                val snap = result.snapshot
                _uiState.update { state ->
                    state.copy(
                        isRefreshing = false,
                        feedStatus = WeatherFeedStatus.Live(snap.updatedAt),
                        lastUpdatedTime = snap.updatedAt,
                        stations = snap.stations,
                        mapPins = snap.mapPins,
                        locationRiskZones = snap.locationRiskZones,
                        nowcastWindows = snap.nowcastWindows,
                        alertHistory = snap.alertHistory,
                    )
                }
            }
            is WeatherFetchResult.Failure -> {
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        feedStatus = WeatherFeedStatus.Error(result.message),
                    )
                }
            }
        }
    }

    fun selectTab(tab: MeghAlertTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun openStationInLive(stationId: String) {
        _uiState.update { state ->
            val station = state.stations.firstOrNull { it.id == stationId }
            state.copy(
                selectedStationId = stationId,
                selectedTab = MeghAlertTab.LIVE,
                mapState = if (station != null) {
                    state.mapState.copy(selectedPinId = station.mapPinId)
                } else {
                    state.mapState
                },
            )
        }
    }

    fun selectStation(stationId: String) {
        _uiState.update { state ->
            val station = state.stations.firstOrNull { it.id == stationId }
            state.copy(
                selectedStationId = stationId,
                mapState = if (station != null) {
                    state.mapState.copy(selectedPinId = station.mapPinId)
                } else {
                    state.mapState
                },
            )
        }
    }

    fun selectMapPin(pinId: String) {
        _uiState.update { state ->
            state.copy(
                mapState = state.mapState.copy(selectedPinId = pinId),
            )
        }
    }

    fun toggleLightningLayer() {
        _uiState.update { state ->
            state.copy(
                mapState = state.mapState.copy(
                    showLightning = !state.mapState.showLightning,
                ),
            )
        }
    }

    fun toggleStormCellLayer() {
        _uiState.update { state ->
            state.copy(
                mapState = state.mapState.copy(
                    showStormCell = !state.mapState.showStormCell,
                ),
            )
        }
    }

    fun toggleWindLayer() {
        _uiState.update { state ->
            state.copy(
                mapState = state.mapState.copy(
                    showWind = !state.mapState.showWind,
                ),
            )
        }
    }

    fun selectMapTimeStep(stepIndex: Int) {
        _uiState.update { state ->
            state.copy(
                mapState = state.mapState.copy(
                    timeStepIndex = stepIndex.coerceIn(0, 2),
                ),
            )
        }
    }

    fun selectLocationRiskFilter(filter: RiskFilter) {
        _uiState.update { it.copy(locationRiskFilter = filter) }
    }

    fun selectHistoryFilter(filter: HistoryFilter) {
        _uiState.update { it.copy(historyFilter = filter) }
    }

    fun selectSafetyLanguage(language: SafetyLanguage) {
        _uiState.update { it.copy(safetyLanguage = language) }
    }

    fun acknowledgeAlert() {
        _uiState.update { state ->
            updateBuzzerLabels(state = state, buzzerActive = false)
        }
    }

    fun toggleBuzzer() {
        _uiState.update { state ->
            updateBuzzerLabels(state = state, buzzerActive = !state.isBuzzerActive)
        }
    }

    private fun updateBuzzerLabels(
        state: MeghAlertUiState,
        buzzerActive: Boolean,
    ): MeghAlertUiState {
        val updatedNowcast = state.nowcastWindows.mapIndexed { idx, w ->
            if (idx == 0) {
                val baseDesc = w.description.substringBefore(" · Buzzer")
                w.copy(
                    description = "$baseDesc · ${if (buzzerActive) "Buzzer On" else "Buzzer Muted"}",
                )
            } else {
                w
            }
        }
        val updatedHistory = state.alertHistory.mapIndexed { idx, h ->
            if (idx == 0) {
                val baseMeta = h.timestampMeta.substringBefore(" · Buzzer")
                h.copy(
                    timestampMeta = "$baseMeta · ${if (buzzerActive) "Buzzer Armed" else "Buzzer Muted"}",
                    detail = h.detail
                        .replace("Buzzer Armed", if (buzzerActive) "Buzzer Armed" else "Buzzer Muted")
                        .replace("Buzzer Muted", if (buzzerActive) "Buzzer Armed" else "Buzzer Muted"),
                )
            } else {
                h
            }
        }
        return state.copy(
            isBuzzerActive = buzzerActive,
            isAlertAcknowledged = !buzzerActive,
            nowcastWindows = updatedNowcast,
            alertHistory = updatedHistory,
        )
    }

    fun refreshAlerts() {
        if (_uiState.value.isRefreshing) return
        viewModelScope.launch {
            fetchLiveWeatherInternal(showSpinner = true)
        }
    }
}
