package io.github.asteriskdevv.bloodmap.auth

import io.github.asteriskdevv.bloodmap.donation.TestHelpers
import io.github.asteriskdevv.bloodmap.dto.UserResponse
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.core.env.Environment
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.test.web.servlet.client.RestTestClient
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientResponseException

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Tag("authE2E")
class FirebaseAuthE2ETest(
    val testHelpers: TestHelpers
) {
    @Autowired
    lateinit var jwtDecoder: JwtDecoder
    @Autowired
    lateinit var environment: Environment
    @Autowired
    lateinit var restTestClient: RestTestClient

    val email: String = "example@example.com"
    val password: String = "examplePassword"
    val name: String = "John Doe"

//    @Test
    fun decodeToken(idToken: String) : Map<String, Any> {
//        val idToken = signIn().idToken
        return jwtDecoder.decode(idToken).claims
    }

    @Test
    fun authFlow() {
        val key = requireNotNull(environment.getProperty("firebase.web-api-key"))
        val idToken = testHelpers.signUp(email, password, key).idToken
        val response = testHelpers.updateName(idToken, name, key)
        val idTokenAfterSignIn = testHelpers.signIn(email, password, key).idToken

        println("Register\n" + decodeToken(idToken))
        println("After Login\n" + decodeToken(idTokenAfterSignIn))

        val meResponse = testHelpers.getMe(idTokenAfterSignIn)
        println("/me\n" + meResponse)
    }
}
