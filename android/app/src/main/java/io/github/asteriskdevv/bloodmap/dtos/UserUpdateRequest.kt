package io.github.asteriskdevv.bloodmap.dtos

import io.github.asteriskdevv.bloodmap.enums.StaffApplication

data class UserUpdateRequest(
    val applicationDecision: StaffApplication
)
