package io.github.asteriskdevv.bloodmap.viewmodels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.asteriskdevv.bloodmap.enums.DonationStatus
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.repositories.AuthRepository
import io.github.asteriskdevv.bloodmap.repositories.MapRepository
import io.github.asteriskdevv.bloodmap.stateObjects.DonationHistoryActivityState
import javax.inject.Inject

@HiltViewModel
class DonationHistoryViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    private var donationActivityState = DonationHistoryActivityState()
    var uiState = MutableLiveData<DonationHistoryActivityState>()

    fun resetResults() {
        donationActivityState = donationActivityState.resetResults()
        uiState.value = donationActivityState
    }

    fun getMyDonation() {
        donationActivityState = donationActivityState.transitionToLoading()
        uiState.value = donationActivityState

        authRepository.getMyDonations(
            onFailure = { error ->
                donationActivityState = donationActivityState.copy(
                    state = ViewState.IDLE,
                    getMyDonationResult = false,
                    getMyDonationError = error,
                    donations = donationActivityState.donations
                )
                uiState.value = donationActivityState
            },
            onSuccess = { donations ->
                donationActivityState = donationActivityState.copy(
                    state = ViewState.IDLE,
                    getMyDonationResult = true,
                    getMyDonationError = null,
                    donations = donations
                )
                uiState.value = donationActivityState
            }
        )
    }
}