package io.github.asteriskdevv.bloodmap.dto

import io.github.asteriskdevv.bloodmap.entities.Marker
import jakarta.validation.constraints.DecimalMax
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class MarkerRequest(
    @NotBlank
    @Size(max = 100)
    val name: String,
    @DecimalMin("-90")
    @DecimalMax("90")
    val lat: Double,
    @DecimalMin("-180")
    @DecimalMax("180")
    val lng: Double
) {
    fun toEntity() : Marker {
        return Marker(name = name.trim(), lat = lat, lng = lng)
    }
}
