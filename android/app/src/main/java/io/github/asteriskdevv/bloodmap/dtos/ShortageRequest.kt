package io.github.asteriskdevv.bloodmap.dtos

import io.github.asteriskdevv.bloodmap.enums.BloodType

data class ShortageRequest(
    val shortages: Set<BloodType>
)
