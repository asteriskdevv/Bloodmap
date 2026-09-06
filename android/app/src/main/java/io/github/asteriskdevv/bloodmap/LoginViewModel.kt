package io.github.asteriskdevv.bloodmap

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseUser
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    val user: LiveData<FirebaseUser?> = authRepository.getUser()
    fun login(email: String, pw: String) {
        authRepository.loginFirebase(email, pw)
    }

    fun register(email: String, pw: String, name: String) {
        authRepository.registerFirebase(email, pw, name)
    }
}