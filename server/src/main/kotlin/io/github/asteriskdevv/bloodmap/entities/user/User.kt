package io.github.asteriskdevv.bloodmap.entities.user

import io.github.asteriskdevv.bloodmap.entities.marker.Marker
import io.github.asteriskdevv.bloodmap.enums.Role
import io.github.asteriskdevv.bloodmap.enums.StaffApplication
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "users")
class User (
    @Id
    @GeneratedValue
    val id: Long? = null,

    @Column(name = "firebase_uid", length = 128, nullable = false, unique = true)
    val firebaseUid: String,

    @Column(name = "name", length = 100, nullable = true)
    val name: String?,

    @Enumerated(EnumType.STRING)
    @Column(name = "staff_application", nullable = true)
    var staffApplication: StaffApplication? = null,

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    var role: Role = Role.USER,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_marker_id", nullable = true)
    var assignedMarker: Marker? = null,

    @Column(name = "deleted_at", nullable = true)
    var deletedAt: Instant? = null

    )