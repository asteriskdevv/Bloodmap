package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.ErrorResponseException
import java.net.URI

class UserNameRequiredException() : ErrorResponseException(HttpStatus.FORBIDDEN) {
    init {
        setType(URI.create("urn:bloodmap:user-name-required"))
        setDetail("User name is required.")
    }
}