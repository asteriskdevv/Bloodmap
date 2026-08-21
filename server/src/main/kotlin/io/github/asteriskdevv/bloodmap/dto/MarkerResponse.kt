package io.github.asteriskdevv.bloodmap.dto

import io.github.asteriskdevv.bloodmap.entities.Marker
import io.github.asteriskdevv.bloodmap.enums.BloodType

data class MarkerResponse(
    val id: Long,
    val name: String,
    val lat: Double,
    val lng: Double,
    val shortages: List<BloodType>
) {
    companion object {
        fun convertFrom(marker: Marker) : MarkerResponse {
            return MarkerResponse(requireNotNull(marker.id), marker.name, marker.lat, marker.lng, marker.shortages.toList())
        }
    }
}
