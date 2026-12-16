package projeto.api_chamados.security

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import projeto.api_chamados.config.JWTUtil

@Component
class JWTAuthenticationFilter(
    private val jwtUtil: JWTUtil
) : OncePerRequestFilter() {

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val authorization = request.getHeader("Authorization")
        val token = getTokenDetail(authorization)

        if (token != null) {
            if (jwtUtil.isValid(token)) {
                val authentication = jwtUtil.getAuthentication(token)
                SecurityContextHolder.getContext().authentication = authentication
            }
        }

        filterChain.doFilter(request, response)
    }

    private fun getTokenDetail(token: String?): String? {
        if (token != null && token.startsWith("Bearer ", ignoreCase = true)) {
            return token.substring(7).trim()
        }
        return null
    }
}