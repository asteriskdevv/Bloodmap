package io.github.asteriskdevv.bloodmap

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    fun register(email: String, pw: String, name: String) {
        authRepository.registerFirebase(email, pw, name)
    }
}