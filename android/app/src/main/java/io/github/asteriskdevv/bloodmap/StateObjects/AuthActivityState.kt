package io.github.asteriskdevv.bloodmap.StateObjects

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
    val forceRefreshError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val nameError: String? = null,
)