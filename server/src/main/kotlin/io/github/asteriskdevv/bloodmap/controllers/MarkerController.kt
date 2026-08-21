package io.github.asteriskdevv.bloodmap.controllers

import io.github.asteriskdevv.bloodmap.dto.MarkerResponse
import io.github.asteriskdevv.bloodmap.services.MarkerService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class MarkerController(
    private val markerService: MarkerService
) {
    @GetMapping("/markers")
    fun getMarkers(): List<MarkerResponse> {
        return markerService.getAllMarkers()
    }
}