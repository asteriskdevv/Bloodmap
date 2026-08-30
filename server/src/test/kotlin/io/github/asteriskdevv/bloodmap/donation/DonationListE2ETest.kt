package io.github.asteriskdevv.bloodmap.donation

import io.github.asteriskdevv.bloodmap.dto.AssignedMarkerRequest
import io.github.asteriskdevv.bloodmap.dto.DonationCreateRequest
import io.github.asteriskdevv.bloodmap.dto.DonationResponse
import io.github.asteriskdevv.bloodmap.dto.MarkerRequest
import io.github.asteriskdevv.bloodmap.dto.MarkerResponse
import io.github.asteriskdevv.bloodmap.dto.UserResponse
import io.github.asteriskdevv.bloodmap.dto.UserUpdateRequest
import io.github.asteriskdevv.bloodmap.entities.Marker
import io.github.asteriskdevv.bloodmap.enums.Role
import io.github.asteriskdevv.bloodmap.enums.StaffApplication
import io.github.asteriskdevv.bloodmap.helper.TestHelpers
import io.github.asteriskdevv.bloodmap.repositories.UserRepository
import org.springframework.http.MediaType
import org.springframework.core.env.Environment
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.test.web.servlet.client.RestTestClient
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId


@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Tag("donationE2E")
class DonationListE2ETest @Autowired constructor(
    val environment: Environment,
    val userRepository: UserRepository,
    val restTestClient: RestTestClient,
    val jwtDecoder: JwtDecoder
) {
    private val testHelpers = TestHelpers(restTestClient, jwtDecoder)
    @Test
    fun getDonations() {
        val key = requireNotNull(environment.getProperty("firebase.web-api-key"))

        val user = User("user@example.com", "userPassword", "user")
        val staff = User("staff@example.com", "staffPassword", "staff")
        val admin = User("admin@example.com", "adminPassword", "admin")

//        val staffIdToken = register(email, password, name) // Only for the first run!
        var userIdToken = login(user.email, user.password, key)
        var staffIdToken = login(staff.email, staff.password, key)
        var adminIdToken = login(admin.email, admin.password, key)

        updateName(userIdToken, user.name, key)
        updateName(staffIdToken, staff.name, key)
        updateName(adminIdToken, admin.name, key)

        userIdToken = login(user.email, user.password, key)
        staffIdToken = login(staff.email, staff.password, key)
        adminIdToken = login(admin.email, admin.password, key)



        val userMe = updateDatabase(userIdToken)
        val staffMe = updateDatabase(staffIdToken)
        val adminMe = updateDatabase(adminIdToken)

        applyStaffRole(staffIdToken)

        setAdminRole(adminMe.id)

        approveStaffApplication(adminIdToken, staffMe.id)

        val markerResponse = createMarker(adminIdToken)
        val marker = Marker(markerResponse.id, markerResponse.name, markerResponse.lat, markerResponse.lng, shortages=markerResponse.shortages.toSet())

        assignMarker(staffIdToken, requireNotNull(marker.id))

        createDonation(userIdToken, requireNotNull(marker.id))

        val donations = getDonations(staffIdToken, requireNotNull(marker.id), LocalDate.now(), ZoneId.of("Australia/Melbourne"))
        println(donations.contentToString())

    }

    fun register(email: String, password: String, name: String, key: String) : String {
        val loginResponse = testHelpers.signUp(email, password, key)
        testHelpers.updateName(loginResponse.idToken, name, key)
        val updatedResponse = testHelpers.signIn(email, password, key)
        return updatedResponse.idToken
    }

    fun updateName(idToken: String, name: String, key: String) {
        testHelpers.updateName(idToken, name, key)
    }

    fun login(email: String, password: String, key: String) : String {
        val updatedResponse = testHelpers.signIn(email, password, key)
        return updatedResponse.idToken
    }

    fun updateDatabase(idToken: String) : UserResponse {
        return testHelpers.getMe(idToken)
    }

    fun setAdminRole(id: Long) {
        val user = requireNotNull(userRepository.findByIdAndDeletedAtIsNull(id))
        user.role = Role.ADMIN
        userRepository.save(user)
    }

    fun applyStaffRole(idToken: String) {
        val response = restTestClient.post()
            .uri("/me/staff-application")
            .headers { it.setBearerAuth(idToken) }
            .contentType(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isNoContent
            .expectBody().isEmpty()
    }

    fun approveStaffApplication(idToken: String, id: Long) {
        val response = restTestClient.patch()
            .uri("/users/{id}", id)
            .headers { it.setBearerAuth(idToken) }
            .contentType(MediaType.APPLICATION_JSON)
            .body(UserUpdateRequest(StaffApplication.APPROVED))
            .exchange()
            .expectStatus().isOk
            .expectBody().isEmpty()
    }

    fun createMarker(idToken: String) : MarkerResponse {
        val response = restTestClient.post()
            .uri("/markers")
            .headers { it.setBearerAuth(idToken) }
            .contentType(MediaType.APPLICATION_JSON)
            .body(MarkerRequest("exampleMarker", 0.0, 0.0))
            .exchange()
            .expectStatus().isCreated
            .expectBody(MarkerResponse::class.java)
            .returnResult()
            .responseBody
        return requireNotNull(response)
    }

    fun assignMarker(idToken: String, markerId: Long) {
        val response = restTestClient.put()
            .uri("/me/assigned-marker")
            .headers { it.setBearerAuth(idToken) }
            .contentType(MediaType.APPLICATION_JSON)
            .body(AssignedMarkerRequest(markerId))
            .exchange()
            .expectStatus().isNoContent
            .expectBody().isEmpty()
    }

    fun createDonation(idToken: String, markerId: Long) : DonationResponse {
        val response = restTestClient.post()
            .uri("/donations")
            .headers { it.setBearerAuth(idToken) }
            .contentType(MediaType.APPLICATION_JSON)
            .body(DonationCreateRequest(markerId, scheduledAt = Instant.now().plusSeconds(1000)))
            .exchange()
            .expectStatus().isCreated
            .expectBody(DonationResponse::class.java)
            .returnResult()
            .responseBody
        return requireNotNull(response)
    }

    fun getDonations(idToken: String, id: Long, date: LocalDate, zone: ZoneId) : Array<DonationResponse> {
        val donations = restTestClient.get()
            .uri("/markers/{id}/donations?date={date}&zone={zone}", id, date, zone)
            .headers { it.setBearerAuth(idToken) }
            .exchange()
            .expectStatus().isOk
            .expectBody(Array<DonationResponse>::class.java)
            .returnResult()
            .responseBody
        return requireNotNull(donations)
    }

}