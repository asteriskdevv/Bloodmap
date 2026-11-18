package io.github.asteriskdevv.bloodmap.viewmodels

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.asteriskdevv.bloodmap.enums.BloodType
import io.github.asteriskdevv.bloodmap.enums.DonationStatus
import io.github.asteriskdevv.bloodmap.enums.PeriodType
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
        hourField: String,
        minuteField: String,
        period: PeriodType
    ) {
        var bloodType: BloodType? = null
        var donatedAt: Instant? = null

        reservationActivityState = reservationActivityState.transitionToLoading()
        uiState.value = reservationActivityState

        if(status == DonationStatus.PENDING) {
            reservationActivityState = reservationActivityState.copy(
                state = ViewState.IDLE,
                modifyReservationResult = false,
                modifyReservationError = "status cannot be PENDING"
            )
            uiState.value = reservationActivityState
            return
        }

        if(status == DonationStatus.DONE) {
            bloodType = type
            var hour = hourField.toIntOrNull()
            val minute = minuteField.toIntOrNull()
            if(hour == null || minute == null || hour > 11 || minute > 59 || hour < 0 || minute < 0) {
                reservationActivityState = reservationActivityState.copy(
                    state = ViewState.IDLE,
                    modifyReservationResult = false,
                    modifyReservationError = "selected time is not integer or our of range. Enter time between 0:00 ~ 11:59"
                )
                uiState.value = reservationActivityState
                return
            }

            if(period == PeriodType.PM) hour += 12

            val localDate = LocalDate.now(ZoneId.systemDefault())
            donatedAt = localDate.atTime(hour, minute).atZone(ZoneId.systemDefault()).toInstant()
        }

        mapRepository.modifyReservation(
            id = id,
            status = status,
            type = bloodType,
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