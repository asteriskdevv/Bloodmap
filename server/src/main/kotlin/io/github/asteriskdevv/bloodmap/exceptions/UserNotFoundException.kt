package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.ErrorResponseException
import java.net.URI

class UserNotFoundException() : ErrorResponseException(HttpStatus.NOT_FOUND) {
    init {
        setType(URI.create("urn:bloodmap:user-not-found"))
        setDetail("User not found.")
    }
}