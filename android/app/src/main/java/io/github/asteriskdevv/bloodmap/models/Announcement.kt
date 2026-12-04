package io.github.asteriskdevv.bloodmap.models

import java.time.Instant

data class Announcement(
    val id: Long,
    val title: String,
    val content: String,
    val createdAt: Instant,
    val createdBy: String
)
