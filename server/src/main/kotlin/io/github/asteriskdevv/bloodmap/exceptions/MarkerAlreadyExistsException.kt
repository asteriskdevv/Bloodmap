package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

@ResponseStatus(value = HttpStatus.CONFLICT)
class MarkerAlreadyExistsException(
    val markerName: String
) : RuntimeException() {
    override val message: String = "Marker with name: $markerName already exists"
}