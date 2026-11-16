package io.github.asteriskdevv.bloodmap.viewmodels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.asteriskdevv.bloodmap.enums.DonationStatus
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.models.AuthRepository
import io.github.asteriskdevv.bloodmap.stateObjects.MyAccountActivityState
import java.time.Instant
import javax.inject.Inject

@HiltViewModel
class MyAccountViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    private var myAccountActivityState = MyAccountActivityState()
    val uiState = MutableLiveData<MyAccountActivityState>()

    fun clearCache() {
        authRepository.clearAllCaches()
    }

    fun resetResults() {
        myAccountActivityState = myAccountActivityState.resetResults()
        uiState.value = myAccountActivityState
    }

    fun getMyDetails() {
        myAccountActivityState = myAccountActivityState.transitionToLoading()
        uiState.value = myAccountActivityState

        authRepository.getMyAccount(
            onFailure = { error ->
                myAccountActivityState = myAccountActivityState.copy(
                    state = ViewState.IDLE,
                    getMyAccountResult = false,
                    getMyAccountError = error,
                    signedAccount = null
                )
                uiState.value = myAccountActivityState
            },
            onSuccess = { account ->
                authRepository.getMyDonations(
                    onFailure = { error ->
                        myAccountActivityState = myAccountActivityState.copy(
                            state = ViewState.IDLE,
                            getMyDonationResult = false,
                            getMyDonationError = error,
                            getMyAccountResult = true,
                            getMyAccountError = null,
                            signedAccount = account.toModels(),
                            upcomingDonation = null
                        )
                        uiState.value = myAccountActivityState
                    },
                    onSuccess = { donations ->
                        myAccountActivityState = myAccountActivityState.copy(
                            state = ViewState.IDLE,
                            getMyAccountResult = true,
                            getMyAccountError = null,
                            getMyDonationResult = true,
                            getMyDonationError = null,
                            signedAccount = account.toModels(),
                            upcomingDonation = donations.firstOrNull() { donation ->
                                donation.donationStatus == DonationStatus.PENDING &&
                                        donation.scheduledAt > Instant.now()
                            }
                        )
                        uiState.value = myAccountActivityState
                    }
                )
            }
        )
    }

//    fun getMyAccount() {
//        myAccountActivityState = myAccountActivityState.transitionToLoading()
//        uiState.value = myAccountActivityState
//
//        authRepository.getMyAccount(
//            onFailure = { error ->
//                myAccountActivityState = myAccountActivityState.copy(
//                    state = ViewState.IDLE,
//                    getMyAccountResult = false,
//                    getMyAccountError = error,
//                    signedAccount = null
//                )
//                uiState.value = myAccountActivityState
//            },
//            onSuccess = { account ->
//                myAccountActivityState = myAccountActivityState.copy(
//                    state = ViewState.IDLE,
//                    getMyAccountResult = true,
//                    getMyAccountError = null,
//                    signedAccount = account.toModels()
//                )
//                uiState.value = myAccountActivityState
//            }
//        )
//    }
//
//    fun getMyDonation() {
//        myAccountActivityState = myAccountActivityState.transitionToLoading()
//        uiState.value = myAccountActivityState
//
//        authRepository.getMyDonations(
//            onFailure = { error ->
//                myAccountActivityState = myAccountActivityState.copy(
//                    state = ViewState.IDLE,
//                    getMyDonationResult = false,
//                    getMyDonationError = error,
//                    upcomingDonation = null
//                )
//                uiState.value = myAccountActivityState
//            },
//            onSuccess = { donations ->
//                myAccountActivityState = myAccountActivityState.copy(
//                    state = ViewState.IDLE,
//                    getMyDonationResult = true,
//                    getMyDonationError = null,
//                    upcomingDonation = donations.firstOrNull() { donation ->
//                        donation.donationStatus == DonationStatus.PENDING &&
//                                donation.scheduledAt > Instant.now()
//                    }
//                )
//                uiState.value = myAccountActivityState
//            }
//        )
//    }

    fun applyStaffApplication() {
        myAccountActivityState = myAccountActivityState.transitionToLoading()
        uiState.value = myAccountActivityState

        authRepository.postStaffApplication(
            onFailure = { error ->
                myAccountActivityState = myAccountActivityState.copy(
                    state = ViewState.IDLE,
                    postApplicationResult = false,
                    postApplicationError = error
                )
                uiState.value = myAccountActivityState
            },
            onSuccess = {
                authRepository.clearAccountCache()
                authRepository.getMyAccount(
                    onFailure = { error ->
                        myAccountActivityState = myAccountActivityState.copy(
                            state = ViewState.IDLE,
                            getMyAccountResult = false,
                            getMyAccountError = error,
                            postApplicationResult = true,
                            postApplicationError = null,
                            signedAccount = null
                        )
                        uiState.value = myAccountActivityState
                    },
                    onSuccess = { account ->
                        myAccountActivityState = myAccountActivityState.copy(
                            state = ViewState.IDLE,
                            getMyAccountResult = true,
                            getMyAccountError = null,
                            postApplicationResult = true,
                            postApplicationError = null,
                            signedAccount = account.toModels()
                        )
                        uiState.value = myAccountActivityState
                    }
                )
            }
        )
    }

    fun getStaffApplications() {
        myAccountActivityState = myAccountActivityState.transitionToLoading()
        uiState.value = myAccountActivityState

        authRepository.getStaffApplications(
            onFailure = { error ->
                myAccountActivityState = myAccountActivityState.copy(
                    state = ViewState.IDLE,
                    getApplicationsResult = false,
                    getApplicationsError = error
                )
                uiState.value = myAccountActivityState
            },
            onSuccess = { users ->
                myAccountActivityState = myAccountActivityState.copy(
                    state = ViewState.IDLE,
                    getApplicationsResult = true,
                    getApplicationsError = null,
                    applications = users
                )
                uiState.value = myAccountActivityState
            }
        )
    }
}