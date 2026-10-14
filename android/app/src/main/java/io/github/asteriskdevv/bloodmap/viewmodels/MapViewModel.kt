package io.github.asteriskdevv.bloodmap.viewmodels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.asteriskdevv.bloodmap.dtos.MapActivityState
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.models.MapRepository
import javax.inject.Inject

@HiltViewModel
class MapViewModel @Inject constructor(
    private val mapRepository: MapRepository
) : ViewModel() {
    private var mapActivityState = MapActivityState()
    var uiState = MutableLiveData<MapActivityState>()

    fun transitionToLoading() {
        mapActivityState = mapActivityState.copy(
            state = ViewState.LOADING
        )
        uiState.value = mapActivityState
    }
    fun getAllMarkers() {
        mapRepository.getAllMarkers(
            onFailure = {

            },
            onSuccess = {

            }
        )
    }
}