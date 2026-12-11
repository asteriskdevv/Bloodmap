package io.github.asteriskdevv.bloodmap.stateObjects

import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.models.Donation

data class ReservationActivityState(
    val state: ViewState? = null,
    val getReservationsResult: Boolean? = null,
    val getReservationError: String? = null,
    val modifyReservationResult: Boolean? = null,
    val modifyReservationError: String? = null,

    val reservations: List<Donation> = emptyList()
) : ActivityStates {
    override fun transitionToLoading() : ReservationActivityState {
        return this.copy(state = ViewState.LOADING)
    }

    override fun resetResults() : ReservationActivityState {
        return ReservationActivityState(
            state = state,
            reservations = reservations
        )
    }
}
