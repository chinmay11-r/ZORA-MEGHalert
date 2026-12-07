package com.example.model

import androidx.compose.runtime.Immutable

enum class MeghAlertTab {
    LIVE,
    ALERTS,
    SAFETY,
}

enum class RiskLevel {
    HIGH_RISK,
    WATCH,
    CLEAR,
}

enum class AlertHistoryStatus {
    ACTIVE,
    RESOLVED,
}

enum class RiskFilter {
    ALL,
    HIGH,
    WATCH,
    CLEAR,
}

enum class HistoryFilter {
    ALL,
    HIGH,
    WATCH,
}

enum class SafetyLanguage {
    EN,
    KN,
}

@Immutable
data class NowcastWindow(
    val id: String,
    val timeLabel: String,
    val description: String,
    val probabilityPercent: Int,
    val severity: RiskLevel,
)

@Immutable
data class TalukStation(
    val id: String,
    val stationCode: String,
    val name: String,
    val shortName: String,
    val pressureHpa: Double,
    val pressureSubLabel: String,
    val riskLevel: RiskLevel,
    val heroEyebrow: String,
    val heroTitle: String,
    val heroCopy: String,
    val tempCelsius: Double,
    val humidityPercent: Int,
    val humiditySubLabel: String,
    val trendPointsNormalizedY: List<Float>,
    val mapPinId: String,
)

@Immutable
data class MapStationPin(
    val id: String,
    val label: String,
    val x: Float,
    val y: Float,
    val nodeLabel: String,
    val riskLevel: RiskLevel,
    val fullName: String,
    val coordinates: String,
    val nearestStrike: String,
    val windVector: String,
    val stormArrival: String,
    val advice: String,
)

@Immutable
data class LocationRiskZone(
    val id: String,
    val mapPinId: String,
    val name: String,
    val condition: String,
    val statusLine: String,
    val riskLevel: RiskLevel,
)

@Immutable
data class AlertHistoryItem(
    val id: String,
    val title: String,
    val detail: String,
    val timestampShort: String,
    val timestampMeta: String,
    val riskLevel: RiskLevel,
    val status: AlertHistoryStatus,
)

@Immutable
data class MapState(
    val showLightning: Boolean = true,
    val showStormCell: Boolean = true,
    val showWind: Boolean = false,
    val timeStepIndex: Int = 0, // 0 = Now, 1 = +30m, 2 = +60m
    val selectedPinId: String = "vijayapura",
)

@Immutable
sealed interface WeatherFeedStatus {
    data object Loading : WeatherFeedStatus
    data class Live(val updatedAt: String) : WeatherFeedStatus
    data object MissingApiKey : WeatherFeedStatus
    data class Error(val message: String) : WeatherFeedStatus
}

@Immutable
data class MeghAlertUiState(
    val selectedTab: MeghAlertTab = MeghAlertTab.LIVE,
    val isAlertAcknowledged: Boolean = false,
    val isBuzzerActive: Boolean = true,
    val isRefreshing: Boolean = false,
    val feedStatus: WeatherFeedStatus = WeatherFeedStatus.Loading,
    val lastUpdatedTime: String = "16:25",
    val selectedStationId: String = "station_01",
    val stations: List<TalukStation> = defaultStations(),
    val mapPins: List<MapStationPin> = defaultMapPins(),
    val mapState: MapState = MapState(),
    val locationRiskZones: List<LocationRiskZone> = defaultLocationRiskZones(),
    val locationRiskFilter: RiskFilter = RiskFilter.ALL,
    val historyFilter: HistoryFilter = HistoryFilter.ALL,
    val safetyLanguage: SafetyLanguage = SafetyLanguage.EN,
    val nowcastWindows: List<NowcastWindow> = defaultNowcast(isBuzzerActive = true),
    val alertHistory: List<AlertHistoryItem> = defaultHistory(isBuzzerActive = true),
) {
    val selectedStation: TalukStation
        get() = stations.firstOrNull { it.id == selectedStationId } ?: stations.first()

    val selectedMapPin: MapStationPin
        get() = mapPins.firstOrNull { it.id == mapState.selectedPinId } ?: mapPins.first()

    val overallRisk: RiskLevel
        get() = when {
            stations.any { it.riskLevel == RiskLevel.HIGH_RISK } -> RiskLevel.HIGH_RISK
            stations.any { it.riskLevel == RiskLevel.WATCH } -> RiskLevel.WATCH
            else -> RiskLevel.CLEAR
        }

    val filteredLocationRiskZones: List<LocationRiskZone>
        get() = when (locationRiskFilter) {
            RiskFilter.ALL -> locationRiskZones
            RiskFilter.HIGH -> locationRiskZones.filter { it.riskLevel == RiskLevel.HIGH_RISK }
            RiskFilter.WATCH -> locationRiskZones.filter { it.riskLevel == RiskLevel.WATCH }
            RiskFilter.CLEAR -> locationRiskZones.filter { it.riskLevel == RiskLevel.CLEAR }
        }

    val filteredAlertHistory: List<AlertHistoryItem>
        get() = when (historyFilter) {
            HistoryFilter.ALL -> alertHistory
            HistoryFilter.HIGH -> alertHistory.filter { it.riskLevel == RiskLevel.HIGH_RISK }
            HistoryFilter.WATCH -> alertHistory.filter { it.riskLevel == RiskLevel.WATCH }
        }
}

