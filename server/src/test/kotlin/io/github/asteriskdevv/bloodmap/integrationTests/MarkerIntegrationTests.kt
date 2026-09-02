package io.github.asteriskdevv.bloodmap.integrationTests

import io.github.asteriskdevv.bloodmap.dto.DonationResponse
import io.github.asteriskdevv.bloodmap.dto.MarkerRequest
import io.github.asteriskdevv.bloodmap.dto.MarkerResponse
import io.github.asteriskdevv.bloodmap.dto.ShortageRequest
import io.github.asteriskdevv.bloodmap.entities.Donation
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
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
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
        val response = testHelpers.getRequestsById("/markers", MockTokens.getUserMockToken(), 999L).isNotFound
//            .expectBody().returnResult().responseBody
//        println(response!!.decodeToString())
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
    fun postMarkersWithInvalidLatitude() {
        userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
        testHelpers.postRequestsWithBody("/markers", MockTokens.getAdminMockToken(),
            MarkerRequest(name = "MockMarker", lat = 999.9, lng = 0.0)).isBadRequest
    }

    @Test
    fun postMarkersWithInvalidLongitude() {
        userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
        testHelpers.postRequestsWithBody("/markers", MockTokens.getAdminMockToken(),
            MarkerRequest(name = "MockMarker", lat = 0.0, lng = 999.9)).isBadRequest
    }

    // --- PUT /markers/{id} --- //
    @Test
    fun putMarkersByIdCorrect() {
        userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        val response = testHelpers.putRequestsByIdWithBody("/markers", MockTokens.getAdminMockToken(), marker.id!!,
            MarkerRequest(name = "MockMarker", lat = 10.0, lng = 5.0)).isOk
            .expectBody(MarkerResponse::class.java)
            .returnResult().responseBody
        val response2 = testHelpers.putRequestsByIdWithBody("/markers", MockTokens.getAdminMockToken(), marker.id!!,
            MarkerRequest(name = " renamedMockMarker ", lat = 0.0, lng = 0.0)).isOk
            .expectBody(MarkerResponse::class.java)
            .returnResult().responseBody

        assertEquals("MockMarker", response!!.name)
        assertEquals(10.0, response.lat)
        assertEquals(5.0, response.lng)

        assertEquals("renamedMockMarker", response2!!.name)
        assertEquals(0.0, response2.lat)
        assertEquals(0.0, response2.lng)
    }

    @Test
    fun putMarkersByIdNameAlreadyExists() {
        userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
        markerRepository.save(Marker(name = "MockMarker1", lat = 0.0, lng = 0.0))
        val marker = markerRepository.save(Marker(name = "MockMarker2", lat = 0.0, lng = 0.0))
        testHelpers.putRequestsByIdWithBody("/markers", MockTokens.getAdminMockToken(), marker.id!!,
            MarkerRequest(name = "MockMarker1", lat = 0.0, lng = 0.0)).isEqualTo(HttpStatus.CONFLICT)
    }

    @Test
    fun putMarkersByIdIncorrectRole() {
        userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        testHelpers.putRequestsByIdWithBody("/markers", MockTokens.getUserMockToken(), marker.id!!,
            MarkerRequest(name = "renamedMockMarker", lat = 10.0, lng = 5.0)).isForbidden
    }

    @Test
    fun putMarkersByIncorrectId() {
        userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
        testHelpers.putRequestsByIdWithBody("/markers", MockTokens.getAdminMockToken(), 999L,
            MarkerRequest(name = "MockMarker", lat = 10.0, lng = 5.0)).isNotFound
    }

    @Test
    fun putMarkersByIdInvalidLatitude() {
        userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        testHelpers.putRequestsByIdWithBody("/markers", MockTokens.getAdminMockToken(), marker.id!!,
            MarkerRequest(name = "MockMarker", lat = 999.9, lng = 0.0)).isBadRequest
    }

    @Test
    fun putMarkersByIdInvalidLongitude() {
        userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        val response = testHelpers.putRequestsByIdWithBody("/markers", MockTokens.getAdminMockToken(), marker.id!!,
            MarkerRequest(name = "MockMarker", lat = 0.0, lng = 999.9)).isBadRequest
    }

    // --- DELETE /markers/{id} --- //
    @Test
    fun deleteMarkersByIdCorrect() {
        userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        testHelpers.deleteRequestsById("/markers", MockTokens.getAdminMockToken(), marker.id!!).isNoContent
        testHelpers.getRequestsById("/markers", MockTokens.getAdminMockToken(), marker.id!!).isNotFound
        val response = testHelpers.getRequests("/markers", MockTokens.getAdminMockToken()).isOk
            .expectBody(Array<MarkerResponse>::class.java)
            .returnResult().responseBody

        assertEquals(0, response!!.size)
    }

    @Test
    fun deleteMarkersByIdIncorrectRole() {
        userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        testHelpers.deleteRequestsById("/markers", MockTokens.getUserMockToken(), marker.id!!).isForbidden
    }

    @Test
    fun deleteMarkersByInvalidId() {
        userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
        testHelpers.deleteRequestsById("/markers", MockTokens.getAdminMockToken(), 999L).isNotFound
    }

    // --- PUT /markers/{id}/shortages --- //
    @Test
    fun putMarkersShortagesByIdCorrect() {
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        userRepository.save(User(firebaseUid = "mockTokenStaff", name = "staff", role = Role.STAFF, assignedMarker = marker))
        testHelpers.putRequestsByIdAndDomainWithBody("/markers", MockTokens.getStaffMockToken(), marker.id!!, "shortages",
            ShortageRequest(shortages = setOf(BloodType.B_POS, BloodType.O_NEG).toList())).isNoContent
        val response = testHelpers.getRequestsById("/markers", MockTokens.getStaffMockToken(), marker.id!!).isOk
            .expectBody(MarkerResponse::class.java)
            .returnResult().responseBody

        assertEquals(setOf(BloodType.B_POS, BloodType.O_NEG), response!!.shortages.toSet())
    }

    @Test
    fun putMarkersShortagesByIdIncorrectRole() {
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        testHelpers.putRequestsByIdAndDomainWithBody("/markers", MockTokens.getUserMockToken(), marker.id!!, "shortages",
            ShortageRequest(shortages = setOf(BloodType.B_POS, BloodType.O_NEG).toList())).isForbidden
    }

    @Test
    fun putMarkersShortagesByIdAssignedToDifferentMarker() {
        val marker1 = markerRepository.save(Marker(name = "MockMarker1", lat = 0.0, lng = 0.0))
        val marker2 = markerRepository.save(Marker(name = "MockMarker2", lat = 0.0, lng = 0.0))
        userRepository.save(User(firebaseUid = "mockTokenStaff", name = "staff", role = Role.STAFF, assignedMarker = marker1))
        testHelpers.putRequestsByIdAndDomainWithBody("/markers", MockTokens.getStaffMockToken(), marker2.id!!, "shortages",
            ShortageRequest(shortages = setOf(BloodType.B_POS, BloodType.O_NEG).toList())).isForbidden
    }

    @Test
    fun putMarkersShortagesByIdNotAssignedToMarker() {
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        userRepository.save(User(firebaseUid = "mockTokenStaff", name = "staff", role = Role.STAFF))
        testHelpers.putRequestsByIdAndDomainWithBody("/markers", MockTokens.getStaffMockToken(), marker.id!!, "shortages",
            ShortageRequest(shortages = setOf(BloodType.B_POS, BloodType.O_NEG).toList())).isForbidden
    }

    @Test
    fun putMarkersShortageByIncorrectId() {
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        userRepository.save(User(firebaseUid = "mockTokenStaff", name = "staff", role = Role.STAFF, assignedMarker = marker))
        testHelpers.putRequestsByIdAndDomainWithBody("/markers", MockTokens.getStaffMockToken(), 999L, "shortages",
            ShortageRequest(shortages = setOf(BloodType.B_POS, BloodType.O_NEG).toList())).isNotFound
    }

    // --- GET /markers/{id}/donations --- //
    @Test
    fun getMarkersDonationsByIdCorrect() {
        val user1 = userRepository.save(User(firebaseUid = "mockTokenUser1", name = "user1", role = Role.USER))
        val user2 = userRepository.save(User(firebaseUid = "mockTokenUser2", name = "user2", role = Role.USER))
        val user3 = userRepository.save(User(firebaseUid = "mockTokenUser3", name = "user3", role = Role.USER))
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        val date = LocalDate.of(2026, 9, 1)
        val zone = ZoneId.of("Australia/Melbourne")
        val scheduledAt = date.atStartOfDay(zone).toInstant().plus(12, ChronoUnit.HOURS)
        donationRepository.save(Donation(donor = user1, marker = marker, scheduledAt = scheduledAt))
        donationRepository.save(Donation(donor = user2, marker = marker, scheduledAt = scheduledAt.plus(5, ChronoUnit.MINUTES)))
        donationRepository.save(Donation(donor = user3, marker = marker, scheduledAt = scheduledAt.plus(24, ChronoUnit.HOURS)))
        userRepository.save(User(firebaseUid = "mockTokenStaff", name = "staff", role = Role.STAFF, assignedMarker = marker))
        val response = testHelpers.getRequestsByIdAndDomainInOneDay("/markers", MockTokens.getStaffMockToken(), marker.id!!, "donations",
            date, zone)
            .isOk.expectBody(Array<DonationResponse>::class.java)
            .returnResult().responseBody

        assertEquals(2, response!!.size)
        assertEquals("user1", response[0].donorName)
        assertEquals("user2", response[1].donorName)
    }

    @Test
    fun getMarkersDonationsByIdIncorrectRole() {
        userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        val date = LocalDate.of(2026, 9, 1)
        val zone = ZoneId.of("Australia/Melbourne")
        val scheduledAt = date.atStartOfDay(zone).toInstant().plus(12, ChronoUnit.HOURS)
        testHelpers.getRequestsByIdAndDomainInOneDay("/markers", MockTokens.getUserMockToken(), marker.id!!, "donations",
            date, zone)
            .isForbidden
    }

    @Test
    fun getMarkersDonationsByIdAssignedToDifferentMarker() {
        val marker1 = markerRepository.save(Marker(name = "MockMarker1", lat = 0.0, lng = 0.0))
        val marker2 = markerRepository.save(Marker(name = "MockMarker2", lat = 0.0, lng = 0.0))
        userRepository.save(User(firebaseUid = "mockTokenStaff", name = "staff", role = Role.STAFF, assignedMarker = marker1))
        val date = LocalDate.of(2026, 9, 1)
        val zone = ZoneId.of("Australia/Melbourne")
        testHelpers.getRequestsByIdAndDomainInOneDay("/markers", MockTokens.getStaffMockToken(), marker2.id!!, "donations",
            date, zone)
            .isForbidden
    }

    @Test
    fun getMarkersDonationsByIdNotAssignedToMarker() {
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        userRepository.save(User(firebaseUid = "mockTokenStaff", name = "staff", role = Role.STAFF))
        val date = LocalDate.of(2026, 9, 1)
        val zone = ZoneId.of("Australia/Melbourne")
        testHelpers.getRequestsByIdAndDomainInOneDay("/markers", MockTokens.getStaffMockToken(), marker.id!!, "donations",
            date, zone)
            .isForbidden
    }

    @Test
    fun getMarkersDonationsByIdNoMatchingResult() {
        val user1 = userRepository.save(User(firebaseUid = "mockTokenUser1", name = "user1", role = Role.USER))
        val user2 = userRepository.save(User(firebaseUid = "mockTokenUser2", name = "user2", role = Role.USER))
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        userRepository.save(User(firebaseUid = "mockTokenStaff", name = "staff", role = Role.STAFF, assignedMarker = marker))
        val date = LocalDate.of(2026, 9, 1)
        val zone = ZoneId.of("Australia/Melbourne")
        val scheduledAt = date.atStartOfDay(zone).toInstant()
        donationRepository.save(Donation(donor = user1, marker = marker, scheduledAt = scheduledAt.plus(1, ChronoUnit.DAYS)))
        donationRepository.save(Donation(donor = user2, marker = marker, scheduledAt = scheduledAt.plus(2, ChronoUnit.DAYS)))
        val response = testHelpers.getRequestsByIdAndDomainInOneDay("/markers", MockTokens.getStaffMockToken(), marker.id!!, "donations",
            date, zone)
            .isOk.expectBody(Array<DonationResponse>::class.java)
            .returnResult().responseBody

        assertEquals(0, response!!.size)
    }
}