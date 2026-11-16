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
    private val authRepository: AuthRepository,
    private val mapRepository: MapRepository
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
                    donations = null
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

    fun cancelDonation(id: Long) {
        donationActivityState = donationActivityState.transitionToLoading()
        uiState.value = donationActivityState

        authRepository.cancelDonation(
            id = id,
            onFailure = { error ->
                donationActivityState = donationActivityState.copy(
                    state = ViewState.IDLE,
                    cancelDonationResult = false,
                    cancelDonationError = error
                )
                uiState.value = donationActivityState
            },
            onSuccess = {
                donationActivityState = donationActivityState.copy(
                    state = ViewState.IDLE,
                    cancelDonationResult = true,
                    cancelDonationError = null,
                    donations = donationActivityState.donations?.map { donation ->
                        if(donation.id == id) donation.copy(donationStatus = DonationStatus.CANCELLED)
                        else donation
                    }
                )
                uiState.value = donationActivityState
            }
        )
    }
}