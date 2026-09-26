package io.github.asteriskdevv.bloodmap.viewmodels

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseUser
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.asteriskdevv.bloodmap.dtos.ApiRequestState
import io.github.asteriskdevv.bloodmap.enums.Role
import io.github.asteriskdevv.bloodmap.models.AccountModels
import io.github.asteriskdevv.bloodmap.models.AuthRepository
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    val apiRequestState = MutableLiveData<ApiRequestState>()
    fun getMyAccount() {
        authRepository.getMyAccount(
            onFailure = { error ->
                apiRequestState.value = ApiRequestState(
                    result = false,
                    errorMessage = error
                )
            },
            onSuccess = { account ->
                apiRequestState.value = ApiRequestState(
                    result = true,
                    signedAccount = account.toModels()
                )
            }
        )
    }

    fun getMyDonations() {
        authRepository.getMyDonations(
            onFailure = { error ->
                apiRequestState.value = ApiRequestState(
                    result = false,
                    errorMessage = error
                )
            },
            onSuccess = { donations ->
                apiRequestState.value = ApiRequestState(
                    result = true,
                    donations = donations
                )
            }
        )
    }

//    fun
}