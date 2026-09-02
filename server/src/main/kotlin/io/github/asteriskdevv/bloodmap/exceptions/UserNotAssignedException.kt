package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.ErrorResponseException
import java.net.URI

class UserNotAssignedException() : ErrorResponseException(HttpStatus.FORBIDDEN) {
    init {
        setType(URI.create("urn:bloodmap:user-not-assigned"))
        setDetail("User is not assigned to the marker.")
    }
}