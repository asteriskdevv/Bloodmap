package io.github.asteriskdevv.bloodmap.integrationTests

import io.github.asteriskdevv.bloodmap.dto.DonationCreateRequest
import io.github.asteriskdevv.bloodmap.dto.DonationResponse
import io.github.asteriskdevv.bloodmap.dto.DonationUpdateRequest
import io.github.asteriskdevv.bloodmap.entities.Donation
import io.github.asteriskdevv.bloodmap.entities.Marker
import io.github.asteriskdevv.bloodmap.entities.User
import io.github.asteriskdevv.bloodmap.enums.BloodType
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
import org.springframework.data.repository.findByIdOrNull
import org.springframework.http.HttpStatus
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.client.RestTestClient
import java.time.Instant
import java.time.temporal.ChronoUnit
import kotlin.test.assertEquals

@AutoConfigureRestTestClient
@ActiveProfiles("test")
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

    // --- PATCH /donations/{id} --- //
    @Test
    fun patchDonationsByIdCorrect() {
        val user = userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        val staff = userRepository.save(User(firebaseUid = "mockTokenStaff", name = "staff", role = Role.STAFF, assignedMarker = marker))
        val donation = donationRepository.save(Donation(donor = user, marker = marker, scheduledAt = Instant.now().plus(1, ChronoUnit.DAYS),
            donationStatus = DonationStatus.PENDING))
        val response = testHelpers.patchRequestsByIdWithBody("/donations", MockTokens.getStaffMockToken(), donation.id!!,
            DonationUpdateRequest(donationStatus = DonationStatus.DONE, donorBloodType = BloodType.O_POS, donatedAt = Instant.now().plus(25, ChronoUnit.HOURS)))
            .isOk.expectBody(DonationResponse::class.java)
            .returnResult().responseBody
        val updatedResponse = donationRepository.findByIdOrNull(donation.id!!)

        assertEquals(marker.id!!, response!!.markerId)
        assertEquals("user", response.donorName)
        assertEquals(DonationStatus.DONE, response.donationStatus)
        assertEquals(BloodType.O_POS, response.donorBloodType)
        assertEquals(staff.id, updatedResponse!!.recordedBy?.id)
    }

    @Test
    fun patchDonationsByIdIncorrectRole() {
        val user = userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        val donation = donationRepository.save(Donation(donor = user, marker = marker, scheduledAt = Instant.now().plus(1, ChronoUnit.DAYS),
            donationStatus = DonationStatus.PENDING))
        testHelpers.patchRequestsByIdWithBody("/donations", MockTokens.getUserMockToken(), donation.id!!,
            DonationUpdateRequest(donationStatus = DonationStatus.DONE, donorBloodType = BloodType.O_POS, donatedAt = Instant.now().plus(25, ChronoUnit.HOURS)))
            .isForbidden
    }

    @Test
    fun patchDonationsByIdIncorrectDonation() {
        val user = userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        userRepository.save(User(firebaseUid = "mockTokenStaff", name = "staff", role = Role.STAFF, assignedMarker = marker))
        donationRepository.save(Donation(donor = user, marker = marker, scheduledAt = Instant.now().plus(1, ChronoUnit.DAYS),
            donationStatus = DonationStatus.PENDING))
        testHelpers.patchRequestsByIdWithBody("/donations", MockTokens.getStaffMockToken(), 999L,
            DonationUpdateRequest(donationStatus = DonationStatus.DONE, donorBloodType = BloodType.O_POS, donatedAt = Instant.now().plus(25, ChronoUnit.HOURS)))
            .isNotFound
    }

    @Test
    fun patchDonationsByIdIncorrectMarker() {
        val user = userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        val marker1 = markerRepository.save(Marker(name = "MockMarker1", lat = 0.0, lng = 0.0))
        val marker2 = markerRepository.save(Marker(name = "MockMarker2", lat = 0.0, lng = 0.0))
        userRepository.save(User(firebaseUid = "mockTokenStaff", name = "staff", role = Role.STAFF, assignedMarker = marker1))
        val donation = donationRepository.save(Donation(donor = user, marker = marker2, scheduledAt = Instant.now().plus(1, ChronoUnit.DAYS),
            donationStatus = DonationStatus.PENDING))
        testHelpers.patchRequestsByIdWithBody("/donations", MockTokens.getStaffMockToken(), donation.id!!,
            DonationUpdateRequest(donationStatus = DonationStatus.DONE, donorBloodType = BloodType.O_POS, donatedAt = Instant.now().plus(25, ChronoUnit.HOURS)))
            .isForbidden
    }

    @Test
    fun patchDonationsByIdCorrectingMistypedCancelled() {
        val user = userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        userRepository.save(User(firebaseUid = "mockTokenStaff", name = "staff", role = Role.STAFF, assignedMarker = marker))
        val donation = donationRepository.save(Donation(donor = user, marker = marker, scheduledAt = Instant.now().plus(1, ChronoUnit.DAYS),
            donationStatus = DonationStatus.DONE, donatedAt = Instant.now().plus(25, ChronoUnit.HOURS), donorBloodType = BloodType.O_POS))
        val response = testHelpers.patchRequestsByIdWithBody("/donations", MockTokens.getStaffMockToken(), donation.id!!,
            DonationUpdateRequest(donationStatus = DonationStatus.CANCELLED, donorBloodType = null, donatedAt = null))
            .isOk.expectBody(DonationResponse::class.java)
            .returnResult().responseBody
        val updatedResponse = donationRepository.findByIdOrNull(donation.id!!)

        assertEquals(null, response!!.donorBloodType)
        assertEquals(null, response.donatedAt)
        assertEquals(DonationStatus.CANCELLED, response.donationStatus)
        assertEquals(null, updatedResponse!!.recordedBy?.id)
    }

    @Test
    fun patchDonationsByIdCorrectingMistypedNotShown() {
        val user = userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        userRepository.save(User(firebaseUid = "mockTokenStaff", name = "staff", role = Role.STAFF, assignedMarker = marker))
        val donation = donationRepository.save(Donation(donor = user, marker = marker, scheduledAt = Instant.now().plus(1, ChronoUnit.DAYS),
            donationStatus = DonationStatus.DONE, donatedAt = Instant.now().plus(25, ChronoUnit.HOURS), donorBloodType = BloodType.O_POS))
        val response = testHelpers.patchRequestsByIdWithBody("/donations", MockTokens.getStaffMockToken(), donation.id!!,
            DonationUpdateRequest(donationStatus = DonationStatus.NOT_SHOWN, donorBloodType = null, donatedAt = null))
            .isOk.expectBody(DonationResponse::class.java)
            .returnResult().responseBody
        val updatedResponse = donationRepository.findByIdOrNull(donation.id!!)

        assertEquals(null, response!!.donorBloodType)
        assertEquals(null, response.donatedAt)
        assertEquals(DonationStatus.NOT_SHOWN, response.donationStatus)
        assertEquals(null, updatedResponse!!.recordedBy?.id)
    }

    @Test
    fun patchDonationsByIdAlreadyCancelled() {
        val user = userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        userRepository.save(User(firebaseUid = "mockTokenStaff", name = "staff", role = Role.STAFF, assignedMarker = marker))
        val donation = donationRepository.save(Donation(donor = user, marker = marker, scheduledAt = Instant.now().plus(1, ChronoUnit.DAYS),
            donationStatus = DonationStatus.CANCELLED))
        testHelpers.patchRequestsByIdWithBody("/donations", MockTokens.getStaffMockToken(), donation.id!!,
            DonationUpdateRequest(donationStatus = DonationStatus.CANCELLED, donorBloodType = null, donatedAt = null))
            .isEqualTo(HttpStatus.CONFLICT)
    }

    @Test
    fun patchDonationsByIdSettingStatusToPending() {
        val user = userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        userRepository.save(User(firebaseUid = "mockTokenStaff", name = "staff", role = Role.STAFF, assignedMarker = marker))
        val donation = donationRepository.save(Donation(donor = user, marker = marker, scheduledAt = Instant.now().plus(1, ChronoUnit.DAYS),
            donationStatus = DonationStatus.PENDING))
        testHelpers.patchRequestsByIdWithBody("/donations", MockTokens.getStaffMockToken(), donation.id!!,
            DonationUpdateRequest(donationStatus = DonationStatus.PENDING, donorBloodType = null, donatedAt = null))
            .isBadRequest
    }

    @Test
    fun patchDonationsByIdMissingBloodType() {
        val user = userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        userRepository.save(User(firebaseUid = "mockTokenStaff", name = "staff", role = Role.STAFF, assignedMarker = marker))
        val donation = donationRepository.save(Donation(donor = user, marker = marker, scheduledAt = Instant.now().plus(1, ChronoUnit.DAYS),
            donationStatus = DonationStatus.PENDING))
        testHelpers.patchRequestsByIdWithBody("/donations", MockTokens.getStaffMockToken(), donation.id!!,
            DonationUpdateRequest(donationStatus = DonationStatus.DONE, donorBloodType = null, donatedAt = Instant.now().plus(25, ChronoUnit.HOURS)))
            .isBadRequest
    }

    @Test
    fun patchDonationsByIdMissingDonatedAt() {
        val user = userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        userRepository.save(User(firebaseUid = "mockTokenStaff", name = "staff", role = Role.STAFF, assignedMarker = marker))
        val donation = donationRepository.save(Donation(donor = user, marker = marker, scheduledAt = Instant.now().plus(1, ChronoUnit.DAYS),
            donationStatus = DonationStatus.PENDING))
        testHelpers.patchRequestsByIdWithBody("/donations", MockTokens.getStaffMockToken(), donation.id!!,
            DonationUpdateRequest(donationStatus = DonationStatus.DONE, donorBloodType = BloodType.B_POS, donatedAt = null))
            .isBadRequest
    }

    // --- DELETE /donations/{id} --- //
    @Test
    fun deleteDonationsByIdCorrect() {
        val user = userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        val donation = donationRepository.save(Donation(donor = user, marker = marker, scheduledAt = Instant.now().plus(1, ChronoUnit.DAYS),
            donationStatus = DonationStatus.PENDING))
        testHelpers.deleteRequestsById("/donations", MockTokens.getUserMockToken(), donation.id!!).isNoContent
        val response = testHelpers.getRequests("/me/donations", MockTokens.getUserMockToken()).isOk.expectBody(Array<DonationResponse>::class.java)
            .returnResult().responseBody

        assertEquals(1, response!!.size)
        assertEquals(donation.donor.name, response[0].donorName)
        assertEquals(DonationStatus.CANCELLED, response[0].donationStatus)
    }

    @Test
    fun deleteDonationsByIncorrectId() {
        val user = userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        val donation = donationRepository.save(Donation(donor = user, marker = marker, scheduledAt = Instant.now().plus(1, ChronoUnit.DAYS),
            donationStatus = DonationStatus.PENDING))
        testHelpers.deleteRequestsById("/donations", MockTokens.getUserMockToken(), 999L).isNotFound
    }

    @Test
    fun deleteDonationsByIdOfSomeoneElse() {
        val user1 = userRepository.save(User(firebaseUid = "mockTokenUser", name = "user1", role = Role.USER))
        val user2 = userRepository.save(User(firebaseUid = "mockTokenUser2", name = "user2", role = Role.USER))
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        val donation1 = donationRepository.save(Donation(donor = user1, marker = marker, scheduledAt = Instant.now().plus(1, ChronoUnit.DAYS),
            donationStatus = DonationStatus.PENDING))
        val donation2 = donationRepository.save(Donation(donor = user2, marker = marker, scheduledAt = Instant.now().plus(1, ChronoUnit.DAYS),
            donationStatus = DonationStatus.PENDING))
        donationRepository.save(Donation(donor = user2, marker = marker, scheduledAt = Instant.now().plus(1, ChronoUnit.DAYS),
            donationStatus = DonationStatus.PENDING))
        testHelpers.deleteRequestsById("/donations", MockTokens.getUserMockToken(), donation2.id!!).isForbidden
    }

    @Test
    fun deleteDonationByIdAlreadyProcessed() {
        val user = userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        val marker = markerRepository.save(Marker(name = "MockMarker", lat = 0.0, lng = 0.0))
        val donation = donationRepository.save(Donation(donor = user, marker = marker, scheduledAt = Instant.now().plus(1, ChronoUnit.DAYS),
            donationStatus = DonationStatus.DONE))
        testHelpers.deleteRequestsById("/donations", MockTokens.getUserMockToken(), donation.id!!).isEqualTo(HttpStatus.CONFLICT)
    }
}