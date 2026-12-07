package com.example.network

import com.example.BuildConfig
import com.example.model.AlertHistoryItem
import com.example.model.AlertHistoryStatus
import com.example.model.LocationRiskZone
import com.example.model.MapStationPin
import com.example.model.NowcastWindow
import com.example.model.RiskLevel
import com.example.model.TalukStation
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import retrofit2.HttpException

data class LiveWeatherSnapshot(
    val updatedAt: String,
    val stations: List<TalukStation>,
    val mapPins: List<MapStationPin>,
    val locationRiskZones: List<LocationRiskZone>,
    val nowcastWindows: List<NowcastWindow>,
    val alertHistory: List<AlertHistoryItem>,
)

sealed interface WeatherFetchResult {
    data object MissingApiKey : WeatherFetchResult
    data class Success(val snapshot: LiveWeatherSnapshot) : WeatherFetchResult
    data class Failure(val message: String) : WeatherFetchResult
}

private data class MonitoredSite(
    val stationId: String?,
    val stationCode: String,
    val mapPinId: String,
    val label: String,
    val talukName: String,
    val fullName: String,
    val coordinatesText: String,
    val lat: Double,
    val lon: Double,
    val mapX: Float,
    val mapY: Float,
)

class WeatherRepository(
    private val api: OpenWeatherApi = OpenWeatherNetworkClient.api,
) {
    private val monitoredSites = listOf(
        MonitoredSite(
            stationId = "station_01",
            stationCode = "Station 01",
            mapPinId = "vijayapura",
            label = "Vijayapura",
            talukName = "Vijayapura Open Fields",
            fullName = "Vijayapura · Indi Road",
            coordinatesText = "16.8302° N, 75.7100° E",
            lat = 16.8302,
            lon = 75.7100,
            mapX = 275f,
            mapY = 118f,
        ),
        MonitoredSite(
            stationId = "station_02",
            stationCode = "Station 02",
            mapPinId = "bagalkote",
            label = "Bagalkote",
            talukName = "Bagalkote North",
            fullName = "Bagalkote · Almatti",
            coordinatesText = "16.3304° N, 75.8871° E",
            lat = 16.3304,
            lon = 75.8871,
            mapX = 310f,
            mapY = 192f,
        ),
        MonitoredSite(
            stationId = "station_03",
            stationCode = "Station 03",
            mapPinId = "kalaburagi",
            label = "Kalaburagi",
            talukName = "Kalaburagi East",
            fullName = "Kalaburagi · Sedam",
            coordinatesText = "17.1795° N, 77.2870° E",
            lat = 17.1795,
            lon = 77.2870,
            mapX = 475f,
            mapY = 105f,
        ),
        MonitoredSite(
            stationId = null,
            stationCode = "Station 04",
            mapPinId = "belagavi",
            label = "Belagavi",
            talukName = "Belagavi Athani",
            fullName = "Belagavi · Athani Belt",
            coordinatesText = "16.7294° N, 75.0642° E",
            lat = 16.7294,
            lon = 75.0642,
            mapX = 145f,
            mapY = 185f,
        ),
    )

    fun isApiKeyConfigured(): Boolean {
        val key = BuildConfig.OPENWEATHER_API_KEY.trim()
        return key.isNotEmpty() && key != PLACEHOLDER_KEY
    }

    suspend fun fetchLiveWeather(isBuzzerActive: Boolean): WeatherFetchResult {
        val apiKey = BuildConfig.OPENWEATHER_API_KEY.trim()
        if (apiKey.isEmpty() || apiKey == PLACEHOLDER_KEY) {
            return WeatherFetchResult.MissingApiKey
        }

        return try {
            val updatedAt = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            val siteData = coroutineScope {
                monitoredSites.map { site ->
                    async {
                        val current = api.getCurrentWeather(
                            lat = site.lat,
                            lon = site.lon,
                            apiKey = apiKey,
                        )
                        val forecast = api.getForecast(
                            lat = site.lat,
                            lon = site.lon,
                            apiKey = apiKey,
                        )
                        Triple(site, current, forecast)
                    }
                }.awaitAll()
            }

            val stations = mutableListOf<TalukStation>()
            val mapPins = mutableListOf<MapStationPin>()
            val locationZones = mutableListOf<LocationRiskZone>()
            val historyItems = mutableListOf<AlertHistoryItem>()
            var primaryForecast: ForecastResponse? = null
            var primaryCurrent: CurrentWeatherResponse? = null

            siteData.forEach { (site, current, forecast) ->
                val main = current.main ?: MainMetricsDto()
                val cond = current.weather.firstOrNull() ?: WeatherConditionDto()
                val wind = current.wind ?: WindDto()
                val windKmh = (wind.speedMetersPerSec * 3.6).roundToInt()
                val windDir = degreesToCompass(wind.degrees)
                val nextPop = forecast.entries.firstOrNull()?.precipitationProbability ?: 0.0
                val risk = classifyRisk(
                    weatherId = cond.id,
                    pressureHpa = main.pressure,
                    windKmh = windKmh,
                    nextPop = nextPop,
                )
                val conditionTitle = cond.description.replaceFirstChar {
                    if (it.isLowerCase()) it.titlecase(Locale.US) else it.toString()
                }
                val nextPressure = forecast.entries.firstOrNull()?.main?.pressure ?: main.pressure
                val delta3h = ((nextPressure - main.pressure) * 10.0).roundToInt() / 10.0
                val pressureSub = when {
                    delta3h <= -1.0 -> String.format(Locale.US, "Dropping %.1f hPa / 3h", delta3h)
                    delta3h >= 1.0 -> String.format(Locale.US, "Rising +%.1f hPa / 3h", delta3h)
                    else -> String.format(Locale.US, "Steady %+.1f hPa / 3h", delta3h)
                }

                if (site.stationId != null) {
                    if (site.stationId == "station_01") {
                        primaryCurrent = current
                        primaryForecast = forecast
                    }
                    stations += TalukStation(
                        id = site.stationId,
                        stationCode = site.stationCode,
                        name = site.talukName,
                        shortName = site.label,
                        pressureHpa = (main.pressure * 10.0).roundToInt() / 10.0,
                        pressureSubLabel = pressureSub,
                        riskLevel = risk,
                        heroEyebrow = "${site.stationCode} · ${riskLabel(risk)}",
                        heroTitle = buildHeroTitle(site.label, conditionTitle, risk),
                        heroCopy = buildHeroCopy(site.label, conditionTitle, main.pressure, windKmh, risk),
                        tempCelsius = (main.temp * 10.0).roundToInt() / 10.0,
                        humidityPercent = main.humidity,
                        humiditySubLabel = when {
                            main.humidity >= 75 -> "High moisture — storm buildup risk"
                            main.humidity >= 55 -> "Moderate pre-monsoon humidity"
                            else -> "Dry ambient air ($conditionTitle)"
                        },
                        trendPointsNormalizedY = buildTrendCurveY(main.pressure, forecast.entries),
                        mapPinId = site.mapPinId,
                    )
                }

                mapPins += MapStationPin(
                    id = site.mapPinId,
                    label = site.label,
                    x = site.mapX,
                    y = site.mapY,
                    nodeLabel = site.stationCode,
                    riskLevel = risk,
                    fullName = site.fullName,
                    coordinates = site.coordinatesText,
                    nearestStrike = when (risk) {
                        RiskLevel.HIGH_RISK -> conditionTitle
                        RiskLevel.WATCH -> "${(nextPop * 100).roundToInt()}% rain prob"
                        RiskLevel.CLEAR -> "None ($conditionTitle)"
                    },
                    windVector = "$windDir $windKmh km/h",
                    stormArrival = when (risk) {
                        RiskLevel.HIGH_RISK -> "Active Now"
                        RiskLevel.WATCH -> "Within 3 hrs"
                        RiskLevel.CLEAR -> "None"
                    },
                    advice = when (risk) {
                        RiskLevel.HIGH_RISK -> "Severe convective weather detected. Move indoors and arm field buzzer."
                        RiskLevel.WATCH -> "Changing pressure and moisture ($conditionTitle). Keep workers near shelter."
                        RiskLevel.CLEAR -> "Live OpenWeatherMap telemetry clear. Safe for open-field work."
                    },
                )

                locationZones += LocationRiskZone(
                    id = "zone_${site.mapPinId}",
                    mapPinId = site.mapPinId,
                    name = site.fullName,
                    condition = "$conditionTitle · ${main.pressure.roundToInt()} hPa",
                    statusLine = when (risk) {
                        RiskLevel.HIGH_RISK -> "Active Alert · Seek Shelter"
                        RiskLevel.WATCH -> "Rain ${(nextPop * 100).roundToInt()}% · Stay Alert"
                        RiskLevel.CLEAR -> "Safe for Field Work"
                    },
                    riskLevel = risk,
                )

                if (risk != RiskLevel.CLEAR || site.stationId == "station_01") {
                    historyItems += AlertHistoryItem(
                        id = "live_${site.mapPinId}",
                        title = "${site.fullName} — $conditionTitle",
                        detail = "${site.stationCode} · ${String.format(Locale.US, "%.1f°C, %.0f hPa, %s %d km/h", main.temp, main.pressure, windDir, windKmh)}",
                        timestampShort = "Live, $updatedAt",
                        timestampMeta = "Live, $updatedAt · ${if (isBuzzerActive) "Buzzer Armed" else "Buzzer Muted"}",
                        riskLevel = risk,
                        status = if (risk == RiskLevel.CLEAR) {
                            AlertHistoryStatus.RESOLVED
                        } else {
                            AlertHistoryStatus.ACTIVE
                        },
                    )
                }
            }

            val nowcast = buildNowcastWindows(
                primaryCurrent = primaryCurrent,
                primaryForecast = primaryForecast,
                updatedAt = updatedAt,
                isBuzzerActive = isBuzzerActive,
            )

            // Order pins consistently (Belagavi, Vijayapura, Bagalkote, Kalaburagi)
            val orderedPins = listOf("belagavi", "vijayapura", "bagalkote", "kalaburagi")
                .mapNotNull { id -> mapPins.firstOrNull { it.id == id } }

            WeatherFetchResult.Success(
                LiveWeatherSnapshot(
                    updatedAt = updatedAt,
                    stations = stations,
                    mapPins = orderedPins,
                    locationRiskZones = locationZones,
                    nowcastWindows = nowcast,
                    alertHistory = historyItems,
                ),
            )
        } catch (e: HttpException) {
            val errorMsg = when (e.code()) {
                401 -> "Invalid or newly created OpenWeatherMap API key (HTTP 401). New keys can take up to 1 hour to activate."
                429 -> "OpenWeatherMap rate limit reached (HTTP 429). Retrying shortly."
                else -> "OpenWeatherMap error (HTTP ${e.code()})."
            }
            WeatherFetchResult.Failure(errorMsg)
        } catch (e: IOException) {
            WeatherFetchResult.Failure("Unable to reach OpenWeatherMap. Check internet connection.")
        } catch (e: Exception) {
            WeatherFetchResult.Failure("Weather sync failed: ${e.localizedMessage ?: "Unknown error"}")
        }
    }

    private fun classifyRisk(
        weatherId: Int,
        pressureHpa: Double,
        windKmh: Int,
        nextPop: Double,
    ): RiskLevel = when {
        weatherId in 200..299 || pressureHpa <= 1005.0 || (windKmh >= 45 && weatherId in 300..599) ->
            RiskLevel.HIGH_RISK
        weatherId in 300..599 || weatherId == 771 || pressureHpa <= 1007.5 || nextPop >= 0.5 ->
            RiskLevel.WATCH
        else -> RiskLevel.CLEAR
    }

    private fun riskLabel(risk: RiskLevel): String = when (risk) {
        RiskLevel.HIGH_RISK -> "High Risk"
        RiskLevel.WATCH -> "Watch"
        RiskLevel.CLEAR -> "Clear"
    }

    private fun buildHeroTitle(city: String, condition: String, risk: RiskLevel): String = when (risk) {
        RiskLevel.HIGH_RISK -> "$condition near $city — Sound Field Buzzer"
        RiskLevel.WATCH -> "$condition around $city — Monitor Closely"
        RiskLevel.CLEAR -> "$condition around $city"
    }

    private fun buildHeroCopy(
        city: String,
        condition: String,
        pressureHpa: Double,
        windKmh: Int,
        risk: RiskLevel,
    ): String = when (risk) {
        RiskLevel.HIGH_RISK ->
            "Live OpenWeatherMap alert for $city: $condition at ${pressureHpa.roundToInt()} hPa with $windKmh km/h winds. Move indoors now."
        RiskLevel.WATCH ->
            "Unsettled weather near $city ($condition, ${pressureHpa.roundToInt()} hPa). Keep field workers alert and near shelter."
        RiskLevel.CLEAR ->
            "Live OpenWeatherMap reading: $condition, ${pressureHpa.roundToInt()} hPa, winds $windKmh km/h. Conditions are safe for open-field work."
    }

    private fun buildTrendCurveY(
        currentPressure: Double,
        forecastEntries: List<ForecastEntryDto>,
    ): List<Float> {
        val pressures = mutableListOf(currentPressure)
        forecastEntries.take(5).forEach { entry ->
            pressures += (entry.main?.pressure ?: currentPressure)
        }
        while (pressures.size < 6) {
            pressures += pressures.last()
        }
        // Map pressure to SVG Y (0..110), where 1005 hPa sits at Y = 70 (the dashed red threshold)
        // Higher pressure -> smaller Y (higher on chart), lower pressure -> larger Y (below red threshold)
        return pressures.map { p ->
            val y = 70f - ((p.toFloat() - 1005f) * 8.5f)
            y.coerceIn(14f, 98f)
        }
    }

    private fun buildNowcastWindows(
        primaryCurrent: CurrentWeatherResponse?,
        primaryForecast: ForecastResponse?,
        updatedAt: String,
        isBuzzerActive: Boolean,
    ): List<NowcastWindow> {
        val currentCond = primaryCurrent?.weather?.firstOrNull()?.description?.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.US) else it.toString()
        } ?: "Live conditions"
        val currentMain = primaryCurrent?.main ?: MainMetricsDto()
        val currentId = primaryCurrent?.weather?.firstOrNull()?.id ?: 800
        val currentRisk = classifyRisk(currentId, currentMain.pressure, 0, 0.0)

        val entries = primaryForecast?.entries.orEmpty()
        val plus3 = entries.getOrNull(0)
        val plus6 = entries.getOrNull(1)

        val windows = mutableListOf(
            NowcastWindow(
                id = "now",
                timeLabel = "Now ($updatedAt)",
                description = "$currentCond · ${if (isBuzzerActive) "Buzzer On" else "Buzzer Muted"}",
                probabilityPercent = when (currentRisk) {
                    RiskLevel.HIGH_RISK -> 88
                    RiskLevel.WATCH -> 60
                    RiskLevel.CLEAR -> 15
                },
                severity = currentRisk,
            ),
        )

        if (plus3 != null) {
            val desc = plus3.weather.firstOrNull()?.description?.replaceFirstChar {
                if (it.isLowerCase()) it.titlecase(Locale.US) else it.toString()
            } ?: "Forecast update"
            val p3Risk = classifyRisk(
                plus3.weather.firstOrNull()?.id ?: 800,
                plus3.main?.pressure ?: currentMain.pressure,
                ((plus3.wind?.speedMetersPerSec ?: 0.0) * 3.6).roundToInt(),
                plus3.precipitationProbability,
            )
            windows += NowcastWindow(
                id = "plus_3h",
                timeLabel = "+3 hr",
                description = "$desc · ${(plus3.main?.pressure ?: currentMain.pressure).roundToInt()} hPa",
                probabilityPercent = (plus3.precipitationProbability * 100).roundToInt().coerceIn(5, 99),
                severity = p3Risk,
            )
        }

        if (plus6 != null) {
            val desc = plus6.weather.firstOrNull()?.description?.replaceFirstChar {
                if (it.isLowerCase()) it.titlecase(Locale.US) else it.toString()
            } ?: "Extended outlook"
            val p6Risk = classifyRisk(
                plus6.weather.firstOrNull()?.id ?: 800,
                plus6.main?.pressure ?: currentMain.pressure,
                ((plus6.wind?.speedMetersPerSec ?: 0.0) * 3.6).roundToInt(),
                plus6.precipitationProbability,
            )
            windows += NowcastWindow(
                id = "plus_6h",
                timeLabel = "+6 hr",
                description = "$desc · ${(plus6.main?.pressure ?: currentMain.pressure).roundToInt()} hPa",
                probabilityPercent = (plus6.precipitationProbability * 100).roundToInt().coerceIn(5, 99),
                severity = p6Risk,
            )
        }

        return windows
    }

    private fun degreesToCompass(deg: Int): String {
        val dirs = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
        val idx = (((deg % 360) + 360) % 360 / 45.0).roundToInt() % 8
        return dirs[idx]
    }

    companion object {
        private const val PLACEHOLDER_KEY = "MY_OPENWEATHER_API_KEY"
    }
}
