package io.github.asteriskdevv.bloodmap

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton

class AuthRepository @Inject constructor() {
    private var auth = Firebase.auth
    private val user = MutableLiveData<FirebaseUser?>()

    fun getUser() : LiveData<FirebaseUser?> {
        return user
    }
    fun loginFirebase(email: String, pw: String) {

    }

    fun registerFirebase(email: String, pw: String, name: String) {
        auth.createUserWithEmailAndPassword(email, pw).addOnCompleteListener { task ->
            if(task.isSuccessful) {
                auth.currentUser!!.updateProfile(UserProfileChangeRequest.Builder()
                    .setDisplayName(name).build()).addOnCompleteListener { task ->
                        if(task.isSuccessful) {
                            user.value = auth.currentUser
                        } else {
                            user.value = null
                            auth.currentUser!!.delete()
                        }
                }
            } else {
                user.value = null
            }
        }
    }
}