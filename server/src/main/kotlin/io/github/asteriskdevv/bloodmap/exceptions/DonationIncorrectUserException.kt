package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

@ResponseStatus(HttpStatus.FORBIDDEN)
class DonationIncorrectUserException() : RuntimeException() {
    override val message = "Provided donation is not your donation appointment."
}