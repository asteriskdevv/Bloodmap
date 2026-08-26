package io.github.asteriskdevv.bloodmap.dto

import jakarta.validation.constraints.Future
import jakarta.validation.constraints.Positive
import java.time.Instant

data class DonationCreateRequest(
    @Positive
    val markerId: Long,
    @Future
    val scheduledAt: Instant
)
