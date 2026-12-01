package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DisasterAlertDao {
    @Query("SELECT * FROM disaster_alerts ORDER BY timestampMs DESC")
    fun observeAlerts(): Flow<List<DisasterAlertEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(alerts: List<DisasterAlertEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: DisasterAlertEntity)

    @Query("DELETE FROM disaster_alerts WHERE sourceType = 'VERIFIED_OFFICIAL'")
    suspend fun clearOfficialAlerts()
}

@Dao
interface WeatherCacheDao {
    @Query("SELECT * FROM weather_cache WHERE id = 1")
    fun observeWeather(): Flow<WeatherCacheEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeather(weather: WeatherCacheEntity)
}

@Dao
interface SafeFacilityDao {
    @Query("SELECT * FROM safe_facilities ORDER BY distanceKm ASC")
    fun observeFacilities(): Flow<List<SafeFacilityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(facilities: List<SafeFacilityEntity>)

    @Query("DELETE FROM safe_facilities")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM safe_facilities")
    suspend fun countFacilities(): Int
}

@Dao
interface TrustedContactDao {
    @Query("SELECT * FROM trusted_contacts ORDER BY isPrimarySos DESC, name ASC")
    fun observeContacts(): Flow<List<TrustedContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: TrustedContactEntity): Long

    @Update
    suspend fun updateContact(contact: TrustedContactEntity)

    @Query("DELETE FROM trusted_contacts WHERE id = :id")
    suspend fun deleteContactById(id: Long)
}

@Dao
interface FamilyCheckInDao {
    @Query("SELECT * FROM family_check_ins ORDER BY timestampMs DESC")
    fun observeCheckIns(): Flow<List<FamilyCheckInEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckIn(checkIn: FamilyCheckInEntity): Long
}

@Dao
interface PreparednessDao {
    @Query("SELECT * FROM preparedness_items ORDER BY category ASC, id ASC")
    fun observeItems(): Flow<List<PreparednessItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<PreparednessItemEntity>)

    @Query("UPDATE preparedness_items SET isChecked = :checked WHERE id = :id")
    suspend fun setChecked(id: Long, checked: Boolean)

    @Query("SELECT COUNT(*) FROM preparedness_items")
    suspend fun countItems(): Int
}
