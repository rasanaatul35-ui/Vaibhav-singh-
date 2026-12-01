package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.AlertSeverity
import com.example.data.model.AlertSourceType
import com.example.data.model.DisasterAlert
import com.example.data.model.DisasterType
import com.example.data.model.FacilityType
import com.example.data.model.FamilyCheckIn
import com.example.data.model.PreparednessItem
import com.example.data.model.SafeFacility
import com.example.data.model.TrustedContact

@Entity(tableName = "disaster_alerts")
data class DisasterAlertEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val disasterType: String,
    val severity: String,
    val sourceType: String,
    val sourceAgency: String,
    val locationName: String,
    val latitude: Double,
    val longitude: Double,
    val distanceKm: Double?,
    val timestampMs: Long,
    val actionTip: String
) {
    fun toDomain(): DisasterAlert = DisasterAlert(
        id = id,
        title = title,
        description = description,
        disasterType = runCatching { DisasterType.valueOf(disasterType) }.getOrDefault(DisasterType.EARTHQUAKE),
        severity = runCatching { AlertSeverity.valueOf(severity) }.getOrDefault(AlertSeverity.MODERATE),
        sourceType = runCatching { AlertSourceType.valueOf(sourceType) }.getOrDefault(AlertSourceType.VERIFIED_OFFICIAL),
        sourceAgency = sourceAgency,
        locationName = locationName,
        latitude = latitude,
        longitude = longitude,
        distanceKm = distanceKm,
        timestampMs = timestampMs,
        actionTip = actionTip
    )
}

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    @PrimaryKey val id: Int = 1,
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
    val forecastJson: String,
    val updatedAtMs: Long
)

@Entity(tableName = "safe_facilities")
data class SafeFacilityEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String,
    val latitude: Double,
    val longitude: Double,
    val distanceKm: Double,
    val bearingDeg: Double,
    val address: String,
    val phone: String?,
    val isOpen24x7: Boolean,
    val capacityNote: String,
    val isVerifiedOfficial: Boolean
) {
    fun toDomain(): SafeFacility = SafeFacility(
        id = id,
        name = name,
        type = runCatching { FacilityType.valueOf(type) }.getOrDefault(FacilityType.SHELTER),
        latitude = latitude,
        longitude = longitude,
        distanceKm = distanceKm,
        bearingDeg = bearingDeg,
        address = address,
        phone = phone,
        isOpen24x7 = isOpen24x7,
        capacityNote = capacityNote,
        isVerifiedOfficial = isVerifiedOfficial
    )
}

@Entity(tableName = "trusted_contacts")
data class TrustedContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val relationship: String,
    val phone: String,
    val isPrimarySos: Boolean = true
) {
    fun toDomain(): TrustedContact = TrustedContact(
        id = id,
        name = name,
        relationship = relationship,
        phone = phone,
        isPrimarySos = isPrimarySos
    )
}

@Entity(tableName = "family_check_ins")
data class FamilyCheckInEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val status: String,
    val message: String,
    val latitude: Double?,
    val longitude: Double?,
    val timestampMs: Long
) {
    fun toDomain(): FamilyCheckIn = FamilyCheckIn(
        id = id,
        status = status,
        message = message,
        latitude = latitude,
        longitude = longitude,
        timestampMs = timestampMs
    )
}

@Entity(tableName = "preparedness_items")
data class PreparednessItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val title: String,
    val detail: String,
    val isChecked: Boolean = false
) {
    fun toDomain(): PreparednessItem = PreparednessItem(
        id = id,
        category = category,
        title = title,
        detail = detail,
        isChecked = isChecked
    )
}
