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
    private val mapRepository: MapRepository
) : ViewModel() {
    private var mainActivityState = MainActivityState()
    val uiState = MutableLiveData<MainActivityState>()
    private var donations: List<Donation>? = null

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

    fun getMyDonations() {
        mainActivityState = mainActivityState.transitionToLoading()
        uiState.value = mainActivityState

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
            onSuccess = { donationLists ->
                donations = donationLists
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
        mainActivityState = mainActivityState.transitionToLoading()
        uiState.value = mainActivityState

        authRepository.postStaffApplication(
            onFailure = { error ->
                mainActivityState = mainActivityState.copy(
                    state = ViewState.IDLE,
                    postApplicationResult = false,
                    postApplicationError = error
                )
                uiState.value = mainActivityState
            },
            onSuccess = {
                authRepository.clearAccountCache()
                getMyAccount()
                mainActivityState = mainActivityState.copy(
                    state = ViewState.IDLE,
                    postApplicationResult = true,
                    postApplicationError = null
                )
                uiState.value = mainActivityState
            }
        )
    }

    fun getStaffApplications() {
        mainActivityState = mainActivityState.transitionToLoading()
        uiState.value = mainActivityState

        authRepository.getStaffApplications(
            onFailure = { error ->
                mainActivityState = mainActivityState.copy(
                    state = ViewState.IDLE,
                    getApplicationsResult = false,
                    getApplicationsError = error
                )
                uiState.value = mainActivityState
            },
            onSuccess = { users ->
                mainActivityState = mainActivityState.copy(
                    state = ViewState.IDLE,
                    getApplicationsResult = true,
                    getApplicationsError = null,
                    applications = users
                )
                uiState.value = mainActivityState
            }
        )
    }

    fun patchStaffApplication(
        applicationDecision: StaffApplication,
        user: User
    ) {
        mainActivityState = mainActivityState.transitionToLoading()
        uiState.value = mainActivityState

        if(applicationDecision != StaffApplication.PENDING) {
            authRepository.patchStaffApplication(
                onFailure = { error ->
                    mainActivityState = mainActivityState.copy(
                        state = ViewState.IDLE,
                        patchApplicationResult = false,
                        patchApplicationError = error
                    )
                    uiState.value = mainActivityState
                },
                onSuccess = { applications ->
                    mainActivityState = mainActivityState.copy(
                        state = ViewState.IDLE,
                        patchApplicationResult = true,
                        patchApplicationError = null,
                        applications = applications
                    )
                    uiState.value = mainActivityState
                },
                user = user,
                applicationDecision = applicationDecision
            )
        } else {
            mainActivityState = mainActivityState.copy(
                state = ViewState.IDLE,
                patchApplicationResult = false,
                patchApplicationError = "PENDING is not a valid decision"
            )
            uiState.value = mainActivityState
        }
    }

    fun cancelDonation(id: Long) {
        mainActivityState = mainActivityState.transitionToLoading()
        uiState.value = mainActivityState

        mapRepository.cancelDonation(
            id = id,
            onFailure = { error ->
                mainActivityState = mainActivityState.copy(
                    state = ViewState.IDLE,
                    cancelDonationResult = false,
                    cancelDonationError = error
                )
                uiState.value = mainActivityState
            },
            onSuccess = {
                donations = donations?.map { donation ->
                    if(donation.id == id) donation.copy(donationStatus = DonationStatus.CANCELLED)
                    else donation
                }
                authRepository.clearDonationsCache()

                mainActivityState = mainActivityState.copy(
                    state = ViewState.IDLE,
                    cancelDonationResult = true,
                    cancelDonationError = null,
                    donations = donations
                )
                uiState.value = mainActivityState
            }
        )
    }
}