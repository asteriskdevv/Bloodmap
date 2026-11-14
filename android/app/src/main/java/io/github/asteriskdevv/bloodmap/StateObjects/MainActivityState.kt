package io.github.asteriskdevv.bloodmap.stateObjects

import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.models.AccountModels
import io.github.asteriskdevv.bloodmap.models.Donation
import io.github.asteriskdevv.bloodmap.models.User

data class MainActivityState(
    val state: ViewState = ViewState.IDLE,
    val getMyAccountResult: Boolean? = null,
    val getMyAccountError: String? = null,
    val getMyDonationResult: Boolean? = null,
    val getMyDonationError: String? = null,
    val postApplicationResult: Boolean? = null,
    val postApplicationError: String? = null,
    val getApplicationsResult: Boolean? = null,
    val getApplicationsError: String? = null,
    val patchApplicationResult: Boolean? = null,
    val patchApplicationError: String? = null,
    val cancelDonationResult: Boolean? = null,
    val cancelDonationError: String? = null,

    val signedAccount: AccountModels? = null,
    val donations: List<Donation>? = null,
    val applications : List<User>? = null
) : ActivityStates {
    override fun transitionToLoading() : MainActivityState {
        return this.copy(state = ViewState.LOADING)
    }

    override fun resetResults() : MainActivityState {
        return MainActivityState(
            state = state,
            signedAccount = signedAccount,
            donations = donations,
            applications = applications
        )
    }
}
