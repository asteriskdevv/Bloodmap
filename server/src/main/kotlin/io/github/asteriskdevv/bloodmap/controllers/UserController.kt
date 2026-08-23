package io.github.asteriskdevv.bloodmap.controllers


import io.github.asteriskdevv.bloodmap.dto.UserResponse
import io.github.asteriskdevv.bloodmap.services.UserService
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class UserController(
    private val userService: UserService
) {
    @GetMapping("/me")
    fun getMe(@AuthenticationPrincipal jwt: Jwt) : UserResponse {
        return userService.getMe(jwt)
    }

}