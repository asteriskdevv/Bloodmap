package io.github.asteriskdevv.bloodmap.auth

data class SignInRequest(
    val email: String,
    val password: String,
    val returnSecureToken: Boolean = true,
)
