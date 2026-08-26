package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
class DonationStatusMisassignmentException() : RuntimeException() {
    override val message = "Donation status is should not remain PENDING."
}