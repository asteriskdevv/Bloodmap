package io.github.asteriskdevv.bloodmap.configurations

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.Customizer
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.web.SecurityFilterChain

@Configuration
class AuthenticationConfiguration {
    @Bean
    fun securityFilterChain(
        http: HttpSecurity,
        problemDetailErrorHandler: ProblemDetailErrorHandler
    ) : SecurityFilterChain {
        http.authorizeHttpRequests { authorization ->
            authorization.anyRequest().authenticated()
        }.exceptionHandling { exceptions ->
            exceptions.authenticationEntryPoint(problemDetailErrorHandler)
        }.oauth2ResourceServer { resourceServer ->
            resourceServer.jwt(Customizer.withDefaults())
            resourceServer.authenticationEntryPoint(problemDetailErrorHandler)
        }
        return http.build()
    }
}