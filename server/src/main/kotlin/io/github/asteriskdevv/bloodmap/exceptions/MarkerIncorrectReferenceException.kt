package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

@ResponseStatus(value = HttpStatus.FORBIDDEN)
class MarkerIncorrectReferenceException(
    val markerId: Long?
) : RuntimeException() {
    override val message = "Marker: $markerId is not assigned to this user"
}