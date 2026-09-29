package io.github.asteriskdevv.bloodmap.controllers


import io.github.asteriskdevv.bloodmap.dto.AssignedMarkerRequest
import io.github.asteriskdevv.bloodmap.dto.DonationResponse
import io.github.asteriskdevv.bloodmap.dto.UserResponse
import io.github.asteriskdevv.bloodmap.dto.UserUpdateRequest
import io.github.asteriskdevv.bloodmap.entities.Marker
import io.github.asteriskdevv.bloodmap.enums.BloodType
import io.github.asteriskdevv.bloodmap.enums.StaffApplication
import io.github.asteriskdevv.bloodmap.services.UserService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
class UserController(
    private val userService: UserService
) {
    // --- role: ANYONE --- //
    @GetMapping("/me")
    fun getMe(@AuthenticationPrincipal jwt: Jwt) : UserResponse {
        return userService.getMe(jwt)
    }

    @GetMapping("/me/donations")
    fun getMeDonations(@AuthenticationPrincipal jwt: Jwt) : List<DonationResponse> {
        return userService.getMeDonations(jwt)
    }

    // --- role: USER --- //
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PostMapping("/me/staff-application")
    fun postStaffApplication(@AuthenticationPrincipal jwt: Jwt) {
        userService.postStaffApplication(jwt)
    }

    // --- role: STAFF --- //
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PutMapping("/me/assigned-marker")
    fun putAssignedMarker(@AuthenticationPrincipal jwt: Jwt, @Valid @RequestBody assignedMarkerRequest: AssignedMarkerRequest) {
        userService.putAssignedMarker(jwt, assignedMarkerRequest)
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/me/assigned-marker")
    fun deleteAssignedMarker(@AuthenticationPrincipal jwt: Jwt) {
        userService.deleteAssignedMarker(jwt)
    }

    // --- role: ADMIN --- //
    @GetMapping("/users")
    fun getStaffApplications(@AuthenticationPrincipal jwt: Jwt, @RequestParam(required = true) staffApplication: StaffApplication ) : List<UserResponse> {
        return userService.getStaffApplications(jwt, staffApplication)
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PatchMapping("/users/{id}")
    fun patchStaffApplication(@AuthenticationPrincipal jwt: Jwt, @PathVariable("id") id: Long, @Valid @RequestBody userUpdateRequest: UserUpdateRequest) {
        userService.patchStaffApplication(jwt, id, userUpdateRequest)
    }
}