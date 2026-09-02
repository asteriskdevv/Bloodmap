package io.github.asteriskdevv.bloodmap.exceptions

import io.github.asteriskdevv.bloodmap.enums.Role
import org.springframework.http.HttpStatus
import org.springframework.web.ErrorResponseException
import java.net.URI

class UserIncorrectRoleException(given: Role, required: Role) : ErrorResponseException(HttpStatus.FORBIDDEN) {
    init {
        val givenRole: String = given.name
        val requiredRole: String = required.name
        setType(URI.create("urn:bloodmap:user-incorrect-role"))
        setDetail("Incorrect role provided. User role: $givenRole, Required role: $requiredRole")
    }
}