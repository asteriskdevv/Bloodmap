package io.github.asteriskdevv.bloodmap.StateObjects

import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.models.Donation

data class ReservationActivityState(
    val state: ViewState? = null,
    val getReservationsResult: Boolean? = null,
    val getReservationError: String? = null,

    val reservations: List<Donation>? = null
)
