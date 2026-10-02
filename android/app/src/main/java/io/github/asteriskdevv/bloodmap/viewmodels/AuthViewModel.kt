package io.github.asteriskdevv.bloodmap.viewmodels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.asteriskdevv.bloodmap.dtos.AuthActivityState
import io.github.asteriskdevv.bloodmap.enums.RegistrationResult
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.helpers.isLongerThanMinimumLength
import io.github.asteriskdevv.bloodmap.helpers.isValidEmailFormat
import io.github.asteriskdevv.bloodmap.models.AuthRepository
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

    fun resetAuthResults() {
        authActivityState = authActivityState.copy(
            loginResult = null,
            loginError = null,
            registerResult = null,
            registerError = null,
            updateResult = null,
            updateError = null,
            forceRefreshError = null
        )
        uiState.value = authActivityState
    }

    fun transitionToLoading() {
        authActivityState = authActivityState.copy(
            state = ViewState.LOADING
        )
        uiState.value = authActivityState
    }

    fun validateFields(
        email: String? = null,
        password: String? = null,
        confirmPassword: String? = null,
        name: String? = null
    ) : Boolean {
        val emailError =
            if(email == null) null
            else if(!email.isValidEmailFormat()) "Email is invalid"
            else if(email.isEmpty()) "Email is empty"
            else null
        val passwordError =
            if(password == null) null
            else if(!password.isLongerThanMinimumLength()) "Password should be at least 6 characters long"
            else if(password.isEmpty()) "Password is empty"
            else null
        val confirmPasswordError =
            if(confirmPassword == null) null
            else if(password == null) "password is not provided"
            else if(confirmPassword != password) "Confirm password should match with the password"
            else null
        val nameError =
            if(name == null) null
            else if(name.isBlank()) "Name is empty"
            else null


//        val isEmailValid = email?.isValidEmailFormat()
//        val isEmailEmpty = email?.isEmpty()
//        val isPasswordValid = password?.isLongerThanMinimumLength()
//        val isPasswordEmpty = password?.isEmpty()
//        val doesConfirmPasswordMatch: Boolean? =
//            if(confirmPassword == null) null
//            else password == confirmPassword
//        val isNameBlank: Boolean? = name?.isBlank()
//
        authActivityState = authActivityState.copy(
            emailError = emailError,
            passwordError = passwordError,
            confirmPasswordError = confirmPasswordError,
            nameError = nameError
        )
        uiState.value = authActivityState
//
//        return isEmailValid == null && isEmailEmpty == null && isPasswordValid == null && isPasswordEmpty == null
//                && doesConfirmPasswordMatch == null && isNameBlank == null
        return emailError == null && passwordError == null && confirmPasswordError == null && nameError == null

//        authActivityState = authActivityState.copy(
//            state = ViewState.IDLE,
//            emailValidationResult = isEmailValid && !isEmailEmpty,
//            emailError =
//                if(!isEmailValid) "Email is invalid"
//                else if(isEmailEmpty) "Email is empty"
//                else null,
//            passwordValidationResult = isPasswordValid && !isPasswordEmpty,
//            passwordError =
//                if(!isPasswordValid) "Password should be at least 6 characters long"
//                else if(isPasswordEmpty) "Password is empty"
//                else null
//        )
    }

    fun loginFirebase(email: String, password: String) {
        transitionToLoading()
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
        transitionToLoading()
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
        transitionToLoading()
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
        transitionToLoading()

        authRepository.updateNameFirebase(
            name = name,
            onFailure = { error ->
                authActivityState = authActivityState.copy(
                    state = ViewState.IDLE,
                    updateResult = false,
                    updateError = error ?: "An error occurred updating name",
                    forceRefreshError = null
                )
                uiState.value = authActivityState
            },
            onForceRefreshFailure = { error ->
                authActivityState = authActivityState.copy(
                    state = ViewState.IDLE,
                    updateResult = false,
                    updateError = null,
                    forceRefreshError = error ?: "An error occurred during force-refreshing the idToken"
                )
                uiState.value = authActivityState
            },
            onSuccess = {
                authActivityState = authActivityState.copy(
                    state = ViewState.IDLE,
                    updateResult = true,
                    updateError = null,
                    forceRefreshError = null
                )
                uiState.value = authActivityState
            },
        )
    }
}