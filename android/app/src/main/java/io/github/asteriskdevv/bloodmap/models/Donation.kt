package io.github.asteriskdevv.bloodmap.models

import io.github.asteriskdevv.bloodmap.enums.BloodType
import io.github.asteriskdevv.bloodmap.enums.DonationStatus
import java.time.Instant

data class Donation(
    val id: Long,
    val markerId: Long,
    val donorName: String,
    val donationStatus: DonationStatus,
    val donorBloodType: BloodType?,
    val scheduledAt: Instant,
    val donatedAt: Instant?
    )
