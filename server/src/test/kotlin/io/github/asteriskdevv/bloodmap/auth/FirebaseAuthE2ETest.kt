package io.github.asteriskdevv.bloodmap.auth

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
class FirebaseAuthE2ETest {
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
    fun signUp() : SignUpResponse {
        val key = requireNotNull(environment.getProperty("firebase.web-api-key"))
        val response = try {
            RestClient.create().post()
                .uri("https://identitytoolkit.googleapis.com/v1/accounts:signUp?key={key}", key)
                .contentType(MediaType.APPLICATION_JSON)
                .body(SignUpRequest(email, password))
                .retrieve()
                .body(SignUpResponse::class.java)
        } catch(e: RestClientResponseException) {
            throw IllegalStateException("Could not sign up ${e.message} ${e.responseBodyAsString}")
        }
//        println(response)
    return requireNotNull(response)
    }

//    @Test
    fun signIn() : SignInResponse {
        val key = requireNotNull(environment.getProperty("firebase.web-api-key"))
        val response = try {
            RestClient.create().post()
                .uri("https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key={key}", key)
                .contentType(MediaType.APPLICATION_JSON)
                .body(SignInRequest(email, password))
                .retrieve()
                .body(SignInResponse::class.java)

        } catch(e: RestClientResponseException) {
            throw IllegalStateException("Could not login ${e.message} ${e.responseBodyAsString}")
        }
//        println(response)
    return requireNotNull(response)
    }

//    @Test
    fun updateName(idToken: String) : UpdateResponse {
//        val idToken = signIn().idToken
        val key = requireNotNull(environment.getProperty("firebase.web-api-key"))
        val response = try {
            RestClient.create().post()
                .uri("https://identitytoolkit.googleapis.com/v1/accounts:update?key={key}", key)
                .contentType(MediaType.APPLICATION_JSON)
                .body(UpdateRequest(idToken,name))
                .retrieve()
                .body(UpdateResponse::class.java)
        } catch(e: RestClientResponseException) {
            throw IllegalStateException("Could not update name ${e.message} ${e.responseBodyAsString}")
        }
    return requireNotNull(response)
//        println(response)
    }

//    @Test
    fun decodeToken(idToken: String) : Map<String, Any> {
//        val idToken = signIn().idToken
        return jwtDecoder.decode(idToken).claims
    }

    @Test
    fun authFlow() {
        val idToken = signUp().idToken
        val response = updateName(idToken)
        val idTokenAfterSignIn = signIn().idToken

        println("Register\n" + decodeToken(idToken))
        println("After Login\n" + decodeToken(idTokenAfterSignIn))

        val meResponse = restTestClient.get()
            .uri("/me")
            .headers { it.setBearerAuth(idTokenAfterSignIn) }
            .exchange()
            .expectStatus().isOk
            .expectBody(UserResponse::class.java)
            .returnResult()
            .responseBody
        println("/me\n" + meResponse)
    }
}
