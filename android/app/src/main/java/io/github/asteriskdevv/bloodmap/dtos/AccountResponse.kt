package io.github.asteriskdevv.bloodmap.dtos

import io.github.asteriskdevv.bloodmap.enums.Role
import io.github.asteriskdevv.bloodmap.enums.StaffApplication
import io.github.asteriskdevv.bloodmap.models.AccountModels
import io.github.asteriskdevv.bloodmap.models.Admin
import io.github.asteriskdevv.bloodmap.models.Staff
import io.github.asteriskdevv.bloodmap.models.User

data class AccountResponse(
    val id: Long,
    val name: String,
    val role: Role,
    val staffApplication: StaffApplication?,
    val assignedMarkerName: String?
) {
    fun toModels() : AccountModels {
        when(role) {
            Role.USER -> return User(id, name, role, staffApplication)
            Role.STAFF -> return Staff(id, name, role, assignedMarkerName)
            Role.ADMIN -> return Admin(id, name, role)
        }
    }
}
