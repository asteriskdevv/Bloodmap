package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

@ResponseStatus(HttpStatus.CONFLICT)
class UserAlreadyAppliedOrApprovedException() : RuntimeException() {
    override val message = "User already applied or approved for staff application"
}