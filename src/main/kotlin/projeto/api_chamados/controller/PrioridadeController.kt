package projeto.api_chamados.controller

import io.swagger.v3.oas.annotations.security.SecurityRequirement
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.support.ServletUriComponentsBuilder
import projeto.api_chamados.dto.NovaPrioridade
import projeto.api_chamados.dto.PrioridadeView
import projeto.api_chamados.model.Prioridade
import projeto.api_chamados.services.PrioridadeService

@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/prioridades")
class PrioridadeController(
    private val service: PrioridadeService
) {

    @GetMapping("/{prioridadeId}")
    fun buscarPrioridade(@PathVariable prioridadeId: Long): PrioridadeView {
        return service.buscarPrioridade(prioridadeId)
    }

    @GetMapping
    fun listarPrioridades(paginacao: Pageable): Page<PrioridadeView> {
        return service.listarPrioridades(paginacao)
    }

    @PostMapping
    fun cadastrarPrioridade(@RequestBody @Valid prioridadeAdicionada: NovaPrioridade): ResponseEntity<PrioridadeView> {
        val prioridadeView = service.cadastrarPrioridade(prioridadeAdicionada)
        val uri = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{prioridadeId}")
            .buildAndExpand(prioridadeView.prioridadeId)
            .toUri()
        return ResponseEntity.created(uri).body(prioridadeView)
    }

    @PutMapping("/{prioridadeId}")
    fun atualizarPrioridade(
        @PathVariable prioridadeId: Long,
        @RequestBody @Valid novaPrioridade: NovaPrioridade
    ): ResponseEntity<PrioridadeView> {
        val prioridadeView = service.atualizarPrioridade(prioridadeId, novaPrioridade)
        return ResponseEntity.ok().body(prioridadeView)
    }

}