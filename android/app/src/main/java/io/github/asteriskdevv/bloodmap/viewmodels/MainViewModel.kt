package io.github.asteriskdevv.bloodmap.viewmodels

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseUser
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.asteriskdevv.bloodmap.models.AuthRepository
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    fun getIdToken(user: FirebaseUser) : String {
        val idToken = authRepository.getToken(user)
//        if(idToken == null)
        return requireNotNull(idToken)
    }

    fun getMyAccount(idToken: String) {

    }
}