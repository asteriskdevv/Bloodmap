package io.github.asteriskdevv.bloodmap.configurations

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType.APPLICATION_PROBLEM_JSON_VALUE
import org.springframework.http.ProblemDetail
import org.springframework.security.core.AuthenticationException
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.stereotype.Component
import tools.jackson.databind.ObjectMapper

@Component
class ProblemDetailErrorHandler(
    val mapper: ObjectMapper
) : AuthenticationEntryPoint {
    override fun commence(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authException: AuthenticationException
    ) {
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer")
        response.contentType = APPLICATION_PROBLEM_JSON_VALUE
        response.status = HttpStatus.UNAUTHORIZED.value()
        mapper.writeValue(response.writer, ProblemDetail.forStatusAndDetail(
            HttpStatus.UNAUTHORIZED, "Invalid ID Token is provided."
        ))
    }
}