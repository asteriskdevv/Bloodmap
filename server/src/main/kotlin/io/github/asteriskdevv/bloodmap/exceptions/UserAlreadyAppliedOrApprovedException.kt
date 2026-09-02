package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.ErrorResponseException
import java.net.URI

class UserAlreadyAppliedOrApprovedException() : ErrorResponseException(HttpStatus.CONFLICT) {
    init {
        setType(URI.create("urn:bloodmap:user-already-applied-or-approved"))
        setDetail("User already applied or approved for the staff application.")
    }
}