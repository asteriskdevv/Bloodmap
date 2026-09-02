package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.ErrorResponseException
import java.net.URI

class DonationIncorrectAssignmentException() : ErrorResponseException(HttpStatus.FORBIDDEN) {
    init {
        setType(URI.create("urn:bloodmap:donation-incorrect-assignment"))
        setDetail("Staff is not assigned to this donation's marker.")
    }
}