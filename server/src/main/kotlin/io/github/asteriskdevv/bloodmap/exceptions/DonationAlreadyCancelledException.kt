package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

@ResponseStatus(value = HttpStatus.CONFLICT)
class DonationAlreadyCancelledException() : RuntimeException() {
    override val message = "Donation is already cancelled."
}