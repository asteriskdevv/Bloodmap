package io.github.asteriskdevv.bloodmap.exceptions

import io.github.asteriskdevv.bloodmap.enums.Role
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
class UserIncorrectRoleException(given: Role, required: Role) : RuntimeException() {
    val givenRole: String = given.name
    val requiredRole: String = required.name
    override val message = "Incorrect role provided. User role: $givenRole, Required role: $requiredRole"
}