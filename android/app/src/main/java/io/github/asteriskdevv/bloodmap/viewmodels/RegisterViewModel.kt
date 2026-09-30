package io.github.asteriskdevv.bloodmap.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.asteriskdevv.bloodmap.models.AuthRepository
import io.github.asteriskdevv.bloodmap.dtos.AuthActivityState
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    val authActivityState: LiveData<AuthActivityState?> = authRepository.getAuthState()
    fun register(email: String, password: String, name: String) {
        authRepository.registerFirebase(email, password, name)
    }
}