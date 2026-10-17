package io.github.asteriskdevv.bloodmap.dtos

import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.models.AccountModels
import io.github.asteriskdevv.bloodmap.models.Marker

data class MapActivityState(
    val state: ViewState = ViewState.IDLE,
    val getMyAccountResult: Boolean? = null,
    val getMyAccountError: String? = null,
    val getAllMarkersResult: Boolean? = null,
    val getAllMarkersError: String? = null,

    val signedAccount: AccountModels? = null,
    val markers: List<Marker>? = null
)