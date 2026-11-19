package io.github.asteriskdevv.bloodmap.schedulers

import io.github.asteriskdevv.bloodmap.enums.DonationStatus
import io.github.asteriskdevv.bloodmap.repositories.DonationRepository
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.concurrent.TimeUnit

@Component
class DonationScheduler(
    private val donationRepository: DonationRepository
) {
    @Transactional(readOnly = false)
    @Scheduled(fixedRate = 2, timeUnit = TimeUnit.HOURS)
    fun cancelMissedDonations() {
        val donations = donationRepository.findMissedDonations(
            expiry = (Instant.now().minus(2, ChronoUnit.HOURS)),
            status = DonationStatus.PENDING
        )

        for(donation in donations) {
            donation.donationStatus = DonationStatus.CANCELLED
        }
    }
}