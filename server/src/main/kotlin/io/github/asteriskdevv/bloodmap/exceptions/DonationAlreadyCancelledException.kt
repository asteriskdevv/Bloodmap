package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.ErrorResponseException
import java.net.URI


class DonationAlreadyCancelledException() : ErrorResponseException(HttpStatus.CONFLICT) {
    init {
        setType(URI.create("urn:bloodmap:donation-already-cancelled"))
        setDetail("Donation is already cancelled.")
    }
}