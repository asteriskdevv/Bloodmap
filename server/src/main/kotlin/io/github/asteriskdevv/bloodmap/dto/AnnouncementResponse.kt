package io.github.asteriskdevv.bloodmap.dto

import io.github.asteriskdevv.bloodmap.entities.Announcement
import io.github.asteriskdevv.bloodmap.entities.User
import java.time.Instant

data class AnnouncementResponse(
    val id: Long,
    val title: String,
    val content: String,
    val createdAt: Instant,
    val createdBy: String
) {
    companion object {
        fun convertFrom(announcement: Announcement) : AnnouncementResponse {
            return AnnouncementResponse(requireNotNull(announcement.id), announcement.title, announcement.content, announcement.createdAt, announcement.createdBy.name)
        }
    }
}
