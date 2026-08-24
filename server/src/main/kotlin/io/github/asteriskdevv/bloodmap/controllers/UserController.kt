package io.github.asteriskdevv.bloodmap.controllers


import io.github.asteriskdevv.bloodmap.dto.UserResponse
import io.github.asteriskdevv.bloodmap.entities.Marker
import io.github.asteriskdevv.bloodmap.services.UserService
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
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

    // --- role: USER --- //
    @PostMapping("/me/staff-application")
    fun setStaffApplication(@AuthenticationPrincipal jwt: Jwt) : UserResponse {
        return userService.setStaffApplication(jwt)
    }

    // --- role: STAFF --- //
    @PutMapping("/me/assigned-marker")
    fun putAssignedMarker(@AuthenticationPrincipal jwt: Jwt, @RequestBody markerId: Long) : UserResponse {
        return userService.putAssignedMarker(jwt, markerId)
    }

    @DeleteMapping("/me/assigned-marker")
    fun deleteAssignedMarker(@AuthenticationPrincipal jwt: Jwt, @RequestBody markerId: Long) : UserResponse {
        return userService.deleteAssignedMarker(jwt, markerId)
    }

    // --- role: ADMIN --- //

}