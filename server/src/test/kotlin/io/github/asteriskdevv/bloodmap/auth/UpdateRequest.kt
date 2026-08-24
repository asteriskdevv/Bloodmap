package io.github.asteriskdevv.bloodmap.auth

data class UpdateRequest(
    val idToken: String,
    val displayName: String,
    val returnSecureToken: Boolean = true
)
