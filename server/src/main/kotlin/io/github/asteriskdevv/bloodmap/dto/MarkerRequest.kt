package io.github.asteriskdevv.bloodmap.dto

import io.github.asteriskdevv.bloodmap.entities.Marker

data class MarkerRequest(
    val name: String,
    val lat: Double,
    val lng: Double
) {
    companion object {
        fun toEntity(markerRequest: MarkerRequest) : Marker {
            return Marker(name = markerRequest.name, lat = markerRequest.lat, lng = markerRequest.lng)
        }
    }
}
