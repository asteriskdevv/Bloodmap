package io.github.asteriskdevv.bloodmap.repositories

import io.github.asteriskdevv.bloodmap.entities.Marker
import io.github.asteriskdevv.bloodmap.enums.BloodType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface MarkerRepository : JpaRepository<Marker, Long> {
    // --- Finder: Actually finds and returns value --- //
    fun findAllByDeletedAtIsNull() : List<Marker>
    fun findByIdAndDeletedAtIsNull(id: Long): Marker?

    // --- Questioner: Checks if the value exists --- //
    fun existsByName(name: String) : Boolean
    fun existsByNameAndIdNot(name: String, id: Long): Boolean

    // --- Manual queries: Complex queries that can't be described in method queries --- //
    @Query("SELECT DISTINCT m FROM Marker m JOIN m.shortages s WHERE m.deletedAt IS NULL AND s IN :types")
    fun findAllByShortages(@Param("types") types: Collection<BloodType>) : List<Marker>

//    fun findAllByDeletedAtIsNotNull(): List<Marker>
}