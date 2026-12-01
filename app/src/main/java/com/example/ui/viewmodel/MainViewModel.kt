package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.OfflineGuideCatalog
import com.example.data.local.UserPrefs
import com.example.data.model.AlertSeverity
import com.example.data.model.AlertSourceType
import com.example.data.model.DisasterAlert
import com.example.data.model.DisasterGuide
import com.example.data.model.DisasterType
import com.example.data.model.EmergencyNumber
import com.example.data.model.FacilityType
import com.example.data.model.FamilyCheckIn
import com.example.data.model.FirstAidTopic
import com.example.data.model.PreparednessItem
import com.example.data.model.SafeFacility
import com.example.data.model.TrustedContact
import com.example.data.model.WeatherInfo
import com.example.data.repository.DisasterShieldRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

enum class AlertFilter(val label: String) {
    ALL("All Alerts"),
    OFFICIAL_ONLY("Verified Official"),
    COMMUNITY_ONLY("Community Reports"),
    EARTHQUAKES("Earthquakes"),
    WEATHER("Weather & Floods")
}

enum class MapFilter(val label: String) {
    ALL("All"),
    SHELTERS("Shelters"),
    HOSPITALS("Hospitals"),
    POLICE("Police"),
    HAZARDS("Hazards")
}

data class MainUiState(
    val userPrefs: UserPrefs = UserPrefs(),
    val isNetworkConnected: Boolean = true,
    val isRefreshing: Boolean = false,
    val syncStatusMessage: String? = null,
    val weather: WeatherInfo? = null,
    val alerts: List<DisasterAlert> = emptyList(),
    val alertFilter: AlertFilter = AlertFilter.ALL,
    val facilities: List<SafeFacility> = emptyList(),
    val mapFilter: MapFilter = MapFilter.ALL,
    val selectedFacilityId: String? = null,
    val selectedAlertIdOnMap: String? = null,
    val emergencyNumbers: List<EmergencyNumber> = OfflineGuideCatalog.emergencyNumbers,
    val trustedContacts: List<TrustedContact> = emptyList(),
    val familyCheckIns: List<FamilyCheckIn> = emptyList(),
    val disasterGuides: List<DisasterGuide> = OfflineGuideCatalog.disasterGuides,
    val firstAidTopics: List<FirstAidTopic> = OfflineGuideCatalog.firstAidTopics,
    val preparednessItems: List<PreparednessItem> = emptyList(),
    val guideSearchQuery: String = "",
    val showSosModal: Boolean = false,
    val isSosBeaconActive: Boolean = false,
    val locationPermissionGranted: Boolean = false
) {
    val isEffectiveOffline: Boolean
        get() = userPrefs.offlineModeEnabled || !isNetworkConnected

    val filteredAlerts: List<DisasterAlert>
        get() = alerts.filter { alert ->
            when (alertFilter) {
                AlertFilter.ALL -> true
                AlertFilter.OFFICIAL_ONLY -> alert.sourceType == AlertSourceType.VERIFIED_OFFICIAL
                AlertFilter.COMMUNITY_ONLY -> alert.sourceType == AlertSourceType.COMMUNITY_REPORTED
                AlertFilter.EARTHQUAKES -> alert.disasterType == DisasterType.EARTHQUAKE
                AlertFilter.WEATHER -> alert.disasterType != DisasterType.EARTHQUAKE
            }
        }

    val filteredFacilities: List<SafeFacility>
        get() = facilities.filter { f ->
            when (mapFilter) {
                MapFilter.ALL -> true
                MapFilter.SHELTERS -> f.type == FacilityType.SHELTER || f.type == FacilityType.SAFE_ZONE
                MapFilter.HOSPITALS -> f.type == FacilityType.HOSPITAL
                MapFilter.POLICE -> f.type == FacilityType.POLICE
                MapFilter.HAZARDS -> false
            }
        }

    val selectedFacility: SafeFacility?
        get() = facilities.firstOrNull { it.id == selectedFacilityId }
            ?: filteredFacilities.firstOrNull()

    val officialAlertCount: Int
        get() = alerts.count { it.sourceType == AlertSourceType.VERIFIED_OFFICIAL }

    val communityReportCount: Int
        get() = alerts.count { it.sourceType == AlertSourceType.COMMUNITY_REPORTED }
}

