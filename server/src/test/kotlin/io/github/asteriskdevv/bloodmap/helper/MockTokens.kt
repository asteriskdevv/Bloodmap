package io.github.asteriskdevv.bloodmap.helper

import org.springframework.security.oauth2.jwt.Jwt

object MockTokens {
    fun getUserMockToken() = Jwt.withTokenValue("mockTokenUser").header("alg", "none").subject("mockTokenUser").claim("name", "user").build()
    fun getStaffMockToken() = Jwt.withTokenValue("mockTokenStaff").header("alg", "none").subject("mockTokenStaff").claim("name", "staff").build()
    fun getAdminMockToken() = Jwt.withTokenValue("mockTokenAdmin").header("alg", "none").subject("mockTokenAdmin").claim("name", "admin").build()
    fun getInvalidMockToken() = Jwt.withTokenValue("mockTokenInvalid").header("alg", "none").subject("mockTokenInvalid").build()
}