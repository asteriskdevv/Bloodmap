package io.github.asteriskdevv.bloodmap.viewmodels

import androidx.compose.material3.DatePickerState
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.asteriskdevv.bloodmap.stateObjects.MapActivityState
import io.github.asteriskdevv.bloodmap.enums.BloodType
import io.github.asteriskdevv.bloodmap.enums.DonationStatus
import io.github.asteriskdevv.bloodmap.enums.PeriodType
import io.github.asteriskdevv.bloodmap.enums.Role
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.helpers.LocationProvider
import io.github.asteriskdevv.bloodmap.helpers.isValidLatitude
import io.github.asteriskdevv.bloodmap.helpers.isValidLongitude
import io.github.asteriskdevv.bloodmap.models.Admin
import io.github.asteriskdevv.bloodmap.repositories.AuthRepository
import io.github.asteriskdevv.bloodmap.repositories.MapRepository
import io.github.asteriskdevv.bloodmap.models.Marker
import io.github.asteriskdevv.bloodmap.models.Staff
import io.github.asteriskdevv.bloodmap.models.User
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import javax.inject.Inject

@HiltViewModel
class MapViewModel @Inject constructor(
    private val mapRepository: MapRepository,
    private val authRepository: AuthRepository,
    private val locationProvider: LocationProvider
) : ViewModel() {
    private var mapActivityState = MapActivityState()
    var uiState = MutableLiveData<MapActivityState>()

    fun clearCache() {
        authRepository.clearAllCaches()
    }

    fun resetResults() {
        mapActivityState = mapActivityState.resetResults()
        uiState.value = mapActivityState
    }

    fun prepareMap(isRedirected: Boolean) {
        mapActivityState = mapActivityState.transitionToLoading()
        uiState.value = mapActivityState

        getMyAccount { result ->
            if(!result) return@getMyAccount
            getAllMarkers {
                locationProvider.getLocation { location ->
                    val account = mapActivityState.signedAccount
                    when(account) {
                        is User -> {
                            if(isRedirected) getMyDonation(
                                onFailure = {
                                    mapActivityState = mapActivityState.copy(
                                        state = ViewState.IDLE,
                                        location = location,
                                        isMapLoadable = true
                                    )
                                    uiState.value = mapActivityState
                                },
                                onResponse = { appliedMarker ->
                                    mapActivityState = mapActivityState.copy(
                                        state = ViewState.IDLE,
                                        location = location,
                                        getAppliedMarkerResult = if(appliedMarker != null) true else false,
                                        getAppliedMarkerError = if(appliedMarker != null) null else "No reservation was found",
                                        isMapLoadable = true
                                    )
                                    uiState.value = mapActivityState
                                }
                            )else {
                                mapActivityState = mapActivityState.copy(
                                    state = ViewState.IDLE,
                                    location = location,
                                    isMapLoadable = true
                                )
                                uiState.value = mapActivityState
                            }
                        }
                        is Staff -> {
                            val assignedMarker = mapActivityState.markers.firstOrNull { it.name == account.assignedMarkerName }
                            if(isRedirected) {
                                mapActivityState = mapActivityState.copy(
                                    state = ViewState.IDLE,
                                    location = location,
                                    getAssignedMarkerResult = if(assignedMarker != null) true else false,
                                    getAssignedMarkerError = if(assignedMarker != null) null else "No assigned marker was found",
                                    assignedMarker = assignedMarker,
                                    isMapLoadable = true
                                )
                                uiState.value = mapActivityState
                            } else {
                                mapActivityState = mapActivityState.copy(
                                    state = ViewState.IDLE,
                                    location = location,
                                    isMapLoadable = true
                                )
                                uiState.value = mapActivityState
                            }
                        }
                        is Admin -> {
                            mapActivityState = mapActivityState.copy(
                                state = ViewState.IDLE,
                                location = location,
                                isMapLoadable = true
                            )
                            uiState.value = mapActivityState
                        }
                        else -> { }
                    }
                }
            }
        }
    }

    fun getMyAccount(
        onComplete: ((Boolean) -> Unit)? = null
    ) {
        mapActivityState = mapActivityState.transitionToLoading()
        uiState.value = mapActivityState

        authRepository.getMyAccount(
            onFailure = { error ->
                mapActivityState = mapActivityState.copy(
                    getMyAccountResult = false,
                    getMyAccountError = "$error. Please reopen the map.",
                    signedAccount = null
                )
                uiState.value = mapActivityState
                if(onComplete != null) onComplete(false)
            },
            onSuccess = { account ->
                mapActivityState = mapActivityState.copy(
                    getMyAccountResult = true,
                    getMyAccountError = null,
                    signedAccount = account.toModels()
                )
                uiState.value = mapActivityState
                if(onComplete != null) onComplete(true)
            }
        )
    }
    fun getAllMarkers(
        filter: Set<BloodType>? = null,
        onComplete: (() -> Unit)? = null
    ) {
        val mapLoaded = mapActivityState.isMapLoadable
        if(mapLoaded) {
            mapActivityState = mapActivityState.transitionToLoading()
            uiState.value = mapActivityState
        }

        mapRepository.getAllMarkers(
            filter = filter,
            onFailure = { error ->
                mapActivityState = mapActivityState.copy(
                    state = if(mapLoaded) ViewState.IDLE else ViewState.LOADING,
                    getAllMarkersResult = false,
                    getAllMarkersError = error,
                )
                uiState.value = mapActivityState
                if(onComplete != null) onComplete()
            },
            onSuccess = { markers ->
                mapActivityState = mapActivityState.copy(
                    state = if(mapLoaded) ViewState.IDLE else ViewState.LOADING,
                    getAllMarkersResult = true,
                    getAllMarkersError = null,
                    markers = markers
                )
                uiState.value = mapActivityState
                if(onComplete != null) onComplete()
            }
        )
    }

    fun applyDonation(
        id: Long,
        date: DatePickerState,
        hourField: String,
        minuteField: String,
        period: PeriodType
    ) {
        mapActivityState = mapActivityState.transitionToLoading()
        uiState.value = mapActivityState

        var scheduledAt: Instant? = null
        val dateMillis = date.selectedDateMillis
        if(dateMillis == null) {
            mapActivityState = mapActivityState.copy(
                state = ViewState.IDLE,
                scheduleVerificationResult = false,
                scheduleVerificationError = "Invalid date is provided"
            )
            uiState.value = mapActivityState
            return
        }

        var hour = hourField.toIntOrNull()
        var minute = minuteField.toIntOrNull()
        if(hour == null || minute == null) {
            mapActivityState = mapActivityState.copy(
                state = ViewState.IDLE,
                scheduleVerificationResult = false,
                scheduleVerificationError = "Invalid time is provided"
            )
            uiState.value = mapActivityState
            return
        }

        if(hour > 11 || minute > 59 || hour < 0 || minute < 0) {
            mapActivityState = mapActivityState.copy(
                state = ViewState.IDLE,
                scheduleVerificationResult = false,
                scheduleVerificationError = "Hour must be between 0~11 and minute must be 0~59"
            )
            uiState.value = mapActivityState
            return
        }

        if(period == PeriodType.PM) hour += 12

        val instantDate = Instant.ofEpochMilli(dateMillis)
        val localDate = instantDate.atZone(ZoneOffset.UTC).toLocalDate()
        scheduledAt = localDate.atTime(hour, minute).atZone(ZoneId.systemDefault()).toInstant()

        if(scheduledAt < Instant.now()) {
            mapActivityState = mapActivityState.copy(
                state = ViewState.IDLE,
                scheduleVerificationResult = false,
                scheduleVerificationError = "Scheduled time must be future than current time"
            )
            uiState.value = mapActivityState
            return
        }

        mapRepository.applyDonation(
            id = id,
            scheduledAt = scheduledAt,
            onFailure = { error ->
                mapActivityState = mapActivityState.copy(
                    state = ViewState.IDLE,
                    postDonationResult = false,
                    postDonationError = error
                )
                uiState.value = mapActivityState
            },
            onSuccess = {
                mapActivityState = mapActivityState.copy(
                    state = ViewState.IDLE,
                    postDonationResult = true,
                    postDonationError = null
                )
                uiState.value = mapActivityState
            }
        )
    }

    fun validateLatLng(lat: Double?, lng: Double?) : Boolean {
        if(lat == null || lng == null) {
            mapActivityState = mapActivityState.copy(
                state = ViewState.IDLE,
                latLngValidationResult = false,
                latLngValidationError = "Latitude or Longitude is not a numerical value"
            )
            uiState.value = mapActivityState
            return false
        }

        if(!lat.isValidLatitude() || !lng.isValidLongitude()) {
            mapActivityState = mapActivityState.copy(
                state = ViewState.IDLE,
                latLngValidationResult = false,
                latLngValidationError = "Latitude or Longitude is not in valid range"
            )
            uiState.value = mapActivityState
            return false
        }

        return true
    }

    fun postMarker(name: String, lat: Double?, lng: Double?) {
        mapActivityState = mapActivityState.transitionToLoading()
        uiState.value = mapActivityState

        if(!validateLatLng(lat, lng)) return

        mapRepository.createMarker(
            name = name,
            lat = lat!!,
            lng = lng!!,
            onFailure = { error ->
                mapActivityState = mapActivityState.copy(
                    state = ViewState.IDLE,
                    postMarkerResult = false,
                    postMarkerError = error
                )
                uiState.value = mapActivityState
            },
            onSuccess = { marker ->
                mapActivityState = mapActivityState.copy(
                    state = ViewState.IDLE,
                    postMarkerResult = true,
                    postMarkerError = null,
                    markers = mapActivityState.markers.plus(marker)
                )
                uiState.value = mapActivityState
            }
        )
    }

    fun updateMarker(id: Long, name: String, lat: Double?, lng: Double?) {
        mapActivityState = mapActivityState.transitionToLoading()
        uiState.value = mapActivityState

        if(!validateLatLng(lat, lng)) return

        mapRepository.updateMarker(
            id = id,
            name = name,
            lat = lat!!,
            lng = lng!!,
            onFailure = { error ->
                mapActivityState = mapActivityState.copy(
                    state = ViewState.IDLE,
                    updateMarkerResult = false,
                    updateMarkerError = error
                )
                uiState.value = mapActivityState
            },
            onSuccess = { updatedMarker ->
                val updatedMarkersList = mapActivityState.markers.map { marker ->
                    if(marker.id == updatedMarker.id) updatedMarker
                    else marker
                }

                mapActivityState = mapActivityState.copy(
                    state = ViewState.IDLE,
                    updateMarkerResult = true,
                    updateMarkerError = null,
                    markers = updatedMarkersList
                )
                uiState.value = mapActivityState
            }
        )
    }

    fun deleteMarker(id: Long) {
        mapActivityState = mapActivityState.transitionToLoading()
        uiState.value = mapActivityState

        mapRepository.deleteMarker(
            id = id,
            onFailure = { error ->
                mapActivityState = mapActivityState.copy(
                    state = ViewState.IDLE,
                    deleteMarkerResult = false,
                    deleteMarkerError = error
                )
                uiState.value = mapActivityState
            },
            onSuccess = {
                val updatedMarkersList = mapActivityState.markers.filterNot { it.id == id }

                mapActivityState = mapActivityState.copy(
                    state = ViewState.IDLE,
                    deleteMarkerResult = true,
                    deleteMarkerError = null,
                    markers = updatedMarkersList
                )
                uiState.value = mapActivityState
            }
        )
    }

    fun assignMarker(id: Long) {
        mapActivityState = mapActivityState.transitionToLoading()
        uiState.value = mapActivityState

        mapRepository.assignMarker(
            id = id,
            onFailure = { error ->
                mapActivityState = mapActivityState.copy(
                    state = ViewState.IDLE,
                    assignMarkerResult = false,
                    assignMarkerError = error
                )
                uiState.value = mapActivityState
            },
            onSuccess = {
                authRepository.clearAccountCache()
                getMyAccount {
                    mapActivityState = mapActivityState.copy(
                        state = ViewState.IDLE,
                        assignMarkerResult = true,
                        assignMarkerError = null
                    )
                    uiState.value = mapActivityState
                }
            }
        )
    }

    fun unassignMarker() {
        mapActivityState = mapActivityState.transitionToLoading()
        uiState.value = mapActivityState

        mapRepository.unassignMarker(
            onFailure = { error ->
                mapActivityState = mapActivityState.copy(
                    state = ViewState.IDLE,
                    unassignMarkerResult = false,
                    unassignMarkerError = error
                )
                uiState.value = mapActivityState
            },
            onSuccess = {
                authRepository.clearAccountCache()
                getMyAccount {
                    mapActivityState = mapActivityState.copy(
                        state = ViewState.IDLE,
                        unassignMarkerResult = true,
                        unassignMarkerError = null
                    )
                    uiState.value = mapActivityState
                }
            }
        )
    }

    fun modifyShortages(id: Long, shortages: Set<BloodType>) {
        mapActivityState = mapActivityState.transitionToLoading()
        uiState.value = mapActivityState

        mapRepository.modifyShortages(
            id = id,
            shortages = shortages,
            onFailure = { error ->
                mapActivityState = mapActivityState.copy(
                    state = ViewState.IDLE,
                    modifyShortagesResult = false,
                    modifyShortagesError = error
                )
                uiState.value = mapActivityState
            },
            onSuccess = {
                val updatedMarkersList = mapActivityState.markers.map { marker ->
                    if(marker.id == id) Marker(marker.id, marker.name, marker.lat, marker.lng, shortages)
                    else marker
                }

                mapActivityState = mapActivityState.copy(
                    state = ViewState.IDLE,
                    modifyShortagesResult = true,
                    modifyShortagesError = null,
                    markers = updatedMarkersList
                )
                uiState.value = mapActivityState
            }
        )
    }

    fun getMyDonation(
        onFailure: () -> Unit,
        onResponse: (Marker?) -> Unit
    ) {
        mapActivityState = mapActivityState.transitionToLoading()
        uiState.value = mapActivityState

        authRepository.getMyDonations(
            onFailure = { error ->
                mapActivityState = mapActivityState.copy(
                    state = ViewState.IDLE,
                    getMyDonationResult = false,
                    getMyDonationError = error,
                    appliedMarker = null
                )
                uiState.value = mapActivityState
                onFailure()
            },
            onSuccess = { donations ->
                val upcomingDonation = donations.firstOrNull() { donation ->
                    donation.donationStatus == DonationStatus.PENDING &&
                            donation.scheduledAt > Instant.now()
                }
                val appliedMarker = mapActivityState.markers.firstOrNull() {
                    it.id == upcomingDonation?.markerId
                }
                mapActivityState = mapActivityState.copy(
                    state = ViewState.IDLE,
                    getMyDonationResult = true,
                    getMyDonationError = null,
                    appliedMarker = appliedMarker
                )
                uiState.value = mapActivityState
                onResponse(appliedMarker)
            }
        )
    }
}