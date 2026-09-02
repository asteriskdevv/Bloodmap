package io.github.asteriskdevv.bloodmap.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.ErrorResponseException
import java.net.URI

class AnnouncementNotFoundException() : ErrorResponseException(HttpStatus.NOT_FOUND) {
    init {
        setType(URI.create("urn:bloodmap:announcement-not-found"))
        setDetail("Announcement was not found.")
    }
}