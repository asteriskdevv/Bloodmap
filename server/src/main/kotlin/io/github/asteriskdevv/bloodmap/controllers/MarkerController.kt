package io.github.asteriskdevv.bloodmap.controllers

import io.github.asteriskdevv.bloodmap.dto.MarkerResponse
import io.github.asteriskdevv.bloodmap.enums.BloodType
import io.github.asteriskdevv.bloodmap.services.MarkerService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
class MarkerController(
    private val markerService: MarkerService
) {
    @GetMapping("/markers")
    fun getMarkers(@RequestParam(required = false) shortage: List<BloodType>): List<MarkerResponse> {
        if(shortage == null) return markerService.getAllMarkers()
        else return markerService.getAllMarkersWithShortage(shortage)
//        return markerService.getAllMarkers()
    }

    @GetMapping("/markers/{id}")
    fun getMarkerById(@PathVariable("id") id: Long) : MarkerResponse {
        return markerService.getMarker(id)
    }


//    @GetMapping("/deletedMarkers")
//    fun getDeletedMarkers(): List<MarkerResponse> {
//        return markerService.getDeletedMarkers()
//    }
}