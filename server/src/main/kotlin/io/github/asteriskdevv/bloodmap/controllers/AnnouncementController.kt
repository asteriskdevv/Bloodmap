package io.github.asteriskdevv.bloodmap.controllers

import io.github.asteriskdevv.bloodmap.dto.AnnouncementRequest
import io.github.asteriskdevv.bloodmap.dto.AnnouncementResponse
import io.github.asteriskdevv.bloodmap.services.AnnouncementService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
class AnnouncementController(
    private val announcementService: AnnouncementService
) {
    // --- role: ANYONE --- //
    @GetMapping("/announcements")
    fun getAnnouncements(@AuthenticationPrincipal jwt: Jwt) : List<AnnouncementResponse> {
        return announcementService.getAnnouncements(jwt)
    }

    // --- role: USER --- //

    // --- role: STAFF --- //

    // --- role: ADMIN --- //
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/announcements")
    fun createAnnouncement(@AuthenticationPrincipal jwt: Jwt, @Valid @RequestBody announcementRequest: AnnouncementRequest ) : AnnouncementResponse {
        return announcementService.createAnnouncement(jwt, announcementRequest)
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/announcements/{id}")
    fun deleteAnnouncement(@AuthenticationPrincipal jwt: Jwt, @PathVariable id: Long) {
        announcementService.deleteAnnouncement(jwt, id)
    }

}