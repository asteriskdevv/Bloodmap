package io.github.asteriskdevv.bloodmap.stateObjects

import io.github.asteriskdevv.bloodmap.enums.RegistrationResult
import io.github.asteriskdevv.bloodmap.enums.ViewState

data class AuthActivityState(
    val state: ViewState = ViewState.IDLE,
    val loginResult: Boolean? = null,
    val loginError: String? = null,
    val registerResult: RegistrationResult? = null,
    val registerError: String? = null,
    val updateResult: Boolean? = null,
    val updateError: String? = null,
    val forceRefreshResult: Boolean? = null,
    val forceRefreshError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val nameError: String? = null,
) : ActivityStates {
    override fun transitionToLoading() : AuthActivityState {
        return this.copy(state = ViewState.LOADING)
    }

    override fun resetResults() : AuthActivityState {
        return AuthActivityState(state = state)
    }
}