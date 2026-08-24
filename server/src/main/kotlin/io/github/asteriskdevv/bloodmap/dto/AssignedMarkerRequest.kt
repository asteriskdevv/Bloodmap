package io.github.asteriskdevv.bloodmap.dto

import jakarta.validation.constraints.Positive

data class AssignedMarkerRequest(
    @Positive
    val markerId: Long
)
