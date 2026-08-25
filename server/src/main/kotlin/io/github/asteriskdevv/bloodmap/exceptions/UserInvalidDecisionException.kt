package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
class UserInvalidDecisionException() : RuntimeException() {
    override val message = "Provided decision is not valid. decision should be REJECTED or APPROVED."
}