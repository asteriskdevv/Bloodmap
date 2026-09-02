package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.ErrorResponseException
import java.net.URI

class DonationIncorrectUserException() : ErrorResponseException(HttpStatus.FORBIDDEN) {
    init {
        setType(URI.create("urn:bloodmap:donation-incorrect-user"))
        setDetail("Provided donation is not your donation appointment.")
    }
}