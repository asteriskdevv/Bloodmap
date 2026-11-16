package io.github.asteriskdevv.bloodmap.viewmodels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.asteriskdevv.bloodmap.stateObjects.MainActivityState
import io.github.asteriskdevv.bloodmap.enums.DonationStatus
import io.github.asteriskdevv.bloodmap.enums.StaffApplication
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.models.AuthRepository
import io.github.asteriskdevv.bloodmap.models.Donation
import io.github.asteriskdevv.bloodmap.models.MapRepository
import io.github.asteriskdevv.bloodmap.models.User
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {
    private var mainActivityState = MainActivityState()
    val uiState = MutableLiveData<MainActivityState>()

    fun clearCache() {
        authRepository.clearAllCaches()
    }

    fun resetResults() {
        mainActivityState = mainActivityState.resetResults()
        uiState.value = mainActivityState
    }

    fun getMyAccount() {
        mainActivityState = mainActivityState.transitionToLoading()
        uiState.value = mainActivityState

        authRepository.getMyAccount(
            onFailure = { error ->
                mainActivityState = mainActivityState.copy(
                    state = ViewState.IDLE,
                    getMyAccountResult = false,
                    getMyAccountError = error,
                    signedAccount = null
                )
                uiState.value = mainActivityState
            },
            onSuccess = { account ->
                mainActivityState = mainActivityState.copy(
                    state = ViewState.IDLE,
                    getMyAccountResult = true,
                    getMyAccountError = null,
                    signedAccount = account.toModels()
                )
                uiState.value = mainActivityState
            }
        )
    }
}