package io.github.asteriskdevv.bloodmap.integrationTests

import io.github.asteriskdevv.bloodmap.dto.MarkerRequest
import io.github.asteriskdevv.bloodmap.dto.MarkerResponse
import io.github.asteriskdevv.bloodmap.dto.ShortageRequest
import io.github.asteriskdevv.bloodmap.entities.Marker
import io.github.asteriskdevv.bloodmap.entities.User
import io.github.asteriskdevv.bloodmap.enums.BloodType
import io.github.asteriskdevv.bloodmap.enums.Role
import io.github.asteriskdevv.bloodmap.helper.MockTokens
import io.github.asteriskdevv.bloodmap.helper.TestHelpers
import io.github.asteriskdevv.bloodmap.repositories.AnnouncementRepository
import io.github.asteriskdevv.bloodmap.repositories.DonationRepository
import io.github.asteriskdevv.bloodmap.repositories.MarkerRepository
import io.github.asteriskdevv.bloodmap.repositories.UserRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.verify
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.HttpStatus
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.client.RestTestClient
import java.time.Instant
import kotlin.test.assertEquals

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MarkerIntegrationTests {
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

    // --- GET /markers --- //
    @Test
    fun getMarkers() {
        markerRepository.save(Marker(name = "mockMarker", lat = 0.0, lng = 0.0))
        testHelpers.getRequests("/markers", MockTokens.getUserMockToken()).isOk
    }

    @Test
    fun getMarkersWithShortagesCorrect() {
        markerRepository.save(Marker(name = "CorrectMockMarker", lat = 0.0, lng = 0.0, shortages = setOf(BloodType.B_NEG, BloodType.AB_POS)))
        markerRepository.save(Marker(name = "IncorrectMockMarker", lat = 0.0, lng = 0.0, shortages = setOf(BloodType.A_POS, BloodType.B_POS)))
        val response = testHelpers.getRequestsWithParams("/markers", MockTokens.getUserMockToken(), "shortages" , setOf(BloodType.B_NEG, BloodType.O_POS))
            .isOk.expectBody(Array<MarkerResponse>::class.java)
            .returnResult().responseBody

        assertEquals(1, response!!.size)
        assertEquals("CorrectMockMarker", response[0].name)
    }

    @Test
    fun getMarkersWithShortagesNoMatchingResult() {
        markerRepository.save(Marker(name = "MockMarker1", lat = 0.0, lng = 0.0, shortages = setOf(BloodType.B_NEG, BloodType.AB_POS)))
        markerRepository.save(Marker(name = "MockMarker2", lat = 0.0, lng = 0.0, shortages = setOf(BloodType.A_NEG, BloodType.O_POS)))
        val response = testHelpers.getRequestsWithParams("/markers", MockTokens.getUserMockToken(), "shortages" , setOf(BloodType.AB_NEG))
            .isOk.expectBody(Array<MarkerResponse>::class.java)
            .returnResult().responseBody

        assertEquals(0, response?.size)
    }

    @Test
    fun getMarkersWithShortagesWithEmptyParams() {
        markerRepository.save(Marker(name = "MockMarker1", lat = 0.0, lng = 0.0, shortages = setOf(BloodType.B_NEG, BloodType.AB_POS)))
        markerRepository.save(Marker(name = "MockMarker2", lat = 0.0, lng = 0.0, shortages = setOf(BloodType.A_POS, BloodType.B_POS)))
        val response = testHelpers.getRequests("/markers", MockTokens.getUserMockToken())
            .isOk.expectBody(Array<MarkerResponse>::class.java)
            .returnResult().responseBody

        assertEquals(2, response?.size)
    }

    // --- GET /markers/{id} --- //
    @Test
    fun getMarkerByIdCorrect() {
        val marker = markerRepository.save(Marker(name = "MockMarker1", lat = 0.0, lng = 0.0))
        testHelpers.getRequestsById("/markers", MockTokens.getUserMockToken(), marker.id!!).isOk
    }

    @Test
    fun getMarkerByIdOfDeletedMarker() {
        val marker = markerRepository.save(Marker(name = "MockMarker1", lat = 0.0, lng = 0.0, deletedAt = Instant.now()))
        testHelpers.getRequestsById("/markers", MockTokens.getUserMockToken(), marker.id!!).isNotFound
    }

    @Test
    fun getMarkerByInvalidId() {
        testHelpers.getRequestsById("/markers", MockTokens.getUserMockToken(), 999L).isNotFound
    }

    // --- POST /markers --- //
    @Test
    fun postMarkersCorrect() {
        userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
        val response = testHelpers.postRequestsWithBody("/markers", MockTokens.getAdminMockToken(),
            MarkerRequest(name = "MockMarker", lat = 0.0, lng = 0.0)).isCreated
            .expectBody(MarkerResponse::class.java)
            .returnResult().responseBody

        assertEquals("MockMarker", response!!.name)
        assertEquals(0.0, response.lat)
        assertEquals(0.0, response.lng)
    }

    @Test
    fun postMarkersIncludingSpaceInTheName() {
        userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
        val response = testHelpers.postRequestsWithBody("/markers", MockTokens.getAdminMockToken(),
            MarkerRequest(name = " MockMarker ", lat = 0.0, lng = 0.0)).isCreated
            .expectBody(MarkerResponse::class.java)
            .returnResult().responseBody

        assertEquals("MockMarker", response!!.name)
    }

    @Test
    fun postMarkersWhenMarkerAlreadyExist() {
        userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
        markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        testHelpers.postRequestsWithBody("/markers", MockTokens.getAdminMockToken(),
            MarkerRequest(name = "MockMarker", lat = 0.0, lng = 0.0)).isEqualTo(HttpStatus.CONFLICT)
    }

    @Test
    fun postMarkersWithIncorrectRole() {
        userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        testHelpers.postRequestsWithBody("/markers", MockTokens.getUserMockToken(),
            MarkerRequest(name = "MockMarker", lat = 0.0, lng = 0.0)).isForbidden
    }

    @Test
    fun postMarkersWithIncorrectLatitude() {
        userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
        testHelpers.postRequestsWithBody("/markers", MockTokens.getAdminMockToken(),
            MarkerRequest(name = "MockMarker", lat = 999.9, lng = 0.0)).isBadRequest
    }

    @Test
    fun postMarkersWithIncorrectLongitude() {
        userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
        testHelpers.postRequestsWithBody("/markers", MockTokens.getAdminMockToken(),
            MarkerRequest(name = "MockMarker", lat = 0.0, lng = 999.9)).isBadRequest
    }

}