package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

@ResponseStatus(HttpStatus.CONFLICT)
class DonationAlreadyProcessedException() : RuntimeException() {
    override val message = "Donation is already processed."
}