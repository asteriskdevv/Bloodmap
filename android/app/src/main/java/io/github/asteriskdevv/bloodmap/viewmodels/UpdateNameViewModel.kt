package io.github.asteriskdevv.bloodmap.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.asteriskdevv.bloodmap.models.AuthRepository
import io.github.asteriskdevv.bloodmap.dtos.AuthActivityState
import javax.inject.Inject

@HiltViewModel
class UpdateNameViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    val authActivityState: LiveData<AuthActivityState?> = authRepository.getAuthState()

    fun updateName(name: String) {
        authRepository.updateNameFirebase(name)
    }
}