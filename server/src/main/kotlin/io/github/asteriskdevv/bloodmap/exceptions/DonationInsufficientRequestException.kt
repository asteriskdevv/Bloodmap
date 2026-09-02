package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.ErrorResponseException
import java.net.URI

class DonationInsufficientRequestException() : ErrorResponseException(HttpStatus.BAD_REQUEST) {
    init {
        setType(URI.create("urn:bloodmap:donation-insufficient-request"))
        setDetail("Request is missing required fields.")
    }
}