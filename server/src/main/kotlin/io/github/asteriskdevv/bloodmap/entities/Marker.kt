package io.github.asteriskdevv.bloodmap.entities

import io.github.asteriskdevv.bloodmap.enums.BloodType
import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "markers")
class Marker(
    @Id
    @GeneratedValue
    val id: Long? = null,

    @Column(name = "name", length = 150, nullable = false, unique = true)
    var name: String,

    @Column(name = "lat", nullable = false)
    var lat: Double,

    @Column(name = "lng", nullable = false)
    var lng: Double,

    @Column(name = "deleted_at", nullable = true)
    var deletedAt: Instant? = null,

    @Column(name = "blood_type", nullable = true)
    @ElementCollection
    @CollectionTable(name = "marker_blood_shortages", joinColumns = [JoinColumn(name = "marker_id")])
    @Enumerated(EnumType.STRING)
    var shortages: Set<BloodType> = emptySet()
) {
    fun exclude() {
        deletedAt = Instant.now()
        name = "${name}_deleted_${deletedAt}"
    }
}