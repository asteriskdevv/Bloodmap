package io.github.asteriskdevv.bloodmap.stateObjects

import io.github.asteriskdevv.bloodmap.enums.ViewState

interface ActivityStates {
    fun transitionToLoading() : ActivityStates
    fun resetResults() : ActivityStates
}