package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.ErrorResponseException
import java.net.URI

class UserNotAppliedOrApprovedException() : ErrorResponseException(HttpStatus.CONFLICT) {
    init {
        setType(URI.create("urn:bloodmap:user-not-applied-or-approved"))
        setDetail("User is not applied or already approved for Staff.")
    }
}