package io.github.asteriskdevv.bloodmap.viewmodels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.asteriskdevv.bloodmap.dtos.AuthActivityState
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

    fun resetLoginResult() {
        authActivityState = authActivityState.copy(
            loginResult = null,
            loginError = null
        )
        uiState.value = authActivityState
    }

    fun transitionToLoading() {
        authActivityState = authActivityState.copy(
            state = ViewState.LOADING
        )
        uiState.value = authActivityState
    }

    fun validateFields(email: String, password: String) : Boolean {
        val isEmailValid = email.isValidEmailFormat()
        val isEmailEmpty = email.isEmpty()
        val isPasswordValid = password.isLongerThanMinimumLength()
        val isPasswordEmpty = password.isEmpty()

        authActivityState = authActivityState.copy(
            emailError =
                if(!isEmailValid) "Email is invalid"
                else if(isEmailEmpty) "Email is empty"
                else null,
            passwordError =
                if(!isPasswordValid) "Password should be at least 6 characters long"
                else if(isPasswordEmpty) "Password is empty"
                else null,
        )
        uiState.value = authActivityState

        return isEmailValid && !isEmailEmpty && isPasswordValid && !isPasswordEmpty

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
            onFailure = {

            },
            onSuccess = {

            }
        )
    }
}