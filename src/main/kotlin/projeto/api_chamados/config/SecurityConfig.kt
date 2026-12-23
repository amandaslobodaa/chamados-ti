package projeto.api_chamados.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.invoke
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource
import projeto.api_chamados.exceptions.AcessoNegado
import projeto.api_chamados.exceptions.EntryPointJson
import projeto.api_chamados.security.JWTAuthenticationFilter

@Configuration
class SecurityConfig(
    private val jwtUtil: JWTUtil,
    private val entryPointJson: EntryPointJson, private val acessoNegado: AcessoNegado
) {
    @Bean
    fun authenticationManager(authenticationConfiguration: AuthenticationConfiguration): AuthenticationManager {
        return authenticationConfiguration.authenticationManager
    }

    @Bean
    fun corsConfiguration(): CorsConfigurationSource {
        val configuration = CorsConfiguration()
        configuration.allowedOrigins = listOf("http://localhost:4200")
        configuration.allowedMethods = listOf("GET", "POST", "PUT", "DELETE")
        configuration.allowedHeaders = listOf("*")
        configuration.allowCredentials = true
        val source = UrlBasedCorsConfigurationSource()
        source.registerCorsConfiguration("/**", configuration)
        return source
    }

    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain {
        http {
            cors { }
            csrf {
                disable()
            }
            sessionManagement {
                sessionCreationPolicy = SessionCreationPolicy.STATELESS
            }
            exceptionHandling {
                authenticationEntryPoint = entryPointJson
                accessDeniedHandler = acessoNegado
            }
            authorizeHttpRequests {
                authorize(HttpMethod.OPTIONS, "/**", permitAll)
                authorize("/login", permitAll)
                authorize("/error", permitAll)
                authorize("/v3/api-docs/**", permitAll)
                authorize("/swagger-ui/**", permitAll)
                authorize("/swagger-ui.html", permitAll)

                authorize(HttpMethod.GET, "/prioridades/**", authenticated)
                authorize("/prioridades/**", hasRole("ADMIN"))
                authorize("/usuarios/**", hasRole("ADMIN"))
                authorize("/setores/**", hasRole("ADMIN"))
                authorize(HttpMethod.GET, "/categorias/**", authenticated)
                authorize("/categorias/**", hasRole("ADMIN"))
                authorize("/indicadores/**", hasRole("ADMIN"))
                authorize(anyRequest, authenticated)
            }
        }
        http.addFilterBefore(
            JWTAuthenticationFilter(jwtUtil),
            UsernamePasswordAuthenticationFilter::class.java
        )
        return http.build()
    }
}