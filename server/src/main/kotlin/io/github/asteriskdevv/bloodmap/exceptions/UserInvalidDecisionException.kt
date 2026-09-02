package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.ErrorResponseException
import java.net.URI

class UserInvalidDecisionException() : ErrorResponseException(HttpStatus.BAD_REQUEST) {
    init {
        setType(URI.create("urn:bloodmap:user-invalid-decision"))
        setDetail("Provided decision is invalid. Decision should be REJECTED or APPROVED.")
    }
}