package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.ErrorResponseException
import java.net.URI

class DonationIncorrectUserReferenceException() : ErrorResponseException(HttpStatus.FORBIDDEN) {
    init {
        setType(URI.create("urn:bloodmap:donation-incorrect-user-reference"))
        setDetail("Provided donation is not your donation appointment.")
    }
}