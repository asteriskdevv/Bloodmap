package io.github.asteriskdevv.bloodmap.viewmodels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.asteriskdevv.bloodmap.enums.StaffApplication
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.models.User
import io.github.asteriskdevv.bloodmap.repositories.AuthRepository
import io.github.asteriskdevv.bloodmap.stateObjects.PendingApplicationsActivityState
import javax.inject.Inject

@HiltViewModel
class PendingApplicationsViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    private var applicationsActivityState = PendingApplicationsActivityState()
    val uiState = MutableLiveData<PendingApplicationsActivityState>()

    fun resetResults() {
        applicationsActivityState = applicationsActivityState.resetResults()
        uiState.value = applicationsActivityState
    }

    fun getStaffApplications() {
        applicationsActivityState = applicationsActivityState.transitionToLoading()
        uiState.value = applicationsActivityState

        authRepository.getStaffApplications(
            onFailure = { error ->
                applicationsActivityState = applicationsActivityState.copy(
                    state = ViewState.IDLE,
                    getApplicationsResult = false,
                    getApplicationsError = error
                )
                uiState.value = applicationsActivityState
            },
            onSuccess = { users ->
                applicationsActivityState = applicationsActivityState.copy(
                    state = ViewState.IDLE,
                    getApplicationsResult = true,
                    getApplicationsError = null,
                    applications = users
                )
                uiState.value = applicationsActivityState
            }
        )
    }

    fun patchStaffApplication(
        applicationDecision: StaffApplication,
        user: User
    ) {
        applicationsActivityState = applicationsActivityState.transitionToLoading()
        uiState.value = applicationsActivityState

        if(applicationDecision != StaffApplication.PENDING) {
            authRepository.patchStaffApplication(
                user = user,
                applicationDecision = applicationDecision,
                onFailure = { error ->
                    applicationsActivityState = applicationsActivityState.copy(
                        state = ViewState.IDLE,
                        patchApplicationResult = false,
                        patchApplicationError = error
                    )
                    uiState.value = applicationsActivityState
                },
                onSuccess = { applications ->
                    applicationsActivityState = applicationsActivityState.copy(
                        state = ViewState.IDLE,
                        patchApplicationResult = true,
                        patchApplicationError = null,
                        applications = applications
                    )
                    uiState.value = applicationsActivityState
                }
            )
        } else {
            applicationsActivityState = applicationsActivityState.copy(
                state = ViewState.IDLE,
                patchApplicationResult = false,
                patchApplicationError = "PENDING is not a valid decision"
            )
            uiState.value = applicationsActivityState
        }
    }
}