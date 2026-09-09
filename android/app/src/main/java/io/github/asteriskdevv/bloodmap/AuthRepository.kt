package io.github.asteriskdevv.bloodmap

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.firebase.Firebase
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import javax.inject.Inject

class AuthRepository @Inject constructor() {
    private var auth = Firebase.auth
    private val authState = MutableLiveData<AuthState>()

    fun getAuthState() : LiveData<AuthState?> {
        return authState
    }
    fun loginFirebase(email: String, pw: String) {
        auth.signInWithEmailAndPassword(email, pw).addOnCompleteListener { task ->
            if(task.isSuccessful) {
                authState.value = AuthState(AuthResult.AUTHORIZED, null)
            } else {
                authState.value = AuthState(AuthResult.LOGIN_FAILED, task.exception!!.message)
            }
        }
    }

    fun registerFirebase(email: String, pw: String, name: String) {
        auth.createUserWithEmailAndPassword(email, pw).addOnCompleteListener { task ->
            if(task.isSuccessful) {
                auth.currentUser!!.updateProfile(UserProfileChangeRequest.Builder()
                    .setDisplayName(name).build()).addOnCompleteListener { task ->
                    if(task.isSuccessful) {
                        authState.value = AuthState(AuthResult.AUTHORIZED, null)
                    } else {
                        authState.value = AuthState(AuthResult.UPDATE_FAILED, task.exception!!.message)
                        auth.currentUser!!.delete()
                    }
                }
            } else {
                authState.value = AuthState(AuthResult.REGISTRATION_FAILED, task.exception!!.message)
            }
        }
    }
}