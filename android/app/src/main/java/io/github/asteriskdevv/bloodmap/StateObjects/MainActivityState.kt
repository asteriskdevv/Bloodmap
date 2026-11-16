package io.github.asteriskdevv.bloodmap.stateObjects

import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.models.AccountModels
import io.github.asteriskdevv.bloodmap.models.Donation
import io.github.asteriskdevv.bloodmap.models.User

data class MainActivityState(
    val state: ViewState = ViewState.IDLE,
    val getMyAccountResult: Boolean? = null,
    val getMyAccountError: String? = null,

    val signedAccount: AccountModels? = null,
) : ActivityStates {
    override fun transitionToLoading() : MainActivityState {
        return this.copy(state = ViewState.LOADING)
    }

    override fun resetResults() : MainActivityState {
        return MainActivityState(
            state = state,
            signedAccount = signedAccount,
        )
    }
}
