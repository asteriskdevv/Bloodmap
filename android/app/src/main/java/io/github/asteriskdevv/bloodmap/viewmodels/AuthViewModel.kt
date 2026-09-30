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
            registerError = null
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
        email: String,
        password: String,
        confirmPassword: String? = null,
        name: String? = null
    ) : Boolean {
        val isEmailValid = email.isValidEmailFormat()
        val isEmailEmpty = email.isEmpty()
        val isPasswordValid = password.isLongerThanMinimumLength()
        val isPasswordEmpty = password.isEmpty()
        val doesConfirmPasswordMatch: Boolean? =
            if(confirmPassword == null) null
            else password == confirmPassword
        val isNameEmpty: Boolean? =
            if(name == null) null
            else name.isEmpty()

        authActivityState = authActivityState.copy(
            emailError =
                if(!isEmailValid) "Email is invalid"
                else if(isEmailEmpty) "Email is empty"
                else null,
            passwordError =
                if(!isPasswordValid) "Password should be at least 6 characters long"
                else if(isPasswordEmpty) "Password is empty"
                else null,
            confirmPasswordError =
                if(doesConfirmPasswordMatch != false) null
                else "Confirm password does not match with the password",
            nameError =
                if(isNameEmpty != true) null
                else "Name is empty"
        )
        uiState.value = authActivityState

        if(confirmPassword == null && name == null) return isEmailValid && !isEmailEmpty && isPasswordValid && !isPasswordEmpty
        else return isEmailValid && !isEmailEmpty && isPasswordValid && !isPasswordEmpty && doesConfirmPasswordMatch!! && !isNameEmpty!!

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
}