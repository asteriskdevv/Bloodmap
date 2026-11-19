package io.github.asteriskdevv.bloodmap.repositories

import io.github.asteriskdevv.bloodmap.entities.Donation
import io.github.asteriskdevv.bloodmap.entities.Marker
import io.github.asteriskdevv.bloodmap.entities.User
import io.github.asteriskdevv.bloodmap.enums.DonationStatus
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.Instant

interface DonationRepository : JpaRepository<Donation, Long> {
    // --- Finder: Actually finds and returns value --- //
    fun findAllByDonorOrderByScheduledAtAsc(user: User) : List<Donation>

    // --- Questioner: Checks if the value exists --- //
    fun existsByDonorAndDonationStatus(user: User, donationStatus: DonationStatus) : Boolean

    // --- Manual queries: Complex queries that can't be described in method queries --- //
    @Query("SELECT d FROM Donation d WHERE d.marker = :marker AND d.scheduledAt >= :from AND d.scheduledAt < :to ORDER BY d.scheduledAt ASC")
    fun findDonationsByMarkersOfOneDay(@Param("marker") marker: Marker, @Param("from") from: Instant, @Param("to") to: Instant) : List<Donation>

    @Query("SELECT d FROM Donation d WHERE d.scheduledAt <= :expiry AND d.donationStatus = :status")
    fun findMissedDonations(@Param("expiry") expiry: Instant, @Param("status") status: DonationStatus) : List<Donation>
}