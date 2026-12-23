package projeto.api_chamados.controller

import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.core.Authentication
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.ResponseStatus
import projeto.api_chamados.dto.MudarSenha
import projeto.api_chamados.services.UsuarioService

@Controller
class PerfilUsuarioController(
    private val service: UsuarioService
) {
    @PutMapping("/senha")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun mudarSenha(@RequestBody @Valid dados: MudarSenha, authentication: Authentication) {
        service.mudarSenha(authentication.name, dados)
    }
}