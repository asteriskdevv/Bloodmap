package io.github.asteriskdevv.bloodmap.dtos

import io.github.asteriskdevv.bloodmap.enums.BloodType
import io.github.asteriskdevv.bloodmap.enums.DonationStatus
import io.github.asteriskdevv.bloodmap.models.Donation
import java.time.Instant

data class DonationResponse(
    val id: Long,
    val markerId: Long,
    val donorName: String,
    val donationStatus: DonationStatus,
    val donorBloodType: BloodType?,
    val scheduledAt: Instant,
    val donatedAt: Instant?
) {
    fun toDonation() : Donation {
        return Donation(
            id = id,
            markerId = markerId,
            donorName = donorName,
            donationStatus = donationStatus,
            donorBloodType = donorBloodType,
            scheduledAt = scheduledAt,
            donatedAt = donatedAt
        )
    }
}