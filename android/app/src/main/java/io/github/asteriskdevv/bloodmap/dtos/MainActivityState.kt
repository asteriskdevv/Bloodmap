package io.github.asteriskdevv.bloodmap.dtos

import io.github.asteriskdevv.bloodmap.enums.MainViewState
import io.github.asteriskdevv.bloodmap.models.AccountModels
import io.github.asteriskdevv.bloodmap.models.Donation

data class MainActivityState(
    val state: MainViewState = MainViewState.IDLE,
    val getMyAccountResult: Boolean? = null,
    val getMyDonationResult: Boolean? = null,
    val postApplicationResult: Boolean? = null,
    val getMyAccountError: String? = null,
    val getMyDonationError: String? = null,
    val postApplicationError: String? = null,
    val signedAccount: AccountModels? = null,
    val donations: List<Donation>? = null
)
