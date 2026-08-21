package io.github.asteriskdevv.bloodmap.repositories

import io.github.asteriskdevv.bloodmap.entities.Marker
import org.springframework.data.jpa.repository.JpaRepository

interface MarkerRepository : JpaRepository<Marker, Long> {
    fun findAllByDeletedAtIsNull() : List<Marker>
    fun findByIdAndDeletedAtIsNull(id: Long): Marker

//    fun findAllByDeletedAtIsNotNull(): List<Marker>
}