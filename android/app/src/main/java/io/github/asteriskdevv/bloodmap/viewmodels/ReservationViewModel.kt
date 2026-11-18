package io.github.asteriskdevv.bloodmap.viewmodels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.asteriskdevv.bloodmap.enums.BloodType
import io.github.asteriskdevv.bloodmap.enums.DonationStatus
import io.github.asteriskdevv.bloodmap.stateObjects.ReservationActivityState
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.models.Donation
import io.github.asteriskdevv.bloodmap.repositories.MapRepository
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class ReservationViewModel @Inject constructor(
    private val mapRepository: MapRepository
) : ViewModel() {
    private var reservationActivityState = ReservationActivityState()
    var uiState = MutableLiveData<ReservationActivityState>()
    private var reservations: List<Donation>? = null

    fun resetResults() {
        reservationActivityState = reservationActivityState.resetResults()
        uiState.value = reservationActivityState
    }

    fun getReservations(id: Long) {
        reservationActivityState = reservationActivityState.transitionToLoading()
        uiState.value = reservationActivityState

        if(id < 0) {
            reservationActivityState = reservationActivityState.copy(
                state = ViewState.IDLE,
                getReservationsResult = false,
                getReservationError = "Invalid marker ID provided"
            )
            uiState.value = reservationActivityState
            return
        }

        mapRepository.getReservations(
            id = id,
            date = LocalDate.now(),
            zone = ZoneId.systemDefault(),
            onFailure = { error ->
                reservationActivityState = reservationActivityState.copy(
                    state = ViewState.IDLE,
                    getReservationsResult = false,
                    getReservationError = error
                )
                uiState.value = reservationActivityState
            },
            onSuccess = { donations ->
                reservations = donations

                reservationActivityState = reservationActivityState.copy(
                    state = ViewState.IDLE,
                    getReservationsResult = true,
                    getReservationError = null,
                    reservations = reservations
                )
                uiState.value = reservationActivityState
            }
        )
    }

    fun modifyReservation(
        id: Long,
        status: DonationStatus,
        type: BloodType,
        donatedAt: Instant
    ) {
        reservationActivityState = reservationActivityState.transitionToLoading()
        uiState.value = reservationActivityState

        mapRepository.modifyReservation(
            id = id,
            status = status,
            type = type,
            donatedAt = donatedAt,
            onFailure = { error ->
                reservationActivityState = reservationActivityState.copy(
                    state = ViewState.IDLE,
                    modifyReservationResult = false,
                    modifyReservationError = error
                )
                uiState.value = reservationActivityState
            },
            onSuccess = { reservation ->
                reservations = reservations?.map {
                    if(it.id == reservation.id) reservation
                    else it
                }
                reservationActivityState = reservationActivityState.copy(
                    state = ViewState.IDLE,
                    modifyReservationResult = true,
                    modifyReservationError = null,
                    reservations = reservations
                )
                uiState.value = reservationActivityState
            }
        )
    }
}