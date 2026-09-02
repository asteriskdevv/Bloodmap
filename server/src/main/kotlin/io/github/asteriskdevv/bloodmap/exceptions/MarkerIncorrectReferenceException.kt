package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.ErrorResponseException
import java.net.URI

class MarkerIncorrectReferenceException(
    markerId: Long?
) : ErrorResponseException(HttpStatus.FORBIDDEN) {
    init {
        setType(URI.create("urn:bloodmap:marker-incorrect-reference"))
        setDetail("Marker with ID: $markerId is not assigned to this user.")
    }
}