package io.github.asteriskdevv.bloodmap.repositories

import io.github.asteriskdevv.bloodmap.entities.Donation
import io.github.asteriskdevv.bloodmap.entities.User
import io.github.asteriskdevv.bloodmap.enums.DonationStatus
import org.springframework.data.jpa.repository.JpaRepository

interface DonationRepository : JpaRepository<Donation, Long> {
    // --- Finder: Actually finds and returns value --- //
    fun findByDonorAndDonationStatus(user: User, donationStatus: DonationStatus): Donation?

    // --- Questioner: Checks if the value exists --- //
    fun existsByDonorAndDonationStatus(user: User, donationStatus: DonationStatus): Boolean

    // --- Manual queries: Complex queries that can't be described in method queries --- //

}