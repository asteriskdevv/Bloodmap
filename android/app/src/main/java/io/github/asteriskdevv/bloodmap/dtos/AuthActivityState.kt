package io.github.asteriskdevv.bloodmap.dtos

import io.github.asteriskdevv.bloodmap.enums.AuthResult
import io.github.asteriskdevv.bloodmap.enums.RegistrationResult
import io.github.asteriskdevv.bloodmap.enums.ViewState

data class AuthActivityState(
    val state: ViewState = ViewState.IDLE,
//    val authResult: AuthResult? = null,
//    val authError: String? = null,
    val loginResult: Boolean? = null,
    val loginError: String? = null,
    val registerResult: RegistrationResult? = null,
    val registerError: String? = null,
    val updateResult: Boolean? = null,
    val updateError: String? = null,
    val forceRefreshError: String? = null,
//    val emailValidationResult: Boolean? = null,
    val emailError: String? = null,
//    val passwordValidationResult: Boolean? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val nameError: String? = null,
)