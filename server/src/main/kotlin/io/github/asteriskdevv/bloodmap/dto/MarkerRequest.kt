package io.github.asteriskdevv.bloodmap.dto

import io.github.asteriskdevv.bloodmap.entities.Marker
import jakarta.validation.constraints.DecimalMax
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotBlank

data class MarkerRequest(
    @NotBlank
    val name: String,
    @DecimalMin("-90")
    @DecimalMax("90")
    val lat: Double,
    @DecimalMin("-180")
    @DecimalMax("180")
    val lng: Double
) {
    companion object {
        fun toEntity(markerRequest: MarkerRequest) : Marker {
            return Marker(name = markerRequest.name.trim(), lat = markerRequest.lat, lng = markerRequest.lng)
        }
    }
}
