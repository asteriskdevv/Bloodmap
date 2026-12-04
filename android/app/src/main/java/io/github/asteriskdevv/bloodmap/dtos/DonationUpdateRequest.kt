package io.github.asteriskdevv.bloodmap.dtos

import io.github.asteriskdevv.bloodmap.enums.BloodType
import io.github.asteriskdevv.bloodmap.enums.DonationStatus
import java.time.Instant

data class DonationUpdateRequest(
    val donationStatus: DonationStatus,
    val donorBloodType: BloodType?,
    val donatedAt: Instant?
)
