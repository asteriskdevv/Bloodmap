package io.github.asteriskdevv.bloodmap.viewmodels

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseUser
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.asteriskdevv.bloodmap.enums.Role
import io.github.asteriskdevv.bloodmap.models.AuthRepository
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    fun getMyAccount(idToken: String) {
        authRepository.getMyAccount(
            onFailure = {

            },
            onSuccess = { account ->

            }
        )
    }
}