package io.github.asteriskdevv.bloodmap.viewmodels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.asteriskdevv.bloodmap.dtos.MapActivityState
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.models.AuthRepository
import io.github.asteriskdevv.bloodmap.models.MapRepository
import javax.inject.Inject

@HiltViewModel
class MapViewModel @Inject constructor(
    private val mapRepository: MapRepository,
    private val authRepository: AuthRepository
) : ViewModel() {
    private var mapActivityState = MapActivityState()
    var uiState = MutableLiveData<MapActivityState>()

    fun clearCache() {
        authRepository.clearCache()
    }

    fun resetResults() {
        mapActivityState = mapActivityState.copy(
            getMyAccountResult = null,
            getAllMarkersResult = null
        )
        uiState.value = mapActivityState
    }

    fun transitionToLoading() {
        mapActivityState = mapActivityState.copy(
            state = ViewState.LOADING
        )
        uiState.value = mapActivityState
    }

    fun getMyAccount() {
        transitionToLoading()

        authRepository.getMyAccount(
            onFailure = { error ->
                mapActivityState = mapActivityState.copy(
                    state = ViewState.IDLE,
                    getMyAccountResult = false,
                    getMyAccountError = error,
                    signedAccount = null
                )
                uiState.value = mapActivityState
            },
            onSuccess = { account ->
                mapActivityState = mapActivityState.copy(
                    state = ViewState.IDLE,
                    getMyAccountResult = true,
                    getMyAccountError = null,
                    signedAccount = account.toModels()
                )
                uiState.value = mapActivityState
            }
        )
    }
    fun getAllMarkers() {
        transitionToLoading()

        mapRepository.getAllMarkers(
            onFailure = { error ->
                mapActivityState = mapActivityState.copy(
                    state = ViewState.IDLE,
                    getAllMarkersResult = false,
                    getAllMarkersError = error
                )
                uiState.value = mapActivityState
            },
            onSuccess = { markers ->
                mapActivityState = mapActivityState.copy(
                    state = ViewState.IDLE,
                    getAllMarkersResult = true,
                    getAllMarkersError = null,
                    markers = markers
                )
                uiState.value = mapActivityState
            }
        )
    }
}