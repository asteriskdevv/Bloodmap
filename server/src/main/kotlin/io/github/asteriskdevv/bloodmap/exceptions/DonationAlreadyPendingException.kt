package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.ErrorResponseException
import java.net.URI

class DonationAlreadyPendingException() : ErrorResponseException(HttpStatus.CONFLICT) {
    init {
        setType(URI.create("urn:bloodmap:donation-already-pending"))
        setDetail("User already has a donation pending.")
    }
}