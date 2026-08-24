package io.github.asteriskdevv.bloodmap.auth

import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.core.env.Environment
import org.springframework.http.MediaType
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientResponseException

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Tag("authE2E")
class FirebaseAuthE2ETest {
    @Autowired
    lateinit var jwtDecoder: JwtDecoder
    @Autowired
    lateinit var environment: Environment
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

    @Test
    fun signInAndUpdateName() {
        val idToken = signIn().idToken
        val key = requireNotNull(environment.getProperty("firebase.web-api-key"))
        val response = try {
            RestClient.create().post()
                .uri("https://identitytoolkit.googleapis.com/v1/accounts:update?key={key}", key)
                .contentType(MediaType.APPLICATION_JSON)
                .body(UpdateRequest(idToken,name))
                .retrieve()
                .body(String::class.java)
        } catch(e: RestClientResponseException) {
            throw IllegalStateException("Could not update name ${e.message} ${e.responseBodyAsString}")
        }
        println(response)
    }

    @Test
    fun decodeToken() {
        val idToken = signIn().idToken
        println(jwtDecoder.decode(idToken).claims)
    }
}
