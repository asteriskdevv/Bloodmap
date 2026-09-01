package io.github.asteriskdevv.bloodmap.helper

import io.github.asteriskdevv.bloodmap.auth.SignInRequest
import io.github.asteriskdevv.bloodmap.auth.SignInResponse
import io.github.asteriskdevv.bloodmap.auth.SignUpRequest
import io.github.asteriskdevv.bloodmap.auth.SignUpResponse
import io.github.asteriskdevv.bloodmap.auth.UpdateRequest
import io.github.asteriskdevv.bloodmap.auth.UpdateResponse
import io.github.asteriskdevv.bloodmap.dto.UserResponse
import io.github.asteriskdevv.bloodmap.dto.UserUpdateRequest
import io.github.asteriskdevv.bloodmap.enums.StaffApplication
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import org.springframework.http.MediaType
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.test.web.servlet.client.RestTestClient
import org.springframework.test.web.servlet.client.StatusAssertions
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientResponseException
import java.time.LocalDate
import java.time.ZoneId

class TestHelpers(
    private val restTestClient: RestTestClient,
    private val jwtDecoder: JwtDecoder
) {

    fun signUp(email: String, password: String, key: String) : SignUpResponse {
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
        return requireNotNull(response)
    }

    fun signIn(email: String, password: String, key: String) : SignInResponse {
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
        return requireNotNull(response)
    }

    fun updateName(idToken: String, name: String, key: String) : UpdateResponse {
        val response = try {
            RestClient.create().post()
                .uri("https://identitytoolkit.googleapis.com/v1/accounts:update?key={key}", key)
                .contentType(MediaType.APPLICATION_JSON)
                .body(UpdateRequest(idToken, name))
                .retrieve()
                .body(UpdateResponse::class.java)
        } catch(e: RestClientResponseException) {
            throw IllegalStateException("Could not update name ${e.message} ${e.responseBodyAsString}")
        }
        return requireNotNull(response)
    }

    fun getMe(idToken: String) : UserResponse {
        val response = restTestClient.get()
            .uri("/me")
            .headers { it.setBearerAuth(idToken) }
            .exchange()
            .expectStatus().isOk
            .expectBody(UserResponse::class.java)
            .returnResult()
            .responseBody
        return requireNotNull(response)
    }

    fun getRequests(uri: String, jwt: Jwt) : StatusAssertions {
        whenever(jwtDecoder.decode(any())).thenReturn(jwt)
        return restTestClient.get()
            .uri(uri)
            .headers { it.setBearerAuth("mockToken") }
            .exchange()
            .expectStatus()
    }

    fun getRequestsById(uri: String, jwt: Jwt, id: Long) : StatusAssertions {
        whenever(jwtDecoder.decode(any())).thenReturn(jwt)
        return restTestClient.get()
            .uri("$uri/{id}", id)
            .headers { it.setBearerAuth("mockToken") }
            .exchange()
            .expectStatus()
    }

    fun getRequestsByIdAndDomainInOneDay(uri: String, jwt: Jwt, id: Long, domain: String, date: LocalDate, zone: ZoneId) : StatusAssertions {
        whenever(jwtDecoder.decode(any())).thenReturn(jwt)
        return restTestClient.get()
            .uri("$uri/{id}/$domain?date={date}&zone={zone}", id, date, zone)
            .headers { it.setBearerAuth("mockToken") }
            .exchange()
            .expectStatus()
    }

    fun getRequestsWithParams(uri: String, jwt: Jwt, paramsName: String, params: Any) : StatusAssertions {
        whenever(jwtDecoder.decode(any())).thenReturn(jwt)
        var param: Any = params
        if(params is Collection<*>) {
            param = params.joinToString(",")
        }

        return restTestClient.get()
            .uri("$uri?$paramsName={params}", param)
            .headers { it.setBearerAuth("mockToken") }
            .exchange()
            .expectStatus()
    }

    fun postRequests(uri: String, jwt: Jwt) : StatusAssertions {
        whenever(jwtDecoder.decode(any())).thenReturn(jwt)
        return restTestClient.post()
            .uri(uri)
            .headers { it.setBearerAuth("mockToken") }
            .contentType(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
    }

    fun postRequestsWithBody(uri: String, jwt: Jwt, body: Any) : StatusAssertions {
        whenever(jwtDecoder.decode(any())).thenReturn(jwt)
        return restTestClient.post()
            .uri(uri)
            .headers { it.setBearerAuth("mockToken") }
            .contentType(MediaType.APPLICATION_JSON)
            .body(body)
            .exchange()
            .expectStatus()
    }


    fun putRequests(uri: String, jwt: Jwt) : StatusAssertions {
        whenever(jwtDecoder.decode(any())).thenReturn(jwt)
        return restTestClient.put()
            .uri(uri)
            .headers { it.setBearerAuth("mockToken") }
            .contentType(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
    }

    fun putRequestsWithBody(uri: String, jwt: Jwt, body: Any) : StatusAssertions {
        whenever(jwtDecoder.decode(any())).thenReturn(jwt)
        return restTestClient.put()
            .uri(uri)
            .headers { it.setBearerAuth("mockToken") }
            .contentType(MediaType.APPLICATION_JSON)
            .body(body)
            .exchange()
            .expectStatus()
    }

    fun putRequestsByIdWithBody(uri: String, jwt: Jwt, id: Long, body: Any) : StatusAssertions {
        whenever(jwtDecoder.decode(any())).thenReturn(jwt)
        return restTestClient.put()
            .uri("$uri/{id}", id)
            .headers { it.setBearerAuth("mockToken") }
            .contentType(MediaType.APPLICATION_JSON)
            .body(body)
            .exchange()
            .expectStatus()
    }

    fun putRequestsByIdAndDomainWithBody(uri: String, jwt: Jwt, id: Long, domain: String, body: Any) : StatusAssertions {
        whenever(jwtDecoder.decode(any())).thenReturn(jwt)
        return restTestClient.put()
            .uri("$uri/{id}/$domain", id)
            .headers { it.setBearerAuth("mockToken") }
            .contentType(MediaType.APPLICATION_JSON)
            .body(body)
            .exchange()
            .expectStatus()
    }

    fun deleteRequests(uri: String, jwt: Jwt) : StatusAssertions {
        whenever(jwtDecoder.decode(any())).thenReturn(jwt)
        return restTestClient.delete()
            .uri(uri)
            .headers { it.setBearerAuth("mockToken") }
            .exchange()
            .expectStatus()
    }

    fun deleteRequestsById(uri: String, jwt: Jwt, id: Long) : StatusAssertions {
        whenever(jwtDecoder.decode(any())).thenReturn(jwt)
        return restTestClient.delete()
            .uri("$uri/{id}", id)
            .headers { it.setBearerAuth("mockToken") }
            .exchange()
            .expectStatus()
    }

    fun patchRequestsWithBody(uri: String, jwt: Jwt, body: Any) : StatusAssertions {
        whenever(jwtDecoder.decode(any())).thenReturn(jwt)
        return restTestClient.patch()
            .uri(uri)
            .headers { it.setBearerAuth("mockToken") }
            .contentType(MediaType.APPLICATION_JSON)
            .body(body)
            .exchange()
            .expectStatus()
    }

    fun patchRequestsByIdWithBody(uri: String, jwt: Jwt, id: Long, body: Any) : StatusAssertions {
        whenever(jwtDecoder.decode(any())).thenReturn(jwt)
        return restTestClient.patch()
            .uri("$uri/{id}", id)
            .headers { it.setBearerAuth("mockToken") }
            .contentType(MediaType.APPLICATION_JSON)
            .body(body)
            .exchange()
            .expectStatus()
    }
}