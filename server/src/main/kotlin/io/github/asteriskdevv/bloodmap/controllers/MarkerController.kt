package io.github.asteriskdevv.bloodmap.controllers

import io.github.asteriskdevv.bloodmap.dto.MarkerRequest
import io.github.asteriskdevv.bloodmap.dto.MarkerResponse
import io.github.asteriskdevv.bloodmap.dto.ShortageRequest
import io.github.asteriskdevv.bloodmap.enums.BloodType
import io.github.asteriskdevv.bloodmap.services.MarkerService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
class MarkerController(
    private val markerService: MarkerService
) {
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

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/markers")
    fun createMarker(@Valid @RequestBody markerRequest: MarkerRequest) : MarkerResponse {
        return markerService.setMarker(markerRequest)
    }

    @PutMapping("/markers/{id}")
    fun updateMarker(@PathVariable("id") id: Long, @Valid @RequestBody markerRequest: MarkerRequest) : MarkerResponse {
        return markerService.putMarker(id, markerRequest)
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PutMapping("/markers/{id}/shortages")
    fun putShortages(@PathVariable("id") id: Long, @RequestBody shortageRequest: ShortageRequest) {
        markerService.putShortages(id, shortageRequest)
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/markers/{id}")
    fun deleteMarker(@PathVariable("id") id: Long) {
        markerService.deleteMarker(id)
    }

//    @GetMapping("/deletedMarkers")
//    fun getDeletedMarkers(): List<MarkerResponse> {
//        return markerService.getDeletedMarkers()
//    }
}