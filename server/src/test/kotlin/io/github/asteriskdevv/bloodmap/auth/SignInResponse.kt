package io.github.asteriskdevv.bloodmap.auth

import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@JsonIgnoreProperties(ignoreUnknown = true)
data class SignInResponse(
    val idToken: String,
    val localId: String,
    val registered: Boolean
)