fun defaultStations(): List<TalukStation> = listOf(
    TalukStation(
        id = "station_01",
        stationCode = "Station 01",
        name = "Vijayapura Open Fields",
        shortName = "Vijayapura",
        pressureHpa = 1004.2,
        pressureSubLabel = "Dropping -3.1 hPa/hr",
        riskLevel = RiskLevel.HIGH_RISK,
        heroEyebrow = "Station 01 · High Risk",
        heroTitle = "Lightning 14 km NW — Sound Field Buzzer",
        heroCopy = "Pre-monsoon storm approaching Vijayapura in 25–35 minutes. Farmers should move indoors now.",
        tempCelsius = 34.8,
        humidityPercent = 78,
        humiditySubLabel = "Moisture rising before storm",
        trendPointsNormalizedY = listOf(22f, 26f, 36f, 52f, 76f, 90f),
        mapPinId = "vijayapura",
    ),
    TalukStation(
        id = "station_02",
        stationCode = "Station 02",
        name = "Bagalkote North",
        shortName = "Bagalkote",
        pressureHpa = 1006.8,
        pressureSubLabel = "Dropping -1.4 hPa/hr",
        riskLevel = RiskLevel.WATCH,
        heroEyebrow = "Station 02 · Watch",
        heroTitle = "Cloud Build-up 28 km W — Monitor Closely",
        heroCopy = "Moderate pressure drop near Bagalkote. Keep field workers alert and near shelter.",
        tempCelsius = 33.2,
        humidityPercent = 69,
        humiditySubLabel = "Steady pre-monsoon humidity",
        trendPointsNormalizedY = listOf(28f, 30f, 34f, 40f, 48f, 58f),
        mapPinId = "bagalkote",
    ),
    TalukStation(
        id = "station_03",
        stationCode = "Station 03",
        name = "Kalaburagi East",
        shortName = "Kalaburagi",
        pressureHpa = 1009.1,
        pressureSubLabel = "Steady -0.4 hPa/hr",
        riskLevel = RiskLevel.CLEAR,
        heroEyebrow = "Station 03 · Clear",
        heroTitle = "Clear Skies Around Kalaburagi",
        heroCopy = "No lightning within 30 km. Barometric pressure is steady for open-field work.",
        tempCelsius = 36.1,
        humidityPercent = 54,
        humiditySubLabel = "Normal dry afternoon air",
        trendPointsNormalizedY = listOf(24f, 26f, 25f, 28f, 29f, 30f),
        mapPinId = "kalaburagi",
    ),
)

fun defaultMapPins(): List<MapStationPin> = listOf(
    MapStationPin(
        id = "belagavi",
        label = "Belagavi",
        x = 145f,
        y = 185f,
        nodeLabel = "Station 04",
        riskLevel = RiskLevel.HIGH_RISK,
        fullName = "Belagavi · Athani Belt",
        coordinates = "16.7294° N, 75.0642° E",
        nearestStrike = "8 km W",
        windVector = "NW 32 km/h",
        stormArrival = "Active Now",
        advice = "Active cloud-to-ground lightning detected. Field buzzer sounding.",
    ),
    MapStationPin(
        id = "vijayapura",
        label = "Vijayapura",
        x = 275f,
        y = 118f,
        nodeLabel = "Station 01",
        riskLevel = RiskLevel.HIGH_RISK,
        fullName = "Vijayapura · Indi Road",
        coordinates = "16.8302° N, 75.7100° E",
        nearestStrike = "14 km NW",
        windVector = "NW 28 km/h",
        stormArrival = "25 min",
        advice = "Local field buzzer armed. Farmers in open plots should move inside immediately.",
    ),
    MapStationPin(
        id = "bagalkote",
        label = "Bagalkote",
        x = 310f,
        y = 192f,
        nodeLabel = "Station 02",
        riskLevel = RiskLevel.WATCH,
        fullName = "Bagalkote · Almatti",
        coordinates = "16.3304° N, 75.8871° E",
        nearestStrike = "28 km W",
        windVector = "W 21 km/h",
        stormArrival = "55 min",
        advice = "Pressure dropping steadily. Prepare to pause open-field irrigation.",
    ),
    MapStationPin(
        id = "kalaburagi",
        label = "Kalaburagi",
        x = 475f,
        y = 105f,
        nodeLabel = "Station 03",
        riskLevel = RiskLevel.CLEAR,
        fullName = "Kalaburagi · Sedam",
        coordinates = "17.1795° N, 77.2870° E",
        nearestStrike = "45 km N",
        windVector = "W 12 km/h",
        stormArrival = "None",
        advice = "Clear atmospheric conditions. Safe for normal agricultural work.",
    ),
)

