package io.github.asteriskdevv.bloodmap.dtos

import io.github.asteriskdevv.bloodmap.enums.Role
import io.github.asteriskdevv.bloodmap.enums.StaffApplication

data class Account(
    val id: Long,
    val name: String,
    val role: Role,
    val staffApplication: StaffApplication?,
    val assignedMarker: Long?
) {

}
