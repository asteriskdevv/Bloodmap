package io.github.asteriskdevv.bloodmap.viewmodels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.repositories.AnnouncementRepository
import io.github.asteriskdevv.bloodmap.repositories.AuthRepository
import io.github.asteriskdevv.bloodmap.stateObjects.MainActivityState
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val announcementRepository: AnnouncementRepository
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

    fun getMyAccount(onComplete: (Boolean) -> Unit) {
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
                onComplete(false)
            },
            onSuccess = { account ->
                mainActivityState = mainActivityState.copy(
                    state = ViewState.IDLE,
                    getMyAccountResult = true,
                    getMyAccountError = null,
                    signedAccount = account.toModels()
                )
                uiState.value = mainActivityState
                onComplete(true)
            }
        )
    }

    fun getAnnouncements(isProvisionSucceed: Boolean) {
        mainActivityState = mainActivityState.transitionToLoading()
        uiState.value = mainActivityState

        if(isProvisionSucceed) {
            announcementRepository.getAnnouncements(
                onFailure = { error ->
                    mainActivityState = mainActivityState.copy(
                        state = ViewState.IDLE,
                        getAnnouncementsResult = false,
                        getAnnouncementsError = error,
                        announcements = mainActivityState.announcements,
                        isAnnouncementLoadable = true
                    )
                    uiState.value = mainActivityState
                },
                onSuccess = { announcements ->
                    mainActivityState = mainActivityState.copy(
                        state = ViewState.IDLE,
                        getAnnouncementsResult = true,
                        getAnnouncementsError = null,
                        announcements = announcements,
                        isAnnouncementLoadable = true
                    )
                    uiState.value = mainActivityState
                }
            )
        } else {
            mainActivityState = mainActivityState.copy(
                state = ViewState.IDLE,
                getAnnouncementsResult = false,
                getAnnouncementsError = "Account provisioning not completed. Please reopen the app.",
                isAnnouncementLoadable = true
            )
            uiState.value = mainActivityState
        }
    }

    fun createAnnouncement(title: String, content: String) {
        mainActivityState = mainActivityState.transitionToLoading()
        uiState.value = mainActivityState

        announcementRepository.createAnnouncement(
            title = title,
            content = content,
            onFailure = { error ->
                mainActivityState = mainActivityState.copy(
                    state = ViewState.IDLE,
                    createAnnouncementResult = false,
                    createAnnouncementError = error
                )
                uiState.value = mainActivityState
            },
            onSuccess = { announcement ->
                val announcements = listOf(announcement)
                mainActivityState = mainActivityState.copy(
                    state = ViewState.IDLE,
                    createAnnouncementResult = true,
                    createAnnouncementError = null,
                    announcements = announcements.plus(mainActivityState.announcements)
                )
                uiState.value = mainActivityState
            }
        )
    }

    fun deleteAnnouncement(id: Long) {
        mainActivityState = mainActivityState.transitionToLoading()
        uiState.value = mainActivityState

        announcementRepository.deleteAnnouncement(
            id = id,
            onFailure = { error ->
                mainActivityState = mainActivityState.copy(
                    state = ViewState.IDLE,
                    deleteAnnouncementResult = false,
                    deleteAnnouncementError = error
                )
                uiState.value = mainActivityState
            },
            onSuccess = {
                mainActivityState = mainActivityState.copy(
                    state = ViewState.IDLE,
                    deleteAnnouncementResult = true,
                    deleteAnnouncementError = null,
                    announcements = mainActivityState.announcements.filterNot { it.id == id }
                )
                uiState.value = mainActivityState
            }
        )
    }
}