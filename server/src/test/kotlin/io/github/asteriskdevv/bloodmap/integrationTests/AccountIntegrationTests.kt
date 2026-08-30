package io.github.asteriskdevv.bloodmap.integrationTests

import io.github.asteriskdevv.bloodmap.dto.AssignedMarkerRequest
import io.github.asteriskdevv.bloodmap.dto.UserResponse
import io.github.asteriskdevv.bloodmap.entities.Marker
import io.github.asteriskdevv.bloodmap.entities.User
import io.github.asteriskdevv.bloodmap.enums.Role
import io.github.asteriskdevv.bloodmap.helper.MockTokens
import io.github.asteriskdevv.bloodmap.helper.TestHelpers
import io.github.asteriskdevv.bloodmap.repositories.AnnouncementRepository
import io.github.asteriskdevv.bloodmap.repositories.DonationRepository
import io.github.asteriskdevv.bloodmap.repositories.MarkerRepository
import io.github.asteriskdevv.bloodmap.repositories.UserRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.given
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.data.repository.findByIdOrNull
import org.springframework.http.HttpStatus
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.client.RestTestClient

@ExtendWith(MockitoExtension::class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AccountIntegrationTests() {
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
    val testHelpers = TestHelpers(restTestClient, jwtDecoder)


    @BeforeEach
    fun setup() {
        donationRepository.deleteAll()
        announcementRepository.deleteAll()
        userRepository.deleteAll()
        markerRepository.deleteAll()
    }

    // --- GET /me --- //
    @Test
    fun getMe() {
        testHelpers.getRequests("/me", MockTokens.getUserMockToken()).isOk
    }

    // --- GET /me/donations --- //
    @Test
    fun getMeDonations() {
        userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        testHelpers.getRequests("/me/donations", MockTokens.getUserMockToken()).isOk
    }

    // --- POST /me/staff-application --- //
    @Test
    fun postStaffApplicationCorrect() {
        userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        testHelpers.postRequestsWithoutBody("/me/staff-application", MockTokens.getUserMockToken()).isNoContent
    }

    @Test
    fun postStaffApplicationIncorrectRole() {
        userRepository.save(User(firebaseUid = "mockTokenStaff", name = "staff", role = Role.STAFF))
        testHelpers.postRequestsWithoutBody("/me/staff-application", MockTokens.getStaffMockToken()).isForbidden
    }

    @Test
    fun postStaffApplicationAlreadyPending() {
        userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        testHelpers.postRequestsWithoutBody("/me/staff-application", MockTokens.getUserMockToken()).isEqualTo(HttpStatus.FORBIDDEN)
    }

    // --- PUT /me/assigned-marker --- //
    @Test
    fun putAssignedMarkerCorrect() {
        userRepository.save(User(firebaseUid = "mockTokenStaff", name = "staff", role = Role.STAFF))
        val marker = markerRepository.save(Marker(name = "mockMarker", lat = 0.0, lng = 0.0))
        testHelpers.putRequests("/me/assigned-marker", MockTokens.getStaffMockToken(),
            AssignedMarkerRequest(marker.id!!)).isNoContent
    }

    @Test
    fun putAssignedMarkerIncorrectRole() {
        userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        val marker = markerRepository.save(Marker(name = "mockMarker", lat = 0.0, lng = 0.0))
        testHelpers.putRequests("/me/assigned-marker", MockTokens.getUserMockToken(),
            AssignedMarkerRequest(marker.id!!)).isForbidden
    }

    @Test
    fun putAssignedMarkerIncorrectMarker() {
        userRepository.save(User(firebaseUid = "mockTokenStaff", name = "staff", role = Role.STAFF))
        testHelpers.putRequests("/me/assigned-marker", MockTokens.getStaffMockToken(),
            AssignedMarkerRequest(markerId = 12345)).isNotFound
    }

    // --- DELETE /me/assigned-marker --- //
    @Test
    fun deleteAssignedMarkerCorrect() {
        userRepository.save(User(firebaseUid = "mockTokenStaff", name = "staff", role = Role.STAFF,
            assignedMarker = Marker(name = "mockMarker", lat = 0.0, lng = 0.0)))
        testHelpers.putRequestsWithoutBody("/me/assigned-marker", MockTokens.getStaffMockToken()).isNoContent
    }

    @Test
    fun deleteAssignedMarkerIncorrectRole() {
        userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        testHelpers.putRequestsWithoutBody("/me/assigned-marker", MockTokens.getStaffMockToken()).isForbidden
    }

    @Test
    fun deletedAssignedMarkerNotAssigned() {
        userRepository.save(User(firebaseUid = "mockTokenStaff", name = "staff", role = Role.STAFF))
        testHelpers.putRequestsWithoutBody("/me/assigned-marker", MockTokens.getStaffMockToken()).isForbidden
    }
}