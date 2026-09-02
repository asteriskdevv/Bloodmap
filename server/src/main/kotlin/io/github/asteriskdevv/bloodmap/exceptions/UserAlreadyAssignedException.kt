package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.ErrorResponseException
import java.net.URI

class UserAlreadyAssignedException() : ErrorResponseException(HttpStatus.CONFLICT) {
    init {
        setType(URI.create("urn:bloodmap:user-already-assigned"))
        setDetail("User is already assigned to a marker.")
    }
}