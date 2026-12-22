package projeto.api_chamados.controller

import io.swagger.v3.oas.annotations.security.SecurityRequirement
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.support.ServletUriComponentsBuilder
import projeto.api_chamados.dto.NovoSetor
import projeto.api_chamados.dto.SetorView
import projeto.api_chamados.services.SetorService

@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/setores")
class SetorController(
    private val service: SetorService
) {

    @GetMapping("/{setorId}")
    fun buscarSetor(@PathVariable setorId: Long): SetorView {
        return service.buscarSetor(setorId)
    }

    @GetMapping
    fun listarSetores(paginacao: Pageable): Page<SetorView> {
        return service.listarSetores(paginacao)
    }

    @PostMapping
    fun adicionarSetor(@RequestBody @Valid setorAdicionado: NovoSetor): ResponseEntity<SetorView> {
        val setorView = service.adicionarSetor(setorAdicionado)
        val uri = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{setorId}")
            .buildAndExpand(setorView.setorId)
            .toUri()
        return ResponseEntity.created(uri).body(setorView)
    }

    @PutMapping("/{setorId}")
    fun atualizarSetor(
        @PathVariable setorId: Long,
        @RequestBody @Valid novoSetor: NovoSetor
    ): ResponseEntity<SetorView> {
        val setorView = service.atualizarSetor(setorId, novoSetor)
        return ResponseEntity.ok().body(setorView)
    }
}