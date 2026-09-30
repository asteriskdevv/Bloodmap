package io.github.asteriskdevv.bloodmap.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.asteriskdevv.bloodmap.models.AuthRepository
import io.github.asteriskdevv.bloodmap.dtos.AuthActivityState
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    val authActivityState: LiveData<AuthActivityState?> = authRepository.getAuthState()
    fun login(email: String, password: String) {
        authRepository.loginFirebase(email, password)
    }

    fun loginGoogle(idToken: String) {
        authRepository.loginFirebaseViaGoogle(idToken)
    }
}