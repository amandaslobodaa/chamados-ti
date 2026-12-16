package projeto.api_chamados.services

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import projeto.api_chamados.dto.CategoriaView
import projeto.api_chamados.dto.NovaCategoria
import projeto.api_chamados.exceptions.RecursoNaoEncontradoException
import projeto.api_chamados.exceptions.RegraNegocioException
import projeto.api_chamados.mapper.CategoriaMapper
import projeto.api_chamados.mapper.CategoriaViewMapper
import projeto.api_chamados.repository.CategoriaRepository
import projeto.api_chamados.repository.PrioridadeRepository

@Service
class CategoriaService(
    private val categoriaRepository: CategoriaRepository,
    private val prioridadeRepository: PrioridadeRepository,
    private val categoriaMapper: CategoriaMapper,
    private val categoriaViewMapper: CategoriaViewMapper
) {

    @Transactional(readOnly = true)
    fun buscarCategoria(id: Long): CategoriaView {
        val categoria =
            categoriaRepository.findById(id).orElseThrow { RecursoNaoEncontradoException("Categoria não encontrada") }
        return categoriaViewMapper.map(categoria)
    }

    @Transactional(readOnly = true)
    fun listarCategorias(ativo: Boolean?, paginacao: Pageable): Page<CategoriaView> {
        val categorias = if (ativo == null) {
            categoriaRepository.findAll(paginacao)
        } else {
            categoriaRepository.findByAtivo(ativo, paginacao)
        }
        return categorias.map { categoriaViewMapper.map(it) }
    }

    @Transactional
    fun cadastrarCategoria(novaCategoria: NovaCategoria): CategoriaView {
        val categoriaExiste = categoriaRepository.findByNome(novaCategoria.nome)
        if (categoriaExiste != null) {
            throw RegraNegocioException("CATEGORIA_DUPLICADA", "Categoria já existente")
        } else {
            val prioridadePadrao = prioridadeRepository.findById(novaCategoria.prioridadePadraoId!!)
                .orElseThrow { RecursoNaoEncontradoException("Prioridade não encontrada") }

            val categoria = categoriaMapper.map(novaCategoria, prioridadePadrao)
            val categoriaAdicionada = categoriaRepository.save(categoria)
            return categoriaViewMapper.map(categoriaAdicionada)
        }
    }


    @Transactional
    fun atualizarCategoria(id: Long, novaCategoria: NovaCategoria): CategoriaView {
        val categoria =
            categoriaRepository.findById(id).orElseThrow { RecursoNaoEncontradoException("Categoria não encontrada") }
        val categoriaExiste = categoriaRepository.findByNome(novaCategoria.nome)

        if (categoriaExiste != null && categoriaExiste.categoriaId != categoria.categoriaId) {
            throw RegraNegocioException("CATEGORIA_DUPLICADA", "Categoria já existente")
        } else {
            val prioridadePadrao = prioridadeRepository.findById(novaCategoria.prioridadePadraoId!!)
                .orElseThrow { RecursoNaoEncontradoException("Prioridade não encontrada") }

            categoria.nome = novaCategoria.nome
            categoria.prioridadePadrao = prioridadePadrao
            categoria.ativo = novaCategoria.ativo

            val categoriaAtualizada = categoriaRepository.save(categoria)
            return categoriaViewMapper.map(categoriaAtualizada)
        }
    }
}
