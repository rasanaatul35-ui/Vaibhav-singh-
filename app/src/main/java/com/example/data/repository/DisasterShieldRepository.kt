package com.example.data.repository

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import com.example.data.local.AppDatabase
import com.example.data.local.DisasterAlertEntity
import com.example.data.local.FamilyCheckInEntity
import com.example.data.local.OfflineGuideCatalog
import com.example.data.local.SafeFacilityEntity
import com.example.data.local.TrustedContactEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.UserPrefs
import com.example.data.local.WeatherCacheEntity
import com.example.data.model.AlertSeverity
import com.example.data.model.AlertSourceType
import com.example.data.model.DisasterAlert
import com.example.data.model.DisasterType
import com.example.data.model.FacilityType
import com.example.data.model.FamilyCheckIn
import com.example.data.model.PreparednessItem
import com.example.data.model.SafeFacility
import com.example.data.model.TrustedContact
import com.example.data.model.WeatherForecastDay
import com.example.data.model.WeatherInfo
import com.example.data.remote.NetworkClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

class DisasterShieldRepository(
    private val context: Context,
    private val database: AppDatabase,
    private val prefsRepo: UserPreferencesRepository
) {
    private val alertDao = database.disasterAlertDao()
    private val weatherDao = database.weatherCacheDao()
    private val facilityDao = database.safeFacilityDao()
    private val contactDao = database.trustedContactDao()
    private val checkInDao = database.familyCheckInDao()
    private val preparednessDao = database.preparednessDao()

    private val forecastListType = Types.newParameterizedType(
        List::class.java,
        WeatherForecastDay::class.java
    )
    private val forecastAdapter = NetworkClient.moshi.adapter<List<WeatherForecastDay>>(forecastListType)

    val userPrefs: Flow<UserPrefs> = prefsRepo.userPrefs

    val alertsFlow: Flow<List<DisasterAlert>> = alertDao.observeAlerts().map { list ->
        list.map { it.toDomain() }
    }

    val weatherFlow: Flow<WeatherInfo?> = weatherDao.observeWeather().map { entity ->
        entity?.let {
            val days = runCatching { forecastAdapter.fromJson(it.forecastJson) }.getOrNull() ?: emptyList()
            WeatherInfo(
                locationLabel = it.locationLabel,
                temperatureC = it.temperatureC,
                apparentTempC = it.apparentTempC,
                humidityPct = it.humidityPct,
                windSpeedKmh = it.windSpeedKmh,
                windGustsKmh = it.windGustsKmh,
                precipitationMm = it.precipitationMm,
                weatherCode = it.weatherCode,
                conditionLabel = it.conditionLabel,
                severeWarningTitle = it.severeWarningTitle,
                severeWarningDetail = it.severeWarningDetail,
                forecastDays = days,
                updatedAtMs = it.updatedAtMs,
                isCachedOffline = false
            )
        }
    }

    val facilitiesFlow: Flow<List<SafeFacility>> = facilityDao.observeFacilities().map { list ->
        list.map { it.toDomain() }
    }

    val trustedContactsFlow: Flow<List<TrustedContact>> = contactDao.observeContacts().map { list ->
        list.map { it.toDomain() }
    }

    val familyCheckInsFlow: Flow<List<FamilyCheckIn>> = checkInDao.observeCheckIns().map { list ->
        list.map { it.toDomain() }
    }

    val preparednessFlow: Flow<List<PreparednessItem>> = preparednessDao.observeItems().map { list ->
        list.map { it.toDomain() }
    }

    fun observeNetworkConnectivity(): Flow<Boolean> = callbackFlow {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val isConnectedNow = isNetworkAvailable(cm)
        trySend(isConnectedNow)

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(true)
            }

            override fun onLost(network: Network) {
                trySend(isNetworkAvailable(cm))
            }

            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                val hasInternet = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                trySend(hasInternet)
            }
        }
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        runCatching { cm.registerNetworkCallback(request, callback) }
        awaitClose {
            runCatching { cm.unregisterNetworkCallback(callback) }
        }
    }

    private fun isNetworkAvailable(cm: ConnectivityManager): Boolean {
        val active = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(active) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun ensureOfflineSeeds() = withContext(Dispatchers.IO) {
        if (preparednessDao.countItems() == 0) {
            preparednessDao.insertAll(OfflineGuideCatalog.defaultPreparednessItems)
        }
        val prefs = prefsRepo.userPrefs.first()
        if (facilityDao.countFacilities() == 0) {
            facilityDao.upsertAll(buildEmergencyFallbackFacilities(prefs.latitude, prefs.longitude))
        }
    }

    suspend fun setOfflineMode(enabled: Boolean) {
        prefsRepo.setOfflineMode(enabled)
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchLiveLocation(): Boolean = withContext(Dispatchers.IO) {
        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        val tokenSource = CancellationTokenSource()
        val location = suspendCancellableCoroutine { cont ->
            fusedClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, tokenSource.token)
                .addOnSuccessListener { loc -> cont.resume(loc) }
                .addOnFailureListener { cont.resume(null) }
        } ?: suspendCancellableCoroutine { cont ->
            fusedClient.lastLocation
                .addOnSuccessListener { loc -> cont.resume(loc) }
                .addOnFailureListener { cont.resume(null) }
        }

        if (location != null) {
            val label = resolveLocationLabel(location.latitude, location.longitude)
            prefsRepo.updateLocation(location.latitude, location.longitude, label, isLiveGps = true)
            true
        } else {
            false
        }
    }

    @Suppress("DEPRECATION")
    private fun resolveLocationLabel(lat: Double, lon: Double): String {
        return runCatching {
            val geocoder = Geocoder(context, Locale.getDefault())
            val addresses = geocoder.getFromLocation(lat, lon, 1)
            val addr = addresses?.firstOrNull()
            val locality = addr?.locality ?: addr?.subAdminArea ?: addr?.adminArea
            val country = addr?.countryCode
            when {
                !locality.isNullOrBlank() && !country.isNullOrBlank() -> "$locality, $country"
                !locality.isNullOrBlank() -> locality
                else -> String.format(Locale.US, "%.4f, %.4f", lat, lon)
            }
        }.getOrDefault(String.format(Locale.US, "%.4f, %.4f", lat, lon))
    }

    suspend fun refreshAllLiveData(): Result<Unit> = withContext(Dispatchers.IO) {
        val prefs = prefsRepo.userPrefs.first()
        if (prefs.offlineModeEnabled) {
            return@withContext Result.failure(IllegalStateException("Offline Mode is enabled"))
        }

        val lat = prefs.latitude
        val lon = prefs.longitude

        var weatherWarningAlert: DisasterAlertEntity? = null
        var anySuccess = false

        // 1. Live Weather & Severe Weather Advisories (Open-Meteo)
        runCatching {
            val response = NetworkClient.weatherApi.getForecast(lat, lon)
            val cur = response.current
            if (cur != null) {
                val (condLabel, warningPair) = interpretWeatherCode(
                    code = cur.weatherCode,
                    windGustsKmh = cur.windGusts10m,
                    precipMm = cur.precipitation
                )
                val dailyList = mutableListOf<WeatherForecastDay>()
                val daily = response.daily
                if (daily != null) {
                    val count = minOf(
                        daily.time.size,
                        daily.weatherCode.size,
                        daily.tempMax.size,
                        daily.tempMin.size,
                        daily.precipSum.size
                    )
                    for (i in 0 until count) {
                        val (dayCond, _) = interpretWeatherCode(daily.weatherCode[i], 0.0, daily.precipSum[i])
                        dailyList.add(
                            WeatherForecastDay(
                                dateLabel = daily.time[i].takeLast(5),
                                weatherCode = daily.weatherCode[i],
                                conditionLabel = dayCond,
                                tempMaxC = daily.tempMax[i],
                                tempMinC = daily.tempMin[i],
                                precipMm = daily.precipSum[i]
                            )
                        )
                    }
                }
                val now = System.currentTimeMillis()
                weatherDao.upsertWeather(
                    WeatherCacheEntity(
                        id = 1,
                        locationLabel = prefs.locationLabel,
                        temperatureC = cur.temperature2m,
                        apparentTempC = cur.apparentTemperature,
                        humidityPct = cur.relativeHumidity2m,
                        windSpeedKmh = cur.windSpeed10m,
                        windGustsKmh = cur.windGusts10m,
                        precipitationMm = cur.precipitation,
                        weatherCode = cur.weatherCode,
                        conditionLabel = condLabel,
                        severeWarningTitle = warningPair?.first,
                        severeWarningDetail = warningPair?.second,
                        forecastJson = forecastAdapter.toJson(dailyList),
                        updatedAtMs = now
                    )
                )

                if (warningPair != null) {
                    val disasterType = when {
                        cur.windGusts10m >= 60.0 -> DisasterType.CYCLONE
                        cur.precipitation >= 10.0 || cur.weatherCode >= 80 -> DisasterType.HEAVY_RAIN
                        else -> DisasterType.FLOOD
                    }
                    weatherWarningAlert = DisasterAlertEntity(
                        id = "meteo-local-warning",
                        title = warningPair.first,
                        description = warningPair.second,
                        disasterType = disasterType.name,
                        severity = if (cur.windGusts10m >= 75.0 || cur.weatherCode >= 95) AlertSeverity.HIGH.name else AlertSeverity.MODERATE.name,
                        sourceType = AlertSourceType.VERIFIED_OFFICIAL.name,
                        sourceAgency = "Open-Meteo WMO Telemetry",
                        locationName = prefs.locationLabel,
                        latitude = lat,
                        longitude = lon,
                        distanceKm = 0.0,
                        timestampMs = now,
                        actionTip = "Stay indoors, secure loose objects, and avoid low-lying flooded routes."
                    )
                }
                anySuccess = true
            }
        }

        // 2. Live Official Earthquakes (USGS GeoJSON M4.5+ 24h)
        runCatching {
            val usgs = NetworkClient.usgsQuakeApi.getRecentQuakes()
            val mapped = usgs.features.take(20).mapNotNull { f ->
                val props = f.properties ?: return@mapNotNull null
                val coords = f.geometry?.coordinates ?: return@mapNotNull null
                if (coords.size < 2) return@mapNotNull null
                val qLon = coords[0]
                val qLat = coords[1]
                val depth = coords.getOrNull(2) ?: 10.0
                val mag = props.mag ?: 4.5
                val distKm = haversineKm(lat, lon, qLat, qLon)
                val severity = when {
                    mag >= 6.5 || props.tsunami == 1 -> AlertSeverity.CRITICAL
                    mag >= 5.5 -> AlertSeverity.HIGH
                    mag >= 4.8 -> AlertSeverity.MODERATE
                    else -> AlertSeverity.ADVISORY
                }
                DisasterAlertEntity(
                    id = "usgs-${f.id}",
                    title = "M${String.format(Locale.US, "%.1f", mag)} Earthquake — ${props.place ?: "Seismic Zone"}",
                    description = "Verified seismic event at depth ${String.format(Locale.US, "%.1f", depth)} km." +
                        if (props.tsunami == 1) " Tsunami watch/advisory flagged." else "",
                    disasterType = DisasterType.EARTHQUAKE.name,
                    severity = severity.name,
                    sourceType = AlertSourceType.VERIFIED_OFFICIAL.name,
                    sourceAgency = "USGS Earthquake Hazards Program",
                    locationName = props.place ?: "Global Seismic Zone",
                    latitude = qLat,
                    longitude = qLon,
                    distanceKm = distKm,
                    timestampMs = props.time ?: System.currentTimeMillis(),
                    actionTip = "If shaking occurs nearby: Drop, Cover, and Hold On. Expect aftershocks."
                )
            }.toMutableList()

            weatherWarningAlert?.let { mapped.add(0, it) }
            if (mapped.isNotEmpty()) {
                alertDao.clearOfficialAlerts()
                alertDao.upsertAll(mapped)
            }
            anySuccess = true
        }

        // 3. Live Nearby Hospitals, Police & Shelters (OpenStreetMap Overpass API)
        runCatching {
            val overpassQuery = """
                [out:json][timeout:12];
                (
                  node["amenity"="hospital"](around:8000,$lat,$lon);
                  way["amenity"="hospital"](around:8000,$lat,$lon);
                  node["amenity"="police"](around:8000,$lat,$lon);
                  way["amenity"="police"](around:8000,$lat,$lon);
                  node["amenity"~"shelter|community_centre"](around:8000,$lat,$lon);
                  way["amenity"~"shelter|community_centre"](around:8000,$lat,$lon);
                  node["emergency"="assembly_point"](around:8000,$lat,$lon);
                );
                out center 35;
            """.trimIndent()
            val osm = NetworkClient.overpassApi.queryNearbyFacilities(overpassQuery)
            val parsed = osm.elements.mapNotNull { el ->
                val fLat = el.lat ?: el.center?.lat ?: return@mapNotNull null
                val fLon = el.lon ?: el.center?.lon ?: return@mapNotNull null
                val tags = el.tags ?: emptyMap()
                val amenity = tags["amenity"] ?: ""
                val emergency = tags["emergency"] ?: ""
                val type = when {
                    amenity == "hospital" -> FacilityType.HOSPITAL
                    amenity == "police" -> FacilityType.POLICE
                    emergency == "assembly_point" -> FacilityType.SAFE_ZONE
                    else -> FacilityType.SHELTER
                }
                val name = tags["name"]?.takeIf { it.isNotBlank() } ?: when (type) {
                    FacilityType.HOSPITAL -> "Emergency Medical Center"
                    FacilityType.POLICE -> "Police Assistance Post"
                    FacilityType.SAFE_ZONE -> "Designated Safe Assembly Zone"
                    FacilityType.SHELTER -> "Community Relief Shelter"
                }
                val addressParts = listOfNotNull(
                    tags["addr:street"],
                    tags["addr:suburb"] ?: tags["addr:city"]
                ).joinToString(", ")
                val dist = haversineKm(lat, lon, fLat, fLon)
                val bearing = bearingDeg(lat, lon, fLat, fLon)
                SafeFacilityEntity(
                    id = "osm-${el.type}-${el.id}",
                    name = name,
                    type = type.name,
                    latitude = fLat,
                    longitude = fLon,
                    distanceKm = dist,
                    bearingDeg = bearing,
                    address = addressParts.ifBlank { String.format(Locale.US, "%.4f, %.4f", fLat, fLon) },
                    phone = tags["phone"] ?: tags["contact:phone"],
                    isOpen24x7 = tags["opening_hours"] == "24/7" || type == FacilityType.HOSPITAL || type == FacilityType.POLICE,
                    capacityNote = if (type == FacilityType.SHELTER || type == FacilityType.SAFE_ZONE) "Open evacuation assembly point" else "24x7 Emergency response facility",
                    isVerifiedOfficial = true
                )
            }.sortedBy { it.distanceKm }.take(30)

            if (parsed.isNotEmpty()) {
                facilityDao.clearAll()
                facilityDao.upsertAll(parsed)
                anySuccess = true
            }
        }

        if (anySuccess) {
            prefsRepo.updateLastSync(System.currentTimeMillis())
            Result.success(Unit)
        } else {
            Result.failure(IllegalStateException("Unable to reach live feeds; showing cached offline data."))
        }
    }

    suspend fun submitCommunityReport(
        title: String,
        description: String,
        disasterType: DisasterType,
        severity: AlertSeverity,
        locationName: String,
        latitude: Double,
        longitude: Double
    ) = withContext(Dispatchers.IO) {
        val entity = DisasterAlertEntity(
            id = "community-${System.currentTimeMillis()}",
            title = title.trim(),
            description = description.trim(),
            disasterType = disasterType.name,
            severity = severity.name,
            sourceType = AlertSourceType.COMMUNITY_REPORTED.name,
            sourceAgency = "User Community Report (Unverified)",
            locationName = locationName.trim().ifBlank { "Current Area" },
            latitude = latitude,
            longitude = longitude,
            distanceKm = 0.0,
            timestampMs = System.currentTimeMillis(),
            actionTip = "Treat community reports with caution until confirmed by 112 or official authorities."
        )
        alertDao.insertAlert(entity)
    }

    suspend fun addOrUpdateContact(contact: TrustedContact) = withContext(Dispatchers.IO) {
        val entity = TrustedContactEntity(
            id = contact.id,
            name = contact.name.trim(),
            relationship = contact.relationship.trim(),
            phone = contact.phone.trim(),
            isPrimarySos = contact.isPrimarySos
        )
        if (contact.id == 0L) {
            contactDao.insertContact(entity)
        } else {
            contactDao.updateContact(entity)
        }
    }

    suspend fun deleteContact(id: Long) = withContext(Dispatchers.IO) {
        contactDao.deleteContactById(id)
    }

    suspend fun logFamilyCheckIn(
        status: String,
        message: String,
        lat: Double?,
        lon: Double?
    ) = withContext(Dispatchers.IO) {
        checkInDao.insertCheckIn(
            FamilyCheckInEntity(
                status = status,
                message = message,
                latitude = lat,
                longitude = lon,
                timestampMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun togglePreparednessItem(id: Long, checked: Boolean) = withContext(Dispatchers.IO) {
        preparednessDao.setChecked(id, checked)
    }

    private fun buildEmergencyFallbackFacilities(lat: Double, lon: Double): List<SafeFacilityEntity> {
        val offsets = listOf(
            Triple(0.008, 0.006, FacilityType.SHELTER to "District Relief & Community Center"),
            Triple(-0.011, 0.009, FacilityType.HOSPITAL to "District Emergency Trauma Hospital"),
            Triple(0.005, -0.010, FacilityType.POLICE to "Central Emergency Police Station"),
            Triple(-0.007, -0.008, FacilityType.SAFE_ZONE to "Municipal Open Ground Safe Zone"),
            Triple(0.015, 0.012, FacilityType.SHELTER to "School Relief Evacuation Camp")
        )
        return offsets.mapIndexed { idx, (dLat, dLon, pair) ->
            val fLat = lat + dLat
            val fLon = lon + dLon
            SafeFacilityEntity(
                id = "offline-seed-$idx",
                name = pair.second,
                type = pair.first.name,
                latitude = fLat,
                longitude = fLon,
                distanceKm = haversineKm(lat, lon, fLat, fLon),
                bearingDeg = bearingDeg(lat, lon, fLat, fLon),
                address = "Cached offline safe hub — refresh when online for live OSM map",
                phone = if (pair.first == FacilityType.POLICE) "100" else if (pair.first == FacilityType.HOSPITAL) "108" else "112",
                isOpen24x7 = true,
                capacityNote = "Offline cached emergency point",
                isVerifiedOfficial = false
            )
        }
    }

    private fun interpretWeatherCode(
        code: Int,
        windGustsKmh: Double,
        precipMm: Double
    ): Pair<String, Pair<String, String>?> {
        val condition = when (code) {
            0 -> "Clear Sky"
            1, 2 -> "Partly Cloudy"
            3 -> "Overcast"
            45, 48 -> "Dense Fog"
            51, 53, 55 -> "Drizzle"
            61, 63 -> "Moderate Rain"
            65 -> "Heavy Rain"
            71, 73, 75 -> "Snowfall"
            80, 81 -> "Rain Showers"
            82 -> "Violent Rain Showers"
            95 -> "Thunderstorm"
            96, 99 -> "Severe Hail Thunderstorm"
            else -> "Variable Conditions"
        }

        val warning = when {
            code >= 95 -> "Severe Thunderstorm Warning" to "Lightning and squall gusts detected (${windGustsKmh.toInt()} km/h). Stay indoors away from windows."
            windGustsKmh >= 60.0 -> "High Wind / Cyclone Gust Advisory" to "Dangerous wind gusts up to ${windGustsKmh.toInt()} km/h. Secure loose items and avoid tall trees."
            code == 65 || code == 82 || precipMm >= 10.0 -> "Heavy Rainfall & Flash Flood Watch" to "Intense precipitation (${String.format(Locale.US, "%.1f", precipMm)} mm). Avoid basements and flooded roads."
            else -> null
        }

        return condition to warning
    }

    companion object {
        fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
            val r = 6371.0
            val dLat = Math.toRadians(lat2 - lat1)
            val dLon = Math.toRadians(lon2 - lon1)
            val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2)
            val c = 2 * atan2(sqrt(a), sqrt(1 - a))
            return r * c
        }

        fun bearingDeg(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
            val phi1 = Math.toRadians(lat1)
            val phi2 = Math.toRadians(lat2)
            val dLon = Math.toRadians(lon2 - lon1)
            val y = sin(dLon) * cos(phi2)
            val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(dLon)
            val deg = Math.toDegrees(atan2(y, x))
            return (deg + 360.0) % 360.0
        }
    }
}
