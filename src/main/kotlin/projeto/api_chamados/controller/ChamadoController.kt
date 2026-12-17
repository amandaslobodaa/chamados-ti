package projeto.api_chamados.controller

import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.support.ServletUriComponentsBuilder
import projeto.api_chamados.dto.ChamadoView
import projeto.api_chamados.dto.NovoChamado
import projeto.api_chamados.services.ChamadoService

@RestController
@RequestMapping("/chamados")
class ChamadoController(
    private val service: ChamadoService
) {
    @PostMapping
    fun abrirChamado(
        @RequestBody @Valid novoChamado: NovoChamado,
        autenticacao: Authentication
    ): ResponseEntity<ChamadoView> {
        val chamadoView = service.abrirChamado(novoChamado, autenticacao.name)
        val uri = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{chamadoId}")
            .buildAndExpand(chamadoView.chamadoId)
            .toUri()
        return ResponseEntity.created(uri).body(chamadoView)
    }
}