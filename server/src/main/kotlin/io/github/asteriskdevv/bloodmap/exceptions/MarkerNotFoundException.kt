package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

@ResponseStatus(HttpStatus.NOT_FOUND)
class MarkerNotFoundException(
    val markerId: Long
) : RuntimeException() {
    override val message: String = "Marker with ID: $markerId not found"
}