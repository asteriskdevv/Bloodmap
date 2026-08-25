package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

@ResponseStatus(value = HttpStatus.CONFLICT)
class UserNotAppliedOrApprovedException() : RuntimeException() {
    override val message = "User is not applied or already approved for Staff."
}