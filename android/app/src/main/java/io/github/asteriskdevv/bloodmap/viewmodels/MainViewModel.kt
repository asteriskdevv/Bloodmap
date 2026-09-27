package io.github.asteriskdevv.bloodmap.viewmodels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.asteriskdevv.bloodmap.dtos.MainActivityState
import io.github.asteriskdevv.bloodmap.enums.MainViewState
import io.github.asteriskdevv.bloodmap.models.AuthRepository
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    private var mainActivityState = MainActivityState()
    val uiState = MutableLiveData<MainActivityState>()
    fun getMyAccount() {
        mainActivityState = mainActivityState.copy(
            state = MainViewState.LOADING
        )
        uiState.value = mainActivityState

        authRepository.getMyAccount(
            onFailure = { error ->
                mainActivityState = mainActivityState.copy(
                    state = MainViewState.IDLE,
                    getMyAccountResult = false,
                    getMyAccountError = error,
                    signedAccount = null
                )
                uiState.value = mainActivityState
            },
            onSuccess = { account ->
                mainActivityState = mainActivityState.copy(
                    state = MainViewState.IDLE,
                    getMyAccountResult = true,
                    getMyAccountError = null,
                    signedAccount = account.toModels(),
                )
                uiState.value = mainActivityState
            }
        )
    }

    fun getMyDonations() {
        mainActivityState = mainActivityState.copy(
            state = MainViewState.LOADING
        )
        uiState.value = mainActivityState

        authRepository.getMyDonations(
            onFailure = { error ->
                mainActivityState = mainActivityState.copy(
                    state = MainViewState.IDLE,
                    getMyDonationResult = false,
                    getMyDonationError = error,
                    donations = null
                )
                uiState.value = mainActivityState
            },
            onSuccess = { donations ->
                mainActivityState = mainActivityState.copy(
                    state = MainViewState.IDLE,
                    getMyDonationResult = true,
                    getMyDonationError = null,
                    donations = donations
                )
                uiState.value = mainActivityState
            }
        )
    }

//    fun
}