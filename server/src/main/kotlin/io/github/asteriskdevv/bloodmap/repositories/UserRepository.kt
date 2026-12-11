package io.github.asteriskdevv.bloodmap.repositories

import io.github.asteriskdevv.bloodmap.entities.Marker
import io.github.asteriskdevv.bloodmap.entities.User
import io.github.asteriskdevv.bloodmap.enums.StaffApplication
import org.springframework.data.jpa.repository.JpaRepository

interface UserRepository : JpaRepository<User, Long> {
    // --- Finder: Actually finds and returns value --- //
    fun findByFirebaseUidAndDeletedAtIsNull(firebaseUid: String) : User?
    fun findAllByStaffApplicationAndDeletedAtIsNull(staffApplication: StaffApplication) : List<User>
    fun findByIdAndDeletedAtIsNull(id: Long) : User?
    fun findAllByAssignedMarker(marker: Marker) : List<User>

    // --- Questioner: Checks if the value exists --- //

    // --- Manual queries: Complex queries that can't be described in method queries --- //

}