private data class LocalControlState(
    val isRefreshing: Boolean = false,
    val syncStatusMessage: String? = null,
    val alertFilter: AlertFilter = AlertFilter.ALL,
    val mapFilter: MapFilter = MapFilter.ALL,
    val selectedFacilityId: String? = null,
    val selectedAlertIdOnMap: String? = null,
    val guideSearchQuery: String = "",
    val showSosModal: Boolean = false,
    val isSosBeaconActive: Boolean = false,
    val locationPermissionGranted: Boolean = false
)

class MainViewModel(
    private val repository: DisasterShieldRepository
) : ViewModel() {

    private val controlState = MutableStateFlow(LocalControlState())

    private val coreDataFlow = combine(
        repository.userPrefs,
        repository.observeNetworkConnectivity(),
        repository.weatherFlow,
        repository.alertsFlow,
        repository.facilitiesFlow
    ) { prefs, connected, weather, alerts, facilities ->
        CoreBundle(prefs, connected, weather, alerts, facilities)
    }

    private val familyAndKitFlow = combine(
        repository.trustedContactsFlow,
        repository.familyCheckInsFlow,
        repository.preparednessFlow
    ) { contacts, checkIns, items ->
        Triple(contacts, checkIns, items)
    }

    val uiState: StateFlow<MainUiState> = combine(
        coreDataFlow,
        familyAndKitFlow,
        controlState
    ) { core, family, ctrl ->
        val effectiveOffline = core.prefs.offlineModeEnabled || !core.connected
        val adaptedWeather = core.weather?.copy(isCachedOffline = effectiveOffline)
        MainUiState(
            userPrefs = core.prefs,
            isNetworkConnected = core.connected,
            isRefreshing = ctrl.isRefreshing,
            syncStatusMessage = ctrl.syncStatusMessage,
            weather = adaptedWeather,
            alerts = core.alerts,
            alertFilter = ctrl.alertFilter,
            facilities = core.facilities,
            mapFilter = ctrl.mapFilter,
            selectedFacilityId = ctrl.selectedFacilityId,
            selectedAlertIdOnMap = ctrl.selectedAlertIdOnMap,
            trustedContacts = family.first,
            familyCheckIns = family.second,
            preparednessItems = family.third,
            guideSearchQuery = ctrl.guideSearchQuery,
            showSosModal = ctrl.showSosModal,
            isSosBeaconActive = ctrl.isSosBeaconActive,
            locationPermissionGranted = ctrl.locationPermissionGranted
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureOfflineSeeds()
            refreshData()
        }
    }

    fun onLocationPermissionResult(granted: Boolean) {
        controlState.update { it.copy(locationPermissionGranted = granted) }
        if (granted) {
            viewModelScope.launch {
                val updated = repository.fetchLiveLocation()
                if (updated) {
                    refreshData()
                }
            }
        }
    }

    fun refreshData() {
        viewModelScope.launch {
            if (uiState.value.userPrefs.offlineModeEnabled) {
                controlState.update {
                    it.copy(
                        isRefreshing = false,
                        syncStatusMessage = "Offline Mode active — using cached local guides & alerts"
                    )
                }
                return@launch
            }
            controlState.update { it.copy(isRefreshing = true, syncStatusMessage = null) }
            if (controlState.value.locationPermissionGranted) {
                repository.fetchLiveLocation()
            }
            val result = repository.refreshAllLiveData()
            controlState.update {
                it.copy(
                    isRefreshing = false,
                    syncStatusMessage = if (result.isSuccess) null else result.exceptionOrNull()?.message
                )
            }
        }
    }

    fun toggleOfflineMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.setOfflineMode(enabled)
            if (!enabled) {
                refreshData()
            }
        }
    }

    fun setAlertFilter(filter: AlertFilter) {
        controlState.update { it.copy(alertFilter = filter) }
    }

    fun setMapFilter(filter: MapFilter) {
        controlState.update { it.copy(mapFilter = filter) }
    }

    fun selectFacility(facilityId: String?) {
        controlState.update { it.copy(selectedFacilityId = facilityId, selectedAlertIdOnMap = null) }
    }

    fun selectAlertOnMap(alertId: String?) {
        controlState.update { it.copy(selectedAlertIdOnMap = alertId, selectedFacilityId = null) }
    }

    fun setGuideSearchQuery(query: String) {
        controlState.update { it.copy(guideSearchQuery = query) }
    }

    fun openSosModal() {
        controlState.update { it.copy(showSosModal = true) }
    }

    fun dismissSosModal() {
        controlState.update { it.copy(showSosModal = false, isSosBeaconActive = false) }
    }

    fun toggleSosBeacon() {
        controlState.update { it.copy(isSosBeaconActive = !it.isSosBeaconActive) }
    }

    fun clearSyncMessage() {
        controlState.update { it.copy(syncStatusMessage = null) }
    }

    fun submitCommunityReport(
        title: String,
        description: String,
        disasterType: DisasterType,
        severity: AlertSeverity,
        locationName: String
    ) {
        val prefs = uiState.value.userPrefs
        viewModelScope.launch {
            repository.submitCommunityReport(
                title = title,
                description = description,
                disasterType = disasterType,
                severity = severity,
                locationName = locationName.ifBlank { prefs.locationLabel },
                latitude = prefs.latitude,
                longitude = prefs.longitude
            )
        }
    }

    fun saveTrustedContact(contact: TrustedContact) {
        viewModelScope.launch {
            repository.addOrUpdateContact(contact)
        }
    }

    fun deleteTrustedContact(id: Long) {
        viewModelScope.launch {
            repository.deleteContact(id)
        }
    }

    fun logFamilyCheckIn(status: String, message: String) {
        val prefs = uiState.value.userPrefs
        viewModelScope.launch {
            repository.logFamilyCheckIn(
                status = status,
                message = message,
                lat = prefs.latitude,
                lon = prefs.longitude
            )
        }
    }

    fun togglePreparednessItem(id: Long, checked: Boolean) {
        viewModelScope.launch {
            repository.togglePreparednessItem(id, checked)
        }
    }

    fun buildSosShareMessage(): String {
        val prefs = uiState.value.userPrefs
        val coords = String.format(Locale.US, "%.5f, %.5f", prefs.latitude, prefs.longitude)
        val mapsLink = "https://maps.google.com/?q=${prefs.latitude},${prefs.longitude}"
        return "EMERGENCY SOS from Disaster Shield! I need urgent assistance near ${prefs.locationLabel} ($coords). Live GPS Map: $mapsLink"
    }

    fun buildSafeCheckInShareMessage(): String {
        val prefs = uiState.value.userPrefs
        val coords = String.format(Locale.US, "%.5f, %.5f", prefs.latitude, prefs.longitude)
        val mapsLink = "https://maps.google.com/?q=${prefs.latitude},${prefs.longitude}"
        return "Disaster Shield Family Safety Update: I AM SAFE near ${prefs.locationLabel} ($coords). Location: $mapsLink"
    }

    private data class CoreBundle(
        val prefs: UserPrefs,
        val connected: Boolean,
        val weather: WeatherInfo?,
        val alerts: List<DisasterAlert>,
        val facilities: List<SafeFacility>
    )

    class Factory(private val repository: DisasterShieldRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository) as T
        }
    }
}
