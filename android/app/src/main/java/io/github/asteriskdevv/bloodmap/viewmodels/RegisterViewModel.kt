package io.github.asteriskdevv.bloodmap.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.asteriskdevv.bloodmap.models.AuthRepository
import io.github.asteriskdevv.bloodmap.dtos.AuthState
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    val authState: LiveData<AuthState?> = authRepository.getAuthState()
    fun register(email: String, password: String, name: String) {
        authRepository.registerFirebase(email, password, name)
    }
}