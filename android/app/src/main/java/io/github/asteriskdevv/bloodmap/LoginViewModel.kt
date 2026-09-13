package io.github.asteriskdevv.bloodmap

import androidx.credentials.Credential
import androidx.credentials.GetCredentialRequest
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    val authState: LiveData<AuthState?> = authRepository.getAuthState()
    fun login(email: String, password: String) {
        authRepository.loginFirebase(email, password)
    }

    fun loginGoogle(idToken: String) {
        authRepository.loginFirebaseViaGoogle(idToken)
    }
}