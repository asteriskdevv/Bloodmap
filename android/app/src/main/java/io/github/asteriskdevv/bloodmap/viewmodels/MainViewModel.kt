package io.github.asteriskdevv.bloodmap.viewmodels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.asteriskdevv.bloodmap.dtos.MainActivityState
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.models.AuthRepository
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    private var mainActivityState = MainActivityState()
    val uiState = MutableLiveData<MainActivityState>()

    fun transitionToLoading() {
        mainActivityState = mainActivityState.copy(
            state = ViewState.LOADING
        )
        uiState.value = mainActivityState
    }
    fun getMyAccount() {
        transitionToLoading()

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
                    signedAccount = account.toModels(),
                )
                uiState.value = mainActivityState
            }
        )
    }

    fun getMyDonations() {
        transitionToLoading()

        authRepository.getMyDonations(
            onFailure = { error ->
                mainActivityState = mainActivityState.copy(
                    state = ViewState.IDLE,
                    getMyDonationResult = false,
                    getMyDonationError = error,
                    donations = null
                )
                uiState.value = mainActivityState
            },
            onSuccess = { donations ->
                mainActivityState = mainActivityState.copy(
                    state = ViewState.IDLE,
                    getMyDonationResult = true,
                    getMyDonationError = null,
                    donations = donations
                )
                uiState.value = mainActivityState
            }
        )
    }

    fun applyStaff() {
        transitionToLoading()

        authRepository.postStaffApplication(
            onFailure = { error ->
                mainActivityState = mainActivityState.copy(
                    state = ViewState.IDLE,
                    postApplicationResult = false,
                    postApplicationError = error
                )
            },
            onSuccess = {
                getMyAccount()
                mainActivityState = mainActivityState.copy(
                    state = ViewState.IDLE,
                    postApplicationResult = true,
                    postApplicationError = null
                )
            }
        )
    }

    fun getStaffApplications() {
        transitionToLoading()

        authRepository.getStaffApplications(
            onFailure = { error ->
                mainActivityState = mainActivityState.copy(
                    state = ViewState.IDLE,
                    getApplicationsResult = false,
                    getApplicationsError = error
                )
            },
            onSuccess = { users ->
                mainActivityState = mainActivityState.copy(
                    state = ViewState.IDLE,
                    getApplicationsResult = true,
                    getApplicationsError = null,
                    applications = users
                )
            }
        )
    }
}