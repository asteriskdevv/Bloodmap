package io.github.asteriskdevv.bloodmap.models

import io.github.asteriskdevv.bloodmap.enums.Role

interface AccountModels {
    val id: Long
    val name: String
    val role: Role
}