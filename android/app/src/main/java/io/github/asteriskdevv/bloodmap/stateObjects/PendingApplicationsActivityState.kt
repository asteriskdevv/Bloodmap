package io.github.asteriskdevv.bloodmap.stateObjects

import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.models.User

data class PendingApplicationsActivityState(
    val state: ViewState = ViewState.LOADING,
    val getApplicationsResult: Boolean? = null,
    val getApplicationsError: String? = null,
    val patchApplicationResult: Boolean? = null,
    val patchApplicationError: String? = null,

    val applications: List<User> = emptyList()
) : ActivityStates {
    override fun transitionToLoading() : PendingApplicationsActivityState {
        return this.copy(state = ViewState.LOADING)
    }

    override fun resetResults(): PendingApplicationsActivityState {
        return PendingApplicationsActivityState(
            state = state,
            applications = applications
        )
    }
}