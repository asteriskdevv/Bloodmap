package io.github.asteriskdevv.bloodmap.repositories

import io.github.asteriskdevv.bloodmap.entities.Donation
import org.springframework.data.jpa.repository.JpaRepository

interface DonationRepository : JpaRepository<Donation, Long> {
}