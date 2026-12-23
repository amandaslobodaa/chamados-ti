package projeto.api_chamados.controller

import io.swagger.v3.oas.annotations.security.SecurityRequirement
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.support.ServletUriComponentsBuilder
import projeto.api_chamados.dto.AtualizarUsuario
import projeto.api_chamados.dto.NovoUsuario
import projeto.api_chamados.dto.UsuarioView
import projeto.api_chamados.services.UsuarioService

@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/usuarios")
class UsuarioController(
    private val service: UsuarioService
) {

    @GetMapping("/{usuarioId}")
    fun buscarUsuario(@PathVariable usuarioId: Long): UsuarioView {
        return service.buscarPorId(usuarioId)
    }

    @GetMapping
    fun listarUsuarios(paginacao: Pageable): Page<UsuarioView> {
        return service.listarUsuarios(paginacao)
    }

    @PostMapping
    fun cadastrarUsuario(@RequestBody @Valid usuarioCadastrado: NovoUsuario): ResponseEntity<UsuarioView> {
        val usuarioView = service.cadastrarUsuario(usuarioCadastrado)
        val uri = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{usuarioId}")
            .buildAndExpand(usuarioView.usuarioId)
            .toUri()
        return ResponseEntity.created(uri).body(usuarioView)
    }

    @PutMapping("/{usuarioId}")
    fun atualizarUsuario(
        @PathVariable usuarioId: Long,
        @RequestBody @Valid dados: AtualizarUsuario
    ): ResponseEntity<UsuarioView> {
        val usuarioView = service.atualizarUsuario(usuarioId, dados)
        return ResponseEntity.ok().body(usuarioView)
    }
}