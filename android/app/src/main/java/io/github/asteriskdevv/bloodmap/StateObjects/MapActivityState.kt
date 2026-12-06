package io.github.asteriskdevv.bloodmap.stateObjects

import com.google.android.gms.maps.model.LatLng
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.models.AccountModels
import io.github.asteriskdevv.bloodmap.models.Donation
import io.github.asteriskdevv.bloodmap.models.Marker

data class MapActivityState(
    val state: ViewState = ViewState.IDLE,
    val scheduleVerificationResult: Boolean? = null,
    val scheduleVerificationError: String? = null,
    val getMyAccountResult: Boolean? = null,
    val getMyAccountError: String? = null,
    val getAllMarkersResult: Boolean? = null,
    val getAllMarkersError: String? = null,
    val postDonationResult: Boolean? = null,
    val postDonationError: String? = null,
    val updateMarkerResult: Boolean? = null,
    val updateMarkerError: String? = null,
    val latLngValidationResult: Boolean? = null,
    val latLngValidationError: String? = null,
    val postMarkerResult: Boolean? = null,
    val postMarkerError: String? = null,
    val deleteMarkerResult: Boolean? = null,
    val deleteMarkerError: String? = null,
    val assignMarkerResult: Boolean? = null,
    val assignMarkerError: String? = null,
    val refreshAccountResult: Boolean? = null,
    val refreshAccountError: String? = null,
    val unassignMarkerResult: Boolean? = null,
    val unassignMarkerError: String? = null,
    val modifyShortagesResult: Boolean? = null,
    val modifyShortagesError: String? = null,
    val getMyDonationResult: Boolean? = null,
    val getMyDonationError: String? = null,
    val getAppliedMarkerResult: Boolean? = null,
    val getAppliedMarkerError: String? = null,
    val getAssignedMarkerResult: Boolean? = null,
    val getAssignedMarkerError: String? = null,

    val signedAccount: AccountModels? = null,
    val markers: List<Marker> = emptyList(),
    val appliedMarker: Marker? = null,
    val location: LatLng? = null,
    val assignedMarker: Marker? = null,
    val isMapLoadable: Boolean = false
) : ActivityStates {
    override fun transitionToLoading() : MapActivityState {
        return this.copy(state = ViewState.LOADING)
    }

    override fun resetResults() : MapActivityState {
        return MapActivityState(
            state = state,
            signedAccount = signedAccount,
            markers = markers,
            appliedMarker = appliedMarker,
            location = location,
            assignedMarker = assignedMarker,
            isMapLoadable = isMapLoadable
        )
    }
}