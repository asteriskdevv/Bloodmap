package io.github.asteriskdevv.bloodmap.dto

import io.github.asteriskdevv.bloodmap.entities.User
import io.github.asteriskdevv.bloodmap.enums.Role
import io.github.asteriskdevv.bloodmap.enums.StaffApplication

data class UserResponse(
    val id: Long,
    val name: String,
    val role: Role,
    val staffApplication: StaffApplication?,
    val assignedMarkerName: String?
) {
    companion object {
        fun convertFrom(user: User): UserResponse {
            return UserResponse(requireNotNull(user.id), user.name, user.role, user.staffApplication, user.assignedMarker?.name)
        }
    }
}
