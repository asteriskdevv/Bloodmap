package io.github.asteriskdevv.bloodmap.stateObjects

import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.models.AccountModels
import io.github.asteriskdevv.bloodmap.models.Donation
import io.github.asteriskdevv.bloodmap.models.User

data class MyAccountActivityState(
    val state: ViewState = ViewState.LOADING,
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

    val signedAccount: AccountModels? = null,
    val applications: List<User>? = null,
    val upcomingDonation: Donation? = null
) : ActivityStates {
    override fun transitionToLoading() : MyAccountActivityState {
        return this.copy(state = ViewState.LOADING)
    }

    override fun resetResults() : MyAccountActivityState {
        return MyAccountActivityState(
            state = state,
            signedAccount = signedAccount,
            applications = applications,
            upcomingDonation = upcomingDonation
        )
    }
}
