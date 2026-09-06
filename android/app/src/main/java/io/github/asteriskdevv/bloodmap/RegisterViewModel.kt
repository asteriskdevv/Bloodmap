package io.github.asteriskdevv.bloodmap

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseUser
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    val user: LiveData<FirebaseUser?> = authRepository.getUser()
    fun register(email: String, pw: String, name: String) {
        authRepository.registerFirebase(email, pw, name)
    }
}