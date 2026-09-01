package io.github.asteriskdevv.bloodmap.integrationTests

import io.github.asteriskdevv.bloodmap.dto.DonationCreateRequest
import io.github.asteriskdevv.bloodmap.dto.DonationResponse
import io.github.asteriskdevv.bloodmap.entities.Donation
import io.github.asteriskdevv.bloodmap.entities.Marker
import io.github.asteriskdevv.bloodmap.entities.User
import io.github.asteriskdevv.bloodmap.enums.DonationStatus
import io.github.asteriskdevv.bloodmap.enums.Role
import io.github.asteriskdevv.bloodmap.helper.MockTokens
import io.github.asteriskdevv.bloodmap.helper.TestHelpers
import io.github.asteriskdevv.bloodmap.repositories.AnnouncementRepository
import io.github.asteriskdevv.bloodmap.repositories.DonationRepository
import io.github.asteriskdevv.bloodmap.repositories.MarkerRepository
import io.github.asteriskdevv.bloodmap.repositories.UserRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.HttpStatus
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.client.RestTestClient
import java.time.Instant
import java.time.temporal.ChronoUnit
import kotlin.test.assertEquals

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DonationIntegrationTests {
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

    // --- POST /donations --- //
    @Test
    fun postDonationsCorrect() {
        userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        val response = testHelpers.postRequestsWithBody("/donations", MockTokens.getUserMockToken(),
            DonationCreateRequest(markerId = marker.id!!, scheduledAt = Instant.now().plus(1, ChronoUnit.DAYS))).isCreated
            .expectBody(DonationResponse::class.java)
            .returnResult().responseBody

        assertEquals("user", response!!.donorName)
        assertEquals(marker.id!!, response.markerId)
        assertEquals(DonationStatus.PENDING, response.donationStatus)
        assertEquals(null, response.donorBloodType)
        assertEquals(null, response.donatedAt)
    }

    @Test
    fun postDonationsIncorrectRole() {
        userRepository.save(User(firebaseUid = "mockTokenStaff", name = "staff", role = Role.STAFF))
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        testHelpers.postRequestsWithBody("/donations", MockTokens.getStaffMockToken(),
            DonationCreateRequest(markerId = marker.id!!, scheduledAt = Instant.now().plus(1, ChronoUnit.DAYS))).isForbidden
    }

    @Test
    fun postDonationsAlreadyPending() {
        val user = userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        donationRepository.save(Donation(marker = marker, donor = user, scheduledAt = Instant.now().plus(1, ChronoUnit.DAYS),
            donationStatus = DonationStatus.PENDING))
        testHelpers.postRequestsWithBody("/donations", MockTokens.getUserMockToken(),
            DonationCreateRequest(markerId = marker.id!!, scheduledAt = Instant.now().plus(1, ChronoUnit.DAYS))).isEqualTo(HttpStatus.CONFLICT)
    }

    @Test
    fun postDonationsInvalidTime() {
        userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        testHelpers.postRequestsWithBody("/donations", MockTokens.getUserMockToken(),
            DonationCreateRequest(markerId = marker.id!!, scheduledAt = Instant.now().minus(1, ChronoUnit.DAYS))).isBadRequest
    }

    @Test
    fun postDonationsIncorrectMarker() {
        userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        testHelpers.postRequestsWithBody("/donations", MockTokens.getUserMockToken(),
            DonationCreateRequest(markerId = 999L, scheduledAt = Instant.now().plus(1, ChronoUnit.DAYS))).isNotFound
    }

}