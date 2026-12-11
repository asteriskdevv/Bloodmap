package io.github.asteriskdevv.bloodmap.viewmodels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.asteriskdevv.bloodmap.enums.RegistrationResult
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.helpers.isExceedingLimit
import io.github.asteriskdevv.bloodmap.helpers.isLongerThanMinimumLength
import io.github.asteriskdevv.bloodmap.helpers.isValidEmailFormat
import io.github.asteriskdevv.bloodmap.repositories.AuthRepository
import io.github.asteriskdevv.bloodmap.stateObjects.AuthActivityState
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    private var authActivityState = AuthActivityState()
    val uiState = MutableLiveData<AuthActivityState>()

    fun initializeUiState() {
        if(uiState.value == null) {
            uiState.value = authActivityState
        }
    }

    fun resetResults() {
        authActivityState = authActivityState.resetResults()
        uiState.value = authActivityState
    }

    fun clearAccountCache() {
        authRepository.clearAccountCache()
    }

    fun validateFields(
        email: String? = null,
        password: String? = null,
        confirmPassword: String? = null,
        name: String? = null
    ) : Boolean {
        val emailError =
            if(email == null) null
            else if(email.isEmpty()) "Email is empty"
            else if(!email.isValidEmailFormat()) "Email is invalid"
            else null
        val passwordError =
            if(password == null) null
            else if(password.isEmpty()) "Password is empty"
            else if(!password.isLongerThanMinimumLength()) "Password should be at least 6 characters long"
            else null
        val confirmPasswordError =
            if(confirmPassword == null) null
            else if(password == null) "password is not provided"
            else if(confirmPassword != password) "Confirm password should match with the password"
            else null
        val nameError =
            if(name == null) null
            else if(name.isBlank()) "Name is empty"
            else if(name.isExceedingLimit(100)) "Name exceeded the input limit"
            else null

        authActivityState = authActivityState.copy(
            emailError = emailError,
            passwordError = passwordError,
            confirmPasswordError = confirmPasswordError,
            nameError = nameError
        )
        uiState.value = authActivityState
        return emailError == null && passwordError == null && confirmPasswordError == null && nameError == null
    }

    fun loginFirebase(email: String, password: String) {
        authActivityState = authActivityState.transitionToLoading()
        uiState.value = authActivityState

        authRepository.loginFirebase(
            email = email,
            password = password,
            onFailure = { error ->
                authActivityState = authActivityState.copy(
                    state = ViewState.IDLE,
                    loginResult = false,
                    loginError = error ?: "An error occurred during signing in with Email and Password"
                )
                uiState.value = authActivityState
            },
            onSuccess = {
                authActivityState = authActivityState.copy(
                    state = ViewState.IDLE,
                    loginResult = true,
                    loginError = null
                )
                uiState.value = authActivityState
            }
        )
    }

    fun loginGoogle(idToken: String) {
        authActivityState = authActivityState.transitionToLoading()
        uiState.value = authActivityState

        authRepository.loginFirebaseViaGoogle(
            idToken = idToken,
            onFailure = { error ->
                authActivityState = authActivityState.copy(
                    state = ViewState.IDLE,
                    loginResult = false,
                    loginError = error ?: "An error occurred during signing in via Google"
                )
                uiState.value = authActivityState
            },
            onSuccess = {
                authActivityState = authActivityState.copy(
                    state = ViewState.IDLE,
                    loginResult = true,
                    loginError = null
                )
                uiState.value = authActivityState
            }
        )
    }

    fun registerFirebase(email: String, password: String, name: String) {
        authActivityState = authActivityState.transitionToLoading()
        uiState.value = authActivityState

        authRepository.registerFirebase(
            email = email,
            password = password,
            name = name,
            onRegistrationFailure = { error ->
                authActivityState = authActivityState.copy(
                    state = ViewState.IDLE,
                    registerResult = RegistrationResult.REGISTRATION_FAILED,
                    registerError = error ?: "An error occurred signing up with Email, Password and Name",
                    updateError = null,
                    forceRefreshError = null
                )
                uiState.value = authActivityState
            },
            onUpdateFailure = { error ->
                authActivityState = authActivityState.copy(
                    state = ViewState.IDLE,
                    registerResult = RegistrationResult.UPDATE_FAILED,
                    registerError = null,
                    updateError = error ?: "An error occurred updating name",
                    forceRefreshError = null
                )
                uiState.value = authActivityState
            },
            onForceRefreshFailure = { error ->
                authActivityState = authActivityState.copy(
                    state = ViewState.IDLE,
                    registerResult = RegistrationResult.FORCE_REFRESH_FAILED,
                    registerError = null,
                    updateError = null,
                    forceRefreshError = error ?: "An error occurred during force-refreshing the idToken"
                )
                uiState.value = authActivityState
            },
            onSuccess = {
                authActivityState = authActivityState.copy(
                    state = ViewState.IDLE,
                    registerResult = RegistrationResult.SUCCEED,
                    registerError = null,
                    updateError = null
                )
                uiState.value = authActivityState
            }
        )
    }

    fun updateName(name: String) {
        authActivityState = authActivityState.transitionToLoading()
        uiState.value = authActivityState

        authRepository.updateNameFirebase(
            name = name,
            onFailure = { error ->
                authActivityState = authActivityState.copy(
                    state = ViewState.IDLE,
                    updateResult = false,
                    updateError = error ?: "An error occurred updating name to the profile",
                    forceRefreshResult = null,
                    forceRefreshError = null
                )
                uiState.value = authActivityState
            },
            onForceRefreshFailure = { error ->
                authActivityState = authActivityState.copy(
                    state = ViewState.IDLE,
                    forceRefreshResult = false,
                    forceRefreshError = error ?: "An error occurred during force-refreshing the idToken"
                )
                uiState.value = authActivityState
            },
            onSuccess = {
                authActivityState = authActivityState.copy(
                    state = ViewState.IDLE,
                    updateResult = true,
                    updateError = null,
                    forceRefreshResult = true,
                    forceRefreshError = null
                )
                uiState.value = authActivityState
            },
        )
    }
}