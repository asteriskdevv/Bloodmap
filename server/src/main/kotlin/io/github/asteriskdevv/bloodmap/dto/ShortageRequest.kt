package io.github.asteriskdevv.bloodmap.dto

import io.github.asteriskdevv.bloodmap.enums.BloodType

data class ShortageRequest(
    val shortages: List<BloodType>
) {
    fun fromListToSet() : Set<BloodType> {
        return shortages.toSet()
    }
}
