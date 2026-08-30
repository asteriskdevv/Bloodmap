package io.github.asteriskdevv.bloodmap.helper

import org.springframework.security.oauth2.jwt.Jwt

object MockTokens {
    fun getUserMockToken() = Jwt.withTokenValue("mockTokenUser").header("alg", "none").subject("mockTokenUser").build()
    fun getStaffMockToken() = Jwt.withTokenValue("mockTokenStaff").header("alg", "none").subject("mockTokenStaff").build()
    fun getAdminMockToken() = Jwt.withTokenValue("mockTokenAdmin").header("alg", "none").subject("mockTokenAdmin").build()
}