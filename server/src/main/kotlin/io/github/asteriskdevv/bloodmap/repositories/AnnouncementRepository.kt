package io.github.asteriskdevv.bloodmap.repositories

import io.github.asteriskdevv.bloodmap.dto.AnnouncementResponse
import io.github.asteriskdevv.bloodmap.entities.Announcement
import org.springframework.data.jpa.repository.JpaRepository

interface AnnouncementRepository : JpaRepository<Announcement, Long> {
    // --- Finder: Actually finds and returns value --- //
    fun findAllByOrderByCreatedAtDesc(): List<Announcement>

    // --- Questioner: Checks if the value exists --- //

    // --- Manual queries: Complex queries that can't be described in method queries --- //

}