package io.github.asteriskdevv.bloodmap.integrationTests

import io.github.asteriskdevv.bloodmap.dto.AnnouncementRequest
import io.github.asteriskdevv.bloodmap.dto.AnnouncementResponse
import io.github.asteriskdevv.bloodmap.entities.Announcement
import io.github.asteriskdevv.bloodmap.entities.User
import io.github.asteriskdevv.bloodmap.enums.Role
import io.github.asteriskdevv.bloodmap.helper.MockTokens
import io.github.asteriskdevv.bloodmap.helper.TestHelpers
import io.github.asteriskdevv.bloodmap.repositories.AnnouncementRepository
import io.github.asteriskdevv.bloodmap.repositories.DonationRepository
import io.github.asteriskdevv.bloodmap.repositories.MarkerRepository
import io.github.asteriskdevv.bloodmap.repositories.UserRepository
import org.junit.jupiter.api.BeforeEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.client.RestTestClient
import java.time.Instant
import java.time.temporal.ChronoUnit
import kotlin.test.Test
import kotlin.test.assertEquals

@AutoConfigureRestTestClient
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AnnouncementIntegrationTests {
    @MockitoBean
    lateinit var jwtDecoder: JwtDecoder
    @Autowired
    lateinit var restTestClient: RestTestClient
    @Autowired
    lateinit var donationRepository: DonationRepository
    @Autowired
    lateinit var markerRepository: MarkerRepository
    @Autowired
    lateinit var userRepository: UserRepository
    @Autowired
    lateinit var announcementRepository: AnnouncementRepository
    lateinit var testHelpers: TestHelpers


    @BeforeEach
    fun setup() {
        testHelpers = TestHelpers(restTestClient, jwtDecoder)
        donationRepository.deleteAll()
        announcementRepository.deleteAll()
        userRepository.deleteAll()
        markerRepository.deleteAll()
    }

    // --- POST /announcements --- //
    @Test
    fun postAnnouncementsCorrect() {
        userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
        val response = testHelpers.postRequestsWithBody("/announcements", MockTokens.getAdminMockToken(),
            AnnouncementRequest(" untrimmed title ", "content")).isCreated
            .expectBody(AnnouncementResponse::class.java)
            .returnResult().responseBody

        assertEquals("untrimmed title", response!!.title)
        assertEquals("content", response.content)
        assertEquals("admin", response.createdBy)
    }

    @Test
    fun postAnnouncementsIncorrectRole() {
        userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        testHelpers.postRequestsWithBody("/announcements", MockTokens.getUserMockToken(),
            AnnouncementRequest(" untrimmed title ", "content")).isForbidden
    }

    @Test
    fun postAnnouncementsBlankTitle() {
        userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
        testHelpers.postRequestsWithBody("/announcements", MockTokens.getAdminMockToken(),
            AnnouncementRequest("", "content")).isBadRequest
    }

    @Test
    fun postAnnouncementsBlankContent() {
        userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
        testHelpers.postRequestsWithBody("/announcements", MockTokens.getAdminMockToken(),
            AnnouncementRequest("title", "")).isBadRequest
    }

    @Test
    fun postAnnouncementsExceedingContent() {
        userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
        testHelpers.postRequestsWithBody("/announcements", MockTokens.getAdminMockToken(),
            AnnouncementRequest("title", "a".repeat(301))).isBadRequest
    }

    @Test
    fun postAnnouncementsExceedingTitle() {
        userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
        testHelpers.postRequestsWithBody("/announcements", MockTokens.getAdminMockToken(),
            AnnouncementRequest("a".repeat(101), "content")).isBadRequest
    }

    // --- GET /announcements --- //
    @Test
    fun getAnnouncements() {
        userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        val admin = userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
        val announcement1 = announcementRepository.save(Announcement(
            title = "title1",
            content = "content1",
            createdAt = Instant.now(),
            createdBy = admin))
        val announcement2 = announcementRepository.save(Announcement(
            title = "title2",
            content = "content2",
            createdAt = Instant.now().plus(1, ChronoUnit.MINUTES),
            createdBy = admin
        ))
        val response = testHelpers.getRequests("/announcements", MockTokens.getUserMockToken()).isOk
            .expectBody(Array<AnnouncementResponse>::class.java)
            .returnResult().responseBody

        assertEquals(2, response!!.size)
        assertEquals(announcement2.title, response[0].title)
        assertEquals(announcement1.title, response[1].title)
    }

    // --- DELETE /announcements/{id} --- //
    @Test
    fun deleteAnnouncementsByIdCorrect() {
        val admin = userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
        val announcement = announcementRepository.save(Announcement(
            title = "title1",
            content = "content1",
            createdAt = Instant.now(),
            createdBy = admin))

        testHelpers.deleteRequestsById("/announcements", MockTokens.getAdminMockToken(), announcement.id!!).isNoContent
        val response = testHelpers.getRequests("/announcements", MockTokens.getAdminMockToken()).isOk
            .expectBody(Array<AnnouncementResponse>::class.java)
            .returnResult().responseBody

        assertEquals(0, response!!.size)
    }

    @Test
    fun deleteAnnouncementsByIdIncorrectRole() {
        val admin = userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
        val announcement = announcementRepository.save(Announcement(
            title = "title1",
            content = "content1",
            createdAt = Instant.now(),
            createdBy = admin))
        userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        testHelpers.deleteRequestsById("/announcements", MockTokens.getUserMockToken(), announcement.id!!).isForbidden
    }

    @Test
    fun deleteAnnouncementsByIncorrectId() {
        val admin = userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
        val announcement = announcementRepository.save(Announcement(
            title = "title1",
            content = "content1",
            createdAt = Instant.now(),
            createdBy = admin))
        testHelpers.deleteRequestsById("/announcements", MockTokens.getAdminMockToken(), 999L).isNotFound
    }

}