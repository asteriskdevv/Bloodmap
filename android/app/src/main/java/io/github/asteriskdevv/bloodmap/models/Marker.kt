package io.github.asteriskdevv.bloodmap.models

import io.github.asteriskdevv.bloodmap.enums.BloodType

data class Marker(
    val id: Long,
    val name: String,
    val lat: Double,
    val lng: Double,
    val shortages: Set<BloodType>
)
