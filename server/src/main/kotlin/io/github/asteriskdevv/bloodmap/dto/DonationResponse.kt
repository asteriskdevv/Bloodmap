package io.github.asteriskdevv.bloodmap.dto

import io.github.asteriskdevv.bloodmap.entities.Donation
import io.github.asteriskdevv.bloodmap.enums.BloodType
import io.github.asteriskdevv.bloodmap.enums.DonationStatus
import jakarta.validation.constraints.Future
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
    companion object {
        fun convertFrom(donation: Donation) : DonationResponse {
            return DonationResponse(requireNotNull(donation.id),
                requireNotNull(donation.marker.id),
                donation.donor.name,
                donation.donationStatus,
                donation.donorBloodType,
                donation.scheduledAt,
                donation.donatedAt)
        }
    }
}
