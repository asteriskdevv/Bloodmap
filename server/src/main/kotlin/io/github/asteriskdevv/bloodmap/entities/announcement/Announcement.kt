package io.github.asteriskdevv.bloodmap.entities.announcement

import io.github.asteriskdevv.bloodmap.entities.user.User
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.Table
import jakarta.persistence.Id
import jakarta.persistence.ManyToOne
import jakarta.persistence.JoinColumn
import java.time.Instant

@Entity
@Table(name = "announcements")
class Announcement(
    @Id
    @GeneratedValue
    val id: Long? = null,

    @Column(name = "title", nullable = false, length = 100)
    val title: String,

    @Column(name = "content", nullable = false, length = 300)
    val content: String,

    @Column(name = "created_at", nullable = false)
    val createdAt: Instant,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    val createdBy: User,
    )