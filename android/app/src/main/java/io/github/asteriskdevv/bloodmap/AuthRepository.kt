package io.github.asteriskdevv.bloodmap

import androidx.credentials.Credential
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.lifecycleScope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch
import javax.inject.Inject

class AuthRepository @Inject constructor() {
    private var auth = Firebase.auth
    private val authState = MutableLiveData<AuthState>()

    fun getAuthState() : LiveData<AuthState?> {
        return authState
    }
    fun loginFirebase(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            if(task.isSuccessful) {
                authState.value = AuthState(AuthResult.AUTHORIZED, null)
            } else {
                authState.value = AuthState(AuthResult.LOGIN_FAILED, task.exception!!.message)
            }
        }
    }

    fun registerFirebase(email: String, password: String, name: String) {
        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            if(task.isSuccessful) {
                updateNameFirebase(name)
            } else {
                authState.value = AuthState(AuthResult.REGISTRATION_FAILED, task.exception!!.message)
            }
        }
    }

    fun updateNameFirebase(name: String) {
        auth.currentUser!!.updateProfile(UserProfileChangeRequest.Builder()
            .setDisplayName(name).build()).addOnCompleteListener { task ->
            if(task.isSuccessful) {
                authState.value = AuthState(AuthResult.AUTHORIZED, null)
            } else {
                authState.value = AuthState(AuthResult.UPDATE_FAILED, task.exception!!.message)
            }
        }
    }

    fun loginFirebaseViaGoogle(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if(task.isSuccessful) {
                    authState.value = AuthState(AuthResult.AUTHORIZED, null)
                } else {
                    authState.value = AuthState(AuthResult.LOGIN_FAILED, task.exception!!.message)
                }
            }
    }
}