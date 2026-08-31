package io.github.asteriskdevv.bloodmap.integrationTests

import io.github.asteriskdevv.bloodmap.dto.AssignedMarkerRequest
import io.github.asteriskdevv.bloodmap.dto.UserResponse
import io.github.asteriskdevv.bloodmap.dto.UserUpdateRequest
import io.github.asteriskdevv.bloodmap.entities.Marker
import io.github.asteriskdevv.bloodmap.entities.User
import io.github.asteriskdevv.bloodmap.enums.Role
import io.github.asteriskdevv.bloodmap.enums.StaffApplication
import io.github.asteriskdevv.bloodmap.helper.MockTokens
import io.github.asteriskdevv.bloodmap.helper.TestHelpers
import io.github.asteriskdevv.bloodmap.repositories.AnnouncementRepository
import io.github.asteriskdevv.bloodmap.repositories.DonationRepository
import io.github.asteriskdevv.bloodmap.repositories.MarkerRepository
import io.github.asteriskdevv.bloodmap.repositories.UserRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.HttpStatus
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.client.RestTestClient
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient

@AutoConfigureRestTestClient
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
    lateinit var testHelpers: TestHelpers


    @BeforeEach
    fun setup() {
        testHelpers = TestHelpers(restTestClient, jwtDecoder)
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
        testHelpers.postRequests("/me/staff-application", MockTokens.getUserMockToken()).isNoContent
    }

    @Test
    fun postStaffApplicationIncorrectRole() {
        userRepository.save(User(firebaseUid = "mockTokenStaff", name = "staff", role = Role.STAFF))
        testHelpers.postRequests("/me/staff-application", MockTokens.getStaffMockToken()).isForbidden
    }

    @Test
    fun postStaffApplicationAlreadyPending() {
        userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER, staffApplication = StaffApplication.PENDING))
        testHelpers.postRequests("/me/staff-application", MockTokens.getUserMockToken()).isEqualTo(HttpStatus.CONFLICT)
    }

    // --- PUT /me/assigned-marker --- //
    @Test
    fun putAssignedMarkerCorrect() {
        userRepository.save(User(firebaseUid = "mockTokenStaff", name = "staff", role = Role.STAFF))
        val marker = markerRepository.save(Marker(name = "mockMarker", lat = 0.0, lng = 0.0))
        testHelpers.putRequestsWithBody("/me/assigned-marker", MockTokens.getStaffMockToken(),
            AssignedMarkerRequest(marker.id!!)).isNoContent
    }

    @Test
    fun putAssignedMarkerIncorrectRole() {
        userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        val marker = markerRepository.save(Marker(name = "mockMarker", lat = 0.0, lng = 0.0))
        testHelpers.putRequestsWithBody("/me/assigned-marker", MockTokens.getUserMockToken(),
            AssignedMarkerRequest(marker.id!!)).isForbidden
    }

    @Test
    fun putAssignedMarkerIncorrectMarker() {
        userRepository.save(User(firebaseUid = "mockTokenStaff", name = "staff", role = Role.STAFF))
        testHelpers.putRequestsWithBody("/me/assigned-marker", MockTokens.getStaffMockToken(),
            AssignedMarkerRequest(markerId = 12345)).isNotFound
    }

    // --- DELETE /me/assigned-marker --- //
    @Test
    fun deleteAssignedMarkerCorrect() {
        val marker = markerRepository.save(Marker(name = "mockMarker", lat = 0.0, lng = 0.0))
        userRepository.save(User(firebaseUid = "mockTokenStaff", name = "staff", role = Role.STAFF, assignedMarker = marker))
        testHelpers.deleteRequests("/me/assigned-marker", MockTokens.getStaffMockToken()).isNoContent
    }

    @Test
    fun deleteAssignedMarkerIncorrectRole() {
        userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        testHelpers.deleteRequests("/me/assigned-marker", MockTokens.getUserMockToken()).isForbidden
    }

    @Test
    fun deletedAssignedMarkerNotAssigned() {
        userRepository.save(User(firebaseUid = "mockTokenStaff", name = "staff", role = Role.STAFF))
        testHelpers.deleteRequests("/me/assigned-marker", MockTokens.getStaffMockToken()).isForbidden
    }

    // --- GET /users --- //
    @Test
    fun getStaffApplicationCorrect() {
        userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
        userRepository.save(User(firebaseUid = "mockTokenUser", name = "User", role = Role.USER, staffApplication = StaffApplication.PENDING))
        testHelpers.getRequestsStaffApplication("/users", MockTokens.getAdminMockToken(), StaffApplication.PENDING).isOk
    }

    @Test
    fun getStaffApplicationIncorrectRole() {
        userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER))
        userRepository.save(User(firebaseUid = "mockTokenUser2", name = "user", role = Role.USER, staffApplication = StaffApplication.PENDING))
        testHelpers.getRequestsStaffApplication("/users", MockTokens.getUserMockToken(), StaffApplication.PENDING).isForbidden
    }

    // --- PATCH /users --- //
    @Test
    fun patchStaffApplicationCorrect() {
        userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
        val user = userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER, staffApplication = StaffApplication.PENDING))
        testHelpers.patchRequestsByIdWithBody("/users", MockTokens.getAdminMockToken(), user.id!!, UserUpdateRequest(StaffApplication.APPROVED)).isOk
    }

    @Test
    fun patchStaffApplicationIncorrectRole() {
        userRepository.save(User(firebaseUid = "mockTokenStaff", name = "staff", role = Role.STAFF))
        val user = userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER, staffApplication = StaffApplication.PENDING))
        testHelpers.patchRequestsByIdWithBody("/users", MockTokens.getStaffMockToken(), user.id!!, UserUpdateRequest(StaffApplication.APPROVED)).isForbidden
    }

    @Test
    fun patchStaffApplicationUserNotApplied() {
        userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
        val user = userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER, staffApplication = null))
        testHelpers.patchRequestsByIdWithBody("/users", MockTokens.getAdminMockToken(), user.id!!, UserUpdateRequest(StaffApplication.APPROVED)).isEqualTo(
            HttpStatus.CONFLICT)
    }

    @Test
    fun patchStaffApplicationUserAlreadyApproved() {
        userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
        val user = userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.STAFF))
        testHelpers.patchRequestsByIdWithBody("/users", MockTokens.getAdminMockToken(), user.id!!, UserUpdateRequest(StaffApplication.APPROVED)).isEqualTo(
            HttpStatus.CONFLICT)
    }

    @Test
    fun patchStaffApplicationInvalidDecision() {
        userRepository.save(User(firebaseUid = "mockTokenAdmin", name = "admin", role = Role.ADMIN))
        val user = userRepository.save(User(firebaseUid = "mockTokenUser", name = "user", role = Role.USER, staffApplication = StaffApplication.PENDING))
        testHelpers.patchRequestsByIdWithBody("/users", MockTokens.getAdminMockToken(), user.id!!, UserUpdateRequest(StaffApplication.PENDING)).isBadRequest
    }
}