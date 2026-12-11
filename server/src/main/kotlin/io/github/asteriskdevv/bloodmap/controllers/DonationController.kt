package io.github.asteriskdevv.bloodmap.controllers

import io.github.asteriskdevv.bloodmap.dto.DonationCreateRequest
import io.github.asteriskdevv.bloodmap.dto.DonationResponse
import io.github.asteriskdevv.bloodmap.dto.DonationUpdateRequest
import io.github.asteriskdevv.bloodmap.services.DonationService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.*

@RestController
class DonationController(
    private val donationService: DonationService
) {
    // --- role: ANYONE --- //

    // --- role: USER --- //
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/donations")
    fun postDonation(@AuthenticationPrincipal jwt: Jwt, @Valid @RequestBody donationCreateRequest: DonationCreateRequest) : DonationResponse {
        return donationService.postDonation(jwt, donationCreateRequest)
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/donations/{id}")
    fun deleteDonation(@AuthenticationPrincipal jwt: Jwt, @PathVariable id : Long) {
        donationService.deleteDonation(jwt, id)
    }

    // --- role: STAFF --- //
    @PatchMapping("/donations/{id}")
    fun patchDonation(@AuthenticationPrincipal jwt: Jwt, @PathVariable("id") id: Long, @Valid @RequestBody donationUpdateRequest: DonationUpdateRequest) : DonationResponse {
        return donationService.patchDonation(jwt, id, donationUpdateRequest)
    }

    // --- role: ADMIN --- //
}