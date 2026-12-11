package io.github.asteriskdevv.bloodmap.stateObjects

interface ActivityStates {
    fun transitionToLoading() : ActivityStates
    fun resetResults() : ActivityStates
}