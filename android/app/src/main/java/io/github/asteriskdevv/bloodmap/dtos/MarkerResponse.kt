package io.github.asteriskdevv.bloodmap.dtos

import io.github.asteriskdevv.bloodmap.enums.BloodType
import io.github.asteriskdevv.bloodmap.models.Marker

data class MarkerResponse(
    val id: Long,
    val name: String,
    val lat: Double,
    val lng: Double,
    val shortages: Set<BloodType>
) {
    fun toMarker() : Marker {
        return Marker(
            id = id,
            name = name,
            lat = lat,
            lng = lng,
            shortages = shortages
        )
    }
}
