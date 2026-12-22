package projeto.api_chamados.controller

import io.swagger.v3.oas.annotations.security.SecurityRequirement
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.web.PageableDefault
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.support.ServletUriComponentsBuilder
import projeto.api_chamados.dto.AvaliarChamado
import projeto.api_chamados.dto.CancelarChamado
import projeto.api_chamados.dto.ChamadoComentarioView
import projeto.api_chamados.dto.ChamadoDetalhesView
import projeto.api_chamados.dto.ChamadoHistoricoView
import projeto.api_chamados.dto.ChamadoView
import projeto.api_chamados.dto.MudarPrioridade
import projeto.api_chamados.dto.NovoChamado
import projeto.api_chamados.dto.NovoChamadoComentario
import projeto.api_chamados.dto.PedirInformacao
import projeto.api_chamados.dto.ReabrirChamado
import projeto.api_chamados.dto.ResolverChamado
import projeto.api_chamados.dto.TransferirChamado
import projeto.api_chamados.model.Status
import projeto.api_chamados.services.ChamadoService
import java.time.OffsetDateTime

@SecurityRequirement(name = "bearerAuth")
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

    @GetMapping
    fun listarChamados(
        @RequestParam(required = false) status: Status?,
        @RequestParam(required = false) categoriaId: Long?,
        @RequestParam(required = false) prioridadeId: Long?,
        @RequestParam(required = false) responsavelId: Long?,
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) inicio: OffsetDateTime?,
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) fim: OffsetDateTime?,
        @RequestParam(required = false) atrasados: Boolean?,
        @PageableDefault(sort = ["abertoEm"], direction = Sort.Direction.DESC) paginacao: Pageable,
        authentication: Authentication
    ): Page<ChamadoView> {
        return service.listarChamados(
            authentication.name, status, categoriaId, prioridadeId, responsavelId, inicio, fim, atrasados, paginacao
        )
    }

    @GetMapping("/{chamadoId}")
    fun buscarChamado(@PathVariable chamadoId: Long, authentication: Authentication): ChamadoView {
        return service.buscarChamado(chamadoId, authentication.name)
    }

    @GetMapping("/{chamadoId}/detalhes")
    fun buscarDetalhesChamado(@PathVariable chamadoId: Long, authentication: Authentication): ChamadoDetalhesView {
        return service.buscarDetalhesChamado(chamadoId, authentication.name)
    }

    @GetMapping("/{chamadoId}/comentarios")
    fun listarComentarios(
        @PathVariable chamadoId: Long,
        authentication: Authentication
    ): List<ChamadoComentarioView> {
        return service.listarComentarios(chamadoId, authentication.name)
    }

    @GetMapping("/{chamadoId}/historico")
    fun listarHistorico(
        @PathVariable chamadoId: Long,
        authentication: Authentication
    ): List<ChamadoHistoricoView> {
        return service.listarHistorico(chamadoId, authentication.name)
    }

    @PostMapping("/{chamadoId}/comentarios")
    fun comentarChamado(
        @PathVariable chamadoId: Long,
        @RequestBody @Valid dados: NovoChamadoComentario,
        authentication: Authentication
    ): ResponseEntity<ChamadoComentarioView> {
        val comentario = service.comentarChamado(chamadoId, dados, authentication.name)
        return ResponseEntity.status(HttpStatus.CREATED).body(comentario)
    }

    @PostMapping("/{chamadoId}/assumir")
    fun assumirChamado(@PathVariable chamadoId: Long, authentication: Authentication): ChamadoView {
        return service.assumirChamado(chamadoId, authentication.name)
    }

    @PostMapping("/{chamadoId}/transferir")
    fun transferirChamado(
        @PathVariable chamadoId: Long,
        @RequestBody @Valid dados: TransferirChamado,
        authentication: Authentication
    ): ChamadoView {
        return service.transferirChamado(chamadoId, dados, authentication.name)
    }

    @PutMapping("/{chamadoId}/prioridade")
    fun mudarPrioridade(
        @PathVariable chamadoId: Long,
        @RequestBody @Valid dados: MudarPrioridade,
        authentication: Authentication
    ): ChamadoView {
        return service.mudarPrioridade(chamadoId, dados, authentication.name)
    }

    @PostMapping("/{chamadoId}/pedir-informacao")
    fun pedirInformacaoSolicitante(
        @PathVariable chamadoId: Long,
        @RequestBody @Valid dados: PedirInformacao,
        authentication: Authentication
    ): ChamadoView {
        return service.pedirInformacaoSolicitante(chamadoId, dados, authentication.name)
    }

    @PostMapping("/{chamadoId}/resolver")
    fun resolverChamado(
        @PathVariable chamadoId: Long,
        @RequestBody @Valid dados: ResolverChamado,
        authentication: Authentication
    ): ChamadoView {
        return service.resolverChamado(chamadoId, dados, authentication.name)
    }

    @PostMapping("/{chamadoId}/confirmar")
    fun confirmarSolucao(
        @PathVariable chamadoId: Long,
        authentication: Authentication
    ): ChamadoView {
        return service.confirmarSolucao(chamadoId, authentication.name)
    }

    @PostMapping("/{chamadoId}/reabrir")
    fun reabrirChamado(
        @PathVariable chamadoId: Long,
        @RequestBody @Valid dados: ReabrirChamado,
        authentication: Authentication
    ): ChamadoView {
        return service.reabrirChamado(chamadoId, dados, authentication.name)
    }

    @PostMapping("/{chamadoId}/cancelar")
    fun cancelarChamado(
        @PathVariable chamadoId: Long,
        @RequestBody @Valid dados: CancelarChamado,
        authentication: Authentication
    ): ChamadoView {
        return service.cancelarChamado(chamadoId, dados, authentication.name)
    }

    @PostMapping("/{chamadoId}/avaliacao")
    fun avaliarChamado(
        @PathVariable chamadoId: Long,
        @RequestBody @Valid dados: AvaliarChamado,
        authentication: Authentication
    ): ChamadoView {
        return service.avaliarChamado(chamadoId, dados, authentication.name)
    }
}
