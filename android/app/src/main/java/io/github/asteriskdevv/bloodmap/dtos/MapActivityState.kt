package io.github.asteriskdevv.bloodmap.dtos

import io.github.asteriskdevv.bloodmap.enums.ViewState

data class MapActivityState(
    val state: ViewState = ViewState.IDLE
)