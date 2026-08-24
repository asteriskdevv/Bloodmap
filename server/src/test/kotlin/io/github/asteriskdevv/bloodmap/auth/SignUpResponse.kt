package io.github.asteriskdevv.bloodmap.auth

import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@JsonIgnoreProperties(ignoreUnknown = true)
data class SignUpResponse(
    val idToken: String,
    val localId: String
)
