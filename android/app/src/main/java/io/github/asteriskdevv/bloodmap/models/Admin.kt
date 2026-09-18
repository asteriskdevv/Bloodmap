package io.github.asteriskdevv.bloodmap.models

import io.github.asteriskdevv.bloodmap.enums.Role

data class Admin(
    val id: Long,
    val name: String,
    val role: Role
) : AccountModels
