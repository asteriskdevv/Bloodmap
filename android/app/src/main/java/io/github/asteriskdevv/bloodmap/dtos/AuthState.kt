package io.github.asteriskdevv.bloodmap.dtos

import io.github.asteriskdevv.bloodmap.enums.AuthResult

data class AuthState(
    val authResult: AuthResult,
    val message: String?
)