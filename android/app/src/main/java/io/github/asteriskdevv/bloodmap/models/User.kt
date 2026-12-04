package io.github.asteriskdevv.bloodmap.models

import io.github.asteriskdevv.bloodmap.enums.Role
import io.github.asteriskdevv.bloodmap.enums.StaffApplication

data class User(
    override val id: Long,
    override val name: String,
    override val role: Role,
    val staffApplication: StaffApplication?
) : AccountModels
