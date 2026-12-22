package projeto.api_chamados.controller

import io.swagger.v3.oas.annotations.security.SecurityRequirement
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.support.ServletUriComponentsBuilder
import projeto.api_chamados.dto.CategoriaView
import projeto.api_chamados.dto.NovaCategoria
import projeto.api_chamados.services.CategoriaService

@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/categorias")
class CategoriaController(
    private val service: CategoriaService
) {

    @GetMapping("/{categoriaId}")
    fun buscarCategoria(@PathVariable categoriaId: Long): CategoriaView {
        return service.buscarCategoria(categoriaId)
    }

    @GetMapping
    fun listarCategorias(@RequestParam(required = false) ativo: Boolean?, paginacao: Pageable): Page<CategoriaView> {
        return service.listarCategorias(ativo,paginacao)
    }

    @PostMapping
    fun cadastrarCategoria(@RequestBody @Valid categoriaCadastrada: NovaCategoria): ResponseEntity<CategoriaView> {
        val categoriaView = service.cadastrarCategoria(categoriaCadastrada)
        val uri = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{categoriaId}")
            .buildAndExpand(categoriaView.categoriaId)
            .toUri()
        return ResponseEntity.created(uri).body(categoriaView)
    }

    @PutMapping("/{categoriaId}")
    fun atualizarCategoria(
        @PathVariable categoriaId: Long,
        @RequestBody @Valid categoriaCadastrada: NovaCategoria
    ): ResponseEntity<CategoriaView> {
        val categoriaView = service.atualizarCategoria(categoriaId, categoriaCadastrada)
        return ResponseEntity.ok().body(categoriaView)
    }
}