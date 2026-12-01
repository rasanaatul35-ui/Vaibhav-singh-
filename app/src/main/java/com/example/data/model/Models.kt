package com.example.data.model

enum class DisasterType(val label: String) {
    EARTHQUAKE("Earthquake"),
    FLOOD("Flood"),
    CYCLONE("Cyclone & Storm"),
    LANDSLIDE("Landslide"),
    FOREST_FIRE("Forest Fire"),
    HEAVY_RAIN("Heavy Rainfall")
}

enum class AlertSeverity(val label: String, val priority: Int) {
    CRITICAL("CRITICAL", 4),
    HIGH("HIGH", 3),
    MODERATE("MODERATE", 2),
    ADVISORY("ADVISORY", 1)
}

enum class AlertSourceType(val badgeLabel: String) {
    VERIFIED_OFFICIAL("VERIFIED OFFICIAL"),
    COMMUNITY_REPORTED("COMMUNITY REPORT • UNVERIFIED")
}

data class DisasterAlert(
    val id: String,
    val title: String,
    val description: String,
    val disasterType: DisasterType,
    val severity: AlertSeverity,
    val sourceType: AlertSourceType,
    val sourceAgency: String,
    val locationName: String,
    val latitude: Double,
    val longitude: Double,
    val distanceKm: Double?,
    val timestampMs: Long,
    val actionTip: String
)

data class WeatherForecastDay(
    val dateLabel: String,
    val weatherCode: Int,
    val conditionLabel: String,
    val tempMaxC: Double,
    val tempMinC: Double,
    val precipMm: Double
)

data class WeatherInfo(
    val locationLabel: String,
    val temperatureC: Double,
    val apparentTempC: Double,
    val humidityPct: Int,
    val windSpeedKmh: Double,
    val windGustsKmh: Double,
    val precipitationMm: Double,
    val weatherCode: Int,
    val conditionLabel: String,
    val severeWarningTitle: String?,
    val severeWarningDetail: String?,
    val forecastDays: List<WeatherForecastDay>,
    val updatedAtMs: Long,
    val isCachedOffline: Boolean
)

enum class FacilityType(val label: String) {
    SHELTER("Relief Shelter"),
    HOSPITAL("Hospital"),
    POLICE("Police Station"),
    SAFE_ZONE("Safe Zone")
}

data class SafeFacility(
    val id: String,
    val name: String,
    val type: FacilityType,
    val latitude: Double,
    val longitude: Double,
    val distanceKm: Double,
    val bearingDeg: Double,
    val address: String,
    val phone: String?,
    val isOpen24x7: Boolean,
    val capacityNote: String,
    val isVerifiedOfficial: Boolean
)

data class EmergencyNumber(
    val id: String,
    val number: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val isPrimary: Boolean = false
)

data class TrustedContact(
    val id: Long = 0,
    val name: String,
    val relationship: String,
    val phone: String,
    val isPrimarySos: Boolean = true
)

data class FamilyCheckIn(
    val id: Long = 0,
    val status: String,
    val message: String,
    val latitude: Double?,
    val longitude: Double?,
    val timestampMs: Long
)

data class DisasterGuide(
    val type: DisasterType,
    val headline: String,
    val riskSummary: String,
    val beforeSteps: List<String>,
    val duringSteps: List<String>,
    val afterSteps: List<String>,
    val avoidList: List<String>
)

data class FirstAidTopic(
    val id: String,
    val title: String,
    val urgency: String,
    val summary: String,
    val steps: List<String>,
    val doNotDo: List<String>
)

data class PreparednessItem(
    val id: Long = 0,
    val category: String,
    val title: String,
    val detail: String,
    val isChecked: Boolean = false
)
