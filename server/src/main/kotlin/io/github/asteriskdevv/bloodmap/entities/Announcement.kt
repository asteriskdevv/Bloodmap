package io.github.asteriskdevv.bloodmap.entities

import io.github.asteriskdevv.bloodmap.entities.User
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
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