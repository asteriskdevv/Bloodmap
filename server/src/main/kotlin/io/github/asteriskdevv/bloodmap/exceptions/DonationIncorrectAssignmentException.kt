package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

@ResponseStatus(HttpStatus.FORBIDDEN)
class DonationIncorrectAssignmentException() : RuntimeException() {
    override val message = "Staff is not assigned to this donation's marker."
}