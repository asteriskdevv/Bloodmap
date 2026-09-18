package io.github.asteriskdevv.bloodmap.models

import io.github.asteriskdevv.bloodmap.enums.Role
import io.github.asteriskdevv.bloodmap.enums.StaffApplication

data class User(
    val id: Long,
    val name: String,
    val role: Role,
    val staffApplication: StaffApplication?
) : AccountModels
