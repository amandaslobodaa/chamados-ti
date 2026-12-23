package projeto.api_chamados.services

import jakarta.transaction.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import projeto.api_chamados.dto.NovoSetor
import projeto.api_chamados.dto.SetorView
import projeto.api_chamados.dto.TotalCategoriaView
import projeto.api_chamados.dto.TotalStatusView
import projeto.api_chamados.exceptions.RecursoNaoEncontradoException
import projeto.api_chamados.exceptions.RegraNegocioException
import projeto.api_chamados.mapper.SetorMapper
import projeto.api_chamados.mapper.SetorViewMapper
import projeto.api_chamados.model.Chamado
import projeto.api_chamados.model.Status
import projeto.api_chamados.repository.SetorRepository


@Service
class SetorService(
    private val repository: SetorRepository,
    private val setorViewMapper: SetorViewMapper,
    private val setorMapper: SetorMapper
) {

    fun buscarSetor(id: Long): SetorView {
        val setor = repository.findById(id).orElseThrow { (RecursoNaoEncontradoException("Setor não encontrado")) }
        return setorViewMapper.map(setor)
    }

    fun listarSetores(paginacao: Pageable): Page<SetorView> {
        return repository.findAll(paginacao)
            .map { setorViewMapper.map(it) }
    }


    @Transactional
    fun adicionarSetor(novoSetor: NovoSetor): SetorView {
        val setorExiste = repository.findByNome(novoSetor.nome)
        if (setorExiste != null) {
            throw RegraNegocioException("SETOR_DUPLICADO", "Setor já existente")
        } else {
            val setor = setorMapper.map(novoSetor)
            val setorAdicionado = repository.save(setor)
            return setorViewMapper.map(setorAdicionado)
        }
    }
    private fun totaisPorStatus(chamados: List<Chamado>): List<TotalStatusView> {
        return Status.entries.map { status ->
            TotalStatusView(status, chamados.count { it.status == status }.toLong())
        }
    }

    private fun totaisPorCategoria(chamados: List<Chamado>): List<TotalCategoriaView> {
        return chamados.groupBy { it.categoria.nome }
            .map { (nome, lista) -> TotalCategoriaView(nome, lista.size.toLong()) }
            .sortedByDescending { it.total }
    }

    @Transactional
    fun atualizarSetor(id: Long, novoSetor: NovoSetor): SetorView {
        val setor = repository.findById(id).orElseThrow { (RecursoNaoEncontradoException("Setor não encontrado")) }
        val setorExiste = repository.findByNome(novoSetor.nome)

        if (setorExiste != null && setorExiste.setorId != setor.setorId) {
            throw RegraNegocioException("SETOR_DUPLICADO", "Setor já existente")
        } else {
            setor.nome = novoSetor.nome
            setor.ativo = novoSetor.ativo
            val setorAtualizado = repository.save(setor)
            return setorViewMapper.map(setorAtualizado)
        }

    }
}