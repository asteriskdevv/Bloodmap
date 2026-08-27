package io.github.asteriskdevv.bloodmap.controllers

import io.github.asteriskdevv.bloodmap.dto.DonationResponse
import io.github.asteriskdevv.bloodmap.dto.MarkerRequest
import io.github.asteriskdevv.bloodmap.dto.MarkerResponse
import io.github.asteriskdevv.bloodmap.dto.ShortageRequest
import io.github.asteriskdevv.bloodmap.enums.BloodType
import io.github.asteriskdevv.bloodmap.services.MarkerService
import jakarta.validation.Valid
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate
import java.time.ZoneId

@RestController
class MarkerController(
    private val markerService: MarkerService
) {
    // --- role: ANYONE --- //
    @GetMapping("/markers")
    fun getMarkers(@RequestParam(required = false) shortages: List<BloodType>?): List<MarkerResponse> {
        if(shortages.isNullOrEmpty()) return markerService.getAllMarkers()
        else return markerService.getAllMarkersWithShortages(shortages)
//        return markerService.getAllMarkers()
    }

    @GetMapping("/markers/{id}")
    fun getMarkerById(@PathVariable("id") id: Long) : MarkerResponse {
        return markerService.getMarker(id)
    }

    // --- role: STAFF --- //
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PutMapping("/markers/{id}/shortages")
    fun putShortages(@AuthenticationPrincipal jwt: Jwt, @PathVariable("id") id: Long, @RequestBody shortageRequest: ShortageRequest) {
        markerService.putShortages(jwt, id, shortageRequest)
    }

    @GetMapping("/markers/{id}/donations")
    fun getMarkersDonations(@AuthenticationPrincipal jwt: Jwt,
                            @PathVariable("id") id: Long,
                            @RequestParam(required = true) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) date: LocalDate,
                            @RequestParam(required = true) zone: ZoneId
    ): List<DonationResponse> {
        return markerService.getMarkersDonations(jwt, id, date, zone)
    }


    // --- role: ADMIN --- //
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/markers")
    fun createMarker(@AuthenticationPrincipal jwt: Jwt, @Valid @RequestBody markerRequest: MarkerRequest) : MarkerResponse {
        return markerService.setMarker(jwt, markerRequest)
    }

    @PutMapping("/markers/{id}")
    fun updateMarker(@AuthenticationPrincipal jwt: Jwt, @PathVariable("id") id: Long, @Valid @RequestBody markerRequest: MarkerRequest) : MarkerResponse {
        return markerService.putMarker(jwt, id, markerRequest)
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/markers/{id}")
    fun deleteMarker(@AuthenticationPrincipal jwt: Jwt, @PathVariable("id") id: Long) {
        markerService.deleteMarker(jwt, id)
    }

//    @GetMapping("/deletedMarkers")
//    fun getDeletedMarkers(): List<MarkerResponse> {
//        return markerService.getDeletedMarkers()
//    }
}