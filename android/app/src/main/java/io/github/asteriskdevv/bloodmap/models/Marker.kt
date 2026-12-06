package io.github.asteriskdevv.bloodmap.models

import com.google.android.gms.maps.model.LatLng
import io.github.asteriskdevv.bloodmap.enums.BloodType

data class Marker(
    val id: Long,
    val name: String,
    val lat: Double,
    val lng: Double,
    val shortages: Set<BloodType>
) {
    fun toLatLng() : LatLng {
        return LatLng(lat, lng)
    }
}
