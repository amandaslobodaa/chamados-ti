package projeto.api_chamados.config

import io.jsonwebtoken.JwtException
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.stereotype.Component
import java.util.*
import javax.crypto.SecretKey

@Component
class JWTUtil(
    @Value("\${jwt.secret}") private val secret: String,
    @Value("\${jwt.expiration}") private val expiration: Long
) {

    private val signingKey: SecretKey = Keys.hmacShaKeyFor(secret.toByteArray())

    fun generateToken(
        username: String,
        authorities: Collection<GrantedAuthority>
    ): String {
        val agora = System.currentTimeMillis()
        return Jwts.builder()
            .subject(username)
            .claim("role", authorities.map { it.authority })
            .issuedAt(Date(agora))
            .expiration(Date(agora + expiration))
            .signWith(signingKey)
            .compact()
    }

    fun isValid(jwt: String?): Boolean {
        if (jwt.isNullOrBlank()) {
            return false
        }
        return try {
            Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(jwt)
            true
        } catch (e: JwtException) {
            false
        } catch (e: IllegalArgumentException) {
            false
        }
    }

    fun getAuthentication(jwt: String): Authentication {
        val claims = Jwts.parser()
            .verifyWith(signingKey)
            .build()
            .parseSignedClaims(jwt)
            .payload

        val roles = claims["role"] as? List<*> ?: emptyList<Any>()
        val authorities = roles.map { SimpleGrantedAuthority(it.toString()) }

        return UsernamePasswordAuthenticationToken(claims.subject, null, authorities)
    }
}