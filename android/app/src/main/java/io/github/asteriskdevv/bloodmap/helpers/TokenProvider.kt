package io.github.asteriskdevv.bloodmap.helpers

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import javax.inject.Inject

class TokenProvider @Inject constructor() {
    private val auth = Firebase.auth

    fun getToken(forceRefresh: Boolean = false, onResult: (Result<String>) -> Unit) {
        val user = auth.currentUser
        if(user == null) {
            onResult(Result.failure(IllegalStateException("User not authenticated")))
            return
        }

        user.getIdToken(forceRefresh)
            .addOnCompleteListener { task ->
                if(task.isSuccessful) {
                    if(task.result.token == null) onResult(Result.failure(IllegalStateException("An empty idToken was returned")))
                    else {
                        val idToken = task.result.token
                        onResult(Result.success("Bearer $idToken"))
                    }
                } else {
                    onResult(Result.failure(task.exception ?: IllegalStateException("Failed to retrieve an ID token")))
                }
            }
    }
}