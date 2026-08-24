package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

@ResponseStatus(HttpStatus.CONFLICT)
class UserAlreadyAssignedException() : RuntimeException() {
    override val message = "User is already assigned to a marker"
}