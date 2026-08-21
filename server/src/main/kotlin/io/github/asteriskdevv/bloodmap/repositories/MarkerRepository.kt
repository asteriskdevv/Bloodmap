package io.github.asteriskdevv.bloodmap.repositories

import io.github.asteriskdevv.bloodmap.entities.Marker
import io.github.asteriskdevv.bloodmap.enums.BloodType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface MarkerRepository : JpaRepository<Marker, Long> {
    fun findAllByDeletedAtIsNull() : List<Marker>
    fun findByIdAndDeletedAtIsNull(id: Long): Marker?

    @Query("SELECT DISTINCT m FROM Marker m JOIN m.shortages s WHERE m.deletedAt IS NULL AND s IN :types")
    fun findAllByShortages(@Param("types") types: Collection<BloodType>?) : List<Marker>


//    fun findAllByDeletedAtIsNotNull(): List<Marker>
}