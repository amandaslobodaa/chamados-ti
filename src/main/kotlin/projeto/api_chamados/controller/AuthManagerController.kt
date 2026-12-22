package projeto.api_chamados.controller

import io.swagger.v3.oas.annotations.security.SecurityRequirements
import jakarta.validation.Valid
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import projeto.api_chamados.config.JWTUtil
import projeto.api_chamados.dto.Login
import projeto.api_chamados.dto.Token
import projeto.api_chamados.services.UsuarioDetails

@RestController
@RequestMapping("/login")
class AuthManagerController(
    private val authenticationManager: AuthenticationManager,
    private val jwtUtil: JWTUtil
) {
    @SecurityRequirements
    @PostMapping
    fun logar(@RequestBody @Valid login: Login): Token {
        val authentication = authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken(login.email, login.senha)
        )
        val userDetails = authentication.principal as UsuarioDetails
        val token = jwtUtil.generateToken(userDetails.username, userDetails.authorities)
        return Token(token, userDetails.usuario.perfil)
    }
}