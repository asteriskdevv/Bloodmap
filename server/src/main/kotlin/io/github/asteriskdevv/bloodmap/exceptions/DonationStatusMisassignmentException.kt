package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.ErrorResponseException
import java.net.URI

class DonationStatusMisassignmentException() : ErrorResponseException(HttpStatus.BAD_REQUEST) {
    init {
        setType(URI.create("urn:bloodmap:donation-status-misassignment"))
        setDetail("Donation status should not remain as PENDING.")
    }
}