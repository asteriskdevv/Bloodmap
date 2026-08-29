package io.github.asteriskdevv.bloodmap.services

import io.github.asteriskdevv.bloodmap.dto.AnnouncementRequest
import io.github.asteriskdevv.bloodmap.dto.AnnouncementResponse
import io.github.asteriskdevv.bloodmap.entities.Announcement
import io.github.asteriskdevv.bloodmap.exceptions.AnnouncementNotFoundException
import io.github.asteriskdevv.bloodmap.helpers.RoleChecker
import io.github.asteriskdevv.bloodmap.repositories.AnnouncementRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
@Transactional(readOnly = true)
class AnnouncementService(
    private val announcementRepository: AnnouncementRepository,
    private val roleChecker: RoleChecker
) {
    // --- role: ANYONE --- //
    fun getAnnouncements(jwt: Jwt) : List<AnnouncementResponse> {
        roleChecker.requireAnyone(jwt)

        val announcements = announcementRepository.findAll()
        if(announcements.isEmpty()) throw AnnouncementNotFoundException()
        else return announcements.map { announcement -> AnnouncementResponse.convertFrom(announcement) }
    }

    // --- role: USER --- //

    // --- role: STAFF --- //

    // --- role: ADMIN --- //
    @Transactional(readOnly = false)
    fun createAnnouncement(jwt: Jwt, announcementRequest: AnnouncementRequest) : AnnouncementResponse {
        val user = roleChecker.requireAdmin(jwt)

        return AnnouncementResponse.convertFrom(announcementRepository.save(Announcement(title = announcementRequest.title,
            content = announcementRequest.content,
            createdAt = Instant.now(),
            createdBy = user)))
    }

    @Transactional(readOnly = false)
    fun deleteAnnouncement(jwt: Jwt, id: Long) {
        roleChecker.requireAdmin(jwt)

        val announcement = announcementRepository.findByIdOrNull(id) ?: throw AnnouncementNotFoundException()
        announcementRepository.delete(announcement)
    }

}