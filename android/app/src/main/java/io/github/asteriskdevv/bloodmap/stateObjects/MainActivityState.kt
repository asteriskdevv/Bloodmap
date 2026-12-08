package io.github.asteriskdevv.bloodmap.stateObjects

import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.models.AccountModels
import io.github.asteriskdevv.bloodmap.models.Announcement
import io.github.asteriskdevv.bloodmap.models.Donation
import io.github.asteriskdevv.bloodmap.models.User

data class MainActivityState(
    val state: ViewState = ViewState.IDLE,
    val getMyAccountResult: Boolean? = null,
    val getMyAccountError: String? = null,
    val getAnnouncementsResult: Boolean? = null,
    val getAnnouncementsError: String? = null,
    val createAnnouncementResult: Boolean? = null,
    val createAnnouncementError: String? = null,
    val deleteAnnouncementResult: Boolean? = null,
    val deleteAnnouncementError: String? = null,

    val signedAccount: AccountModels? = null,
    val announcements: List<Announcement> = emptyList(),
    val isAnnouncementLoadable: Boolean = false
) : ActivityStates {
    override fun transitionToLoading() : MainActivityState {
        return this.copy(state = ViewState.LOADING)
    }

    override fun resetResults() : MainActivityState {
        return MainActivityState(
            state = state,
            signedAccount = signedAccount,
            announcements = announcements,
            isAnnouncementLoadable = isAnnouncementLoadable
        )
    }
}
