package io.github.asteriskdevv.bloodmap.stateObjects

import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.models.Donation

data class DonationHistoryActivityState(
    val state: ViewState = ViewState.LOADING,
    val getMyDonationResult: Boolean? = null,
    val getMyDonationError: String? = null,
    val cancelDonationResult: Boolean? = null,
    val cancelDonationError: String? = null,

    val donations: List<Donation> = emptyList()
) : ActivityStates {
    override fun transitionToLoading() : DonationHistoryActivityState {
        return this.copy(state = ViewState.LOADING)
    }

    override fun resetResults() : DonationHistoryActivityState {
        return DonationHistoryActivityState(
            state = state,
            donations = donations
        )
    }
}
