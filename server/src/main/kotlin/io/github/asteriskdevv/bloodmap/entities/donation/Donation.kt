package io.github.asteriskdevv.bloodmap.entities.donation

import io.github.asteriskdevv.bloodmap.entities.marker.Marker
import io.github.asteriskdevv.bloodmap.entities.user.User
import io.github.asteriskdevv.bloodmap.enums.BloodType
import io.github.asteriskdevv.bloodmap.enums.DonationStatus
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
@Table(name = "donations")
class Donation(
    @Id
    @GeneratedValue
    val id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "donor_id", nullable = false)
    val donor: User,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "donated_marker_id", nullable = false)
    val marker: Marker,

    @Enumerated(EnumType.STRING)
    @Column(name = "donor_blood_type", nullable = true)
    var donorBloodType: BloodType? = null,

    @Column(name = "donated_at", nullable = true)
    var donatedAt: Instant? = null,

    @Column(name = "scheduled_at", nullable = false)
    var scheduledAt: Instant,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recorded_by", nullable = true)
    var recordedBy: User? = null,

    @Enumerated(EnumType.STRING)
    @Column(name = "donation_status", nullable = false)
    var donationStatus: DonationStatus = DonationStatus.PENDING
    )