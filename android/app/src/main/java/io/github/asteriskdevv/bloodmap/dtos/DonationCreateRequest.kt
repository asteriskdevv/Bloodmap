package io.github.asteriskdevv.bloodmap.dtos

import java.time.Instant

data class DonationCreateRequest(
    val markerId: Long,
    val scheduledAt: Instant
)
