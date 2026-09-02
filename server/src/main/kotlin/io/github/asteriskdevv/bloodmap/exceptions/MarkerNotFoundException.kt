package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.ErrorResponseException
import java.net.URI

class MarkerNotFoundException(
    markerId: Long
) : ErrorResponseException(HttpStatus.NOT_FOUND) {
    init {
        setType(URI.create("urn:bloodmap.marker-not-found"))
        setDetail("Marker with ID: $markerId was not found.")
    }
}