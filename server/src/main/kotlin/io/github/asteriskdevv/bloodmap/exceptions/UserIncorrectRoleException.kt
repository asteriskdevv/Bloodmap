package io.github.asteriskdevv.bloodmap.exceptions

import io.github.asteriskdevv.bloodmap.enums.Role

class UserInsufficientPermissionException(given: Role, required: Role) : RuntimeException() {
    val givenRole: String = given.name
    val requiredRole: String = required.name
    override val message = "Insufficient permission. User role: $givenRole, Required role: $requiredRole"
}