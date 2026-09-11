package io.github.asteriskdevv.bloodmap

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    val authState: LiveData<AuthState?> = authRepository.getAuthState()
    fun login(loginDetails: LoginDetails) {
        authRepository.loginFirebase(loginDetails.email, loginDetails.password)
    }
}