fun defaultLocationRiskZones(): List<LocationRiskZone> = listOf(
    LocationRiskZone(
        id = "zone_vijayapura",
        mapPinId = "vijayapura",
        name = "Vijayapura · Indi Road",
        condition = "Lightning 14 km NW",
        statusLine = "ETA 25 min · Seek Shelter",
        riskLevel = RiskLevel.HIGH_RISK,
    ),
    LocationRiskZone(
        id = "zone_bagalkote",
        mapPinId = "bagalkote",
        name = "Bagalkote · Almatti",
        condition = "Squall & Pressure Drop",
        statusLine = "ETA 55 min · Stay Alert",
        riskLevel = RiskLevel.WATCH,
    ),
    LocationRiskZone(
        id = "zone_belagavi",
        mapPinId = "belagavi",
        name = "Belagavi · Athani Belt",
        condition = "Cloud-to-Ground Strikes",
        statusLine = "Active Now · Buzzer On",
        riskLevel = RiskLevel.HIGH_RISK,
    ),
    LocationRiskZone(
        id = "zone_kalaburagi",
        mapPinId = "kalaburagi",
        name = "Kalaburagi · Sedam",
        condition = "Low Instability (CAPE 480)",
        statusLine = "Safe for Field Work",
        riskLevel = RiskLevel.CLEAR,
    ),
)

fun defaultNowcast(isBuzzerActive: Boolean, timeStr: String = "16:25"): List<NowcastWindow> = listOf(
    NowcastWindow(
        id = "now",
        timeLabel = "Now ($timeStr)",
        description = if (isBuzzerActive) {
            "Lightning 14 km NW · Buzzer On"
        } else {
            "Lightning 14 km NW · Buzzer Muted"
        },
        probabilityPercent = 88,
        severity = RiskLevel.HIGH_RISK,
    ),
    NowcastWindow(
        id = "plus_30",
        timeLabel = "+30 min",
        description = "Squall & overhead lightning",
        probabilityPercent = 92,
        severity = RiskLevel.WATCH,
    ),
    NowcastWindow(
        id = "plus_90",
        timeLabel = "+90 min",
        description = "Cell moving SE · Pressure steady",
        probabilityPercent = 34,
        severity = RiskLevel.CLEAR,
    ),
)

fun defaultHistory(isBuzzerActive: Boolean): List<AlertHistoryItem> = listOf(
    AlertHistoryItem(
        id = "hist_1",
        title = "Vijayapura · Indi Road — Lightning 14 km NW",
        detail = if (isBuzzerActive) {
            "Station 01 Buzzer Armed · 142 farmer alerts queued"
        } else {
            "Station 01 Buzzer Muted · 142 farmer alerts queued"
        },
        timestampShort = "Today, 16:24",
        timestampMeta = if (isBuzzerActive) {
            "Today, 16:24 · Buzzer Armed"
        } else {
            "Today, 16:24 · Buzzer Muted"
        },
        riskLevel = RiskLevel.HIGH_RISK,
        status = AlertHistoryStatus.ACTIVE,
    ),
    AlertHistoryItem(
        id = "hist_2",
        title = "Belagavi · Athani Belt — Cloud-to-Ground Strikes",
        detail = "Station 04 Buzzer Sounded (8 km W)",
        timestampShort = "Today, 15:50",
        timestampMeta = "Today, 15:50 · Buzzer Sounded",
        riskLevel = RiskLevel.HIGH_RISK,
        status = AlertHistoryStatus.ACTIVE,
    ),
    AlertHistoryItem(
        id = "hist_3",
        title = "Bagalkote · Almatti — Pressure Drop -2.6 hPa/hr",
        detail = "Pre-monsoon watch issued",
        timestampShort = "Yesterday, 17:10",
        timestampMeta = "Yesterday, 17:10 · Watch",
        riskLevel = RiskLevel.WATCH,
        status = AlertHistoryStatus.RESOLVED,
    ),
)
