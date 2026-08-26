package io.github.asteriskdevv.bloodmap.controllers

import io.github.asteriskdevv.bloodmap.dto.DonationCreateRequest
import io.github.asteriskdevv.bloodmap.dto.DonationResponse
import io.github.asteriskdevv.bloodmap.dto.DonationUpdateRequest
import io.github.asteriskdevv.bloodmap.services.DonationService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
class DonationController(
    private val donationService: DonationService
) {
    // --- role: ANYONE --- //

    // --- role: USER --- //
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/donations")
    fun setDonation(@AuthenticationPrincipal jwt: Jwt, @Valid @RequestBody donationCreateRequest: DonationCreateRequest) : DonationResponse {
        return donationService.setDonation(jwt, donationCreateRequest)
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/donations/{id}")
    fun deleteDonation(@AuthenticationPrincipal jwt: Jwt, @PathVariable id : Long) {
        donationService.deleteDonation(jwt, id)
    }

    // --- role: STAFF --- //
    @PatchMapping("/donations/{id}")
    fun updateDonation(@AuthenticationPrincipal jwt: Jwt, @PathVariable("id") id: Long, @Valid @RequestBody donationUpdateRequest: DonationUpdateRequest) : DonationResponse {
        return donationService.updateDonation(jwt, id, donationUpdateRequest)
    }

    // --- role: ADMIN --- //
}