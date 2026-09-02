package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.ErrorResponseException
import java.net.URI

class MarkerAlreadyExistsException(
    markerName: String
) : ErrorResponseException(HttpStatus.CONFLICT) {
    init {
        setType(URI.create("urn:bloodmap:marker-already-exists"))
        setDetail("Marker with name: $markerName already exists.")
    }
}