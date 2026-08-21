package io.github.asteriskdevv.bloodmap.entities.marker

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "markers")
class Marker(
    @Id
    @GeneratedValue
    val id: Long? = null,

    @Column(name = "name", length = 100, nullable = false, unique = true)
    var name: String,

    @Column(name = "lat", nullable = false)
    var lat: Double,

    @Column(name = "lng", nullable = false)
    var lng: Double,

    @Column(name = "deleted_at", nullable = true)
    var deletedAt: Instant? = null
)

