package io.github.asteriskdevv.bloodmap.dto

import io.github.asteriskdevv.bloodmap.enums.StaffApplication

data class UserUpdateRequest(
    val applicationDecision: StaffApplication
)
