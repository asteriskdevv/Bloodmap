package io.github.asteriskdevv.bloodmap.viewmodels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.asteriskdevv.bloodmap.StateObjects.ReservationActivityState
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.models.AuthRepository
import io.github.asteriskdevv.bloodmap.models.Donation
import io.github.asteriskdevv.bloodmap.models.MapRepository
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class ReservationViewModel @Inject constructor(
    private val mapRepository: MapRepository,
    private val authRepository: AuthRepository
) : ViewModel() {
    private var reservationActivityState = ReservationActivityState()
    var uiState = MutableLiveData<ReservationActivityState>()
    private var reservations: List<Donation>? = null

    fun resetResults() {
        reservationActivityState = ReservationActivityState(
            state = reservationActivityState.state,
            reservations = reservationActivityState.reservations
        )
    }

    fun transitionToLoading() {
        reservationActivityState = reservationActivityState.copy(
            state = ViewState.LOADING
        )
        uiState.value = reservationActivityState
    }

    fun getReservations(id: Long) {
        transitionToLoading()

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
}