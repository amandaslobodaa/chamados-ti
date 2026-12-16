package projeto.api_chamados.services

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import projeto.api_chamados.dto.NovaPrioridade
import projeto.api_chamados.dto.PrioridadeView
import projeto.api_chamados.exceptions.RecursoNaoEncontradoException
import projeto.api_chamados.exceptions.RegraNegocioException
import projeto.api_chamados.mapper.PrioridadeMapper
import projeto.api_chamados.mapper.PrioridadeViewMapper
import projeto.api_chamados.repository.PrioridadeRepository

@Service
class PrioridadeService(
    private val repository: PrioridadeRepository,
    private val prioridadeViewMapper: PrioridadeViewMapper,
    private val prioridadeMapper: PrioridadeMapper
) {

    fun buscarPrioridade(id: Long): PrioridadeView {
        val prioridade =
            repository.findById(id).orElseThrow { RecursoNaoEncontradoException("Prioridade não encontrada") }
        return prioridadeViewMapper.map(prioridade)
    }

    fun listarPrioridades(paginacao: Pageable): Page<PrioridadeView> {
        return repository.findAll(paginacao)
            .map { prioridadeViewMapper.map(it) }
    }

    @Transactional
    fun cadastrarPrioridade(novaPrioridade: NovaPrioridade): PrioridadeView {
        val prioridadeExiste = repository.findByNome(novaPrioridade.nome)
        if (prioridadeExiste != null) {
            throw RegraNegocioException("PRIORIDADE_DUPLICADA", "Prioridade já existente")
        } else {
            if (novaPrioridade.horasSolucao!! <= novaPrioridade.horasPrimeiraResposta!!) {
                throw RegraNegocioException(
                    "SLA_INVALIDO",
                    "As horas de solução devem ser maiores que as horas da primeira resposta"
                )
            } else {
                val prioridade = prioridadeMapper.map(novaPrioridade)
                val prioridadeAdicionada = repository.save(prioridade)
                return prioridadeViewMapper.map(prioridadeAdicionada)
            }
        }
    }

    @Transactional
    fun atualizarPrioridade(id: Long, novaPrioridade: NovaPrioridade): PrioridadeView {
        val prioridade =
            repository.findById(id).orElseThrow { RecursoNaoEncontradoException("Prioridade não encontrada") }
        val prioridadeExiste = repository.findByNome(novaPrioridade.nome)

        if (prioridadeExiste != null && prioridadeExiste.prioridadeId != prioridade.prioridadeId) {
            throw RegraNegocioException("PRIORIDADE_DUPLICADA", "Prioridade já existente")
        } else {
            if (novaPrioridade.horasSolucao!! <= novaPrioridade.horasPrimeiraResposta!!) {
                throw RegraNegocioException(
                    "SLA_INVALIDO",
                    "As horas de solução devem ser maiores que as horas da primeira resposta"
                )
            } else {
                prioridade.nome = novaPrioridade.nome
                prioridade.ordem = novaPrioridade.ordem!!
                prioridade.horasPrimeiraResposta = novaPrioridade.horasPrimeiraResposta
                prioridade.horasSolucao = novaPrioridade.horasSolucao
                prioridade.ativo = novaPrioridade.ativo

                val prioridadeAtualizada = repository.save(prioridade)
                return prioridadeViewMapper.map(prioridadeAtualizada)
            }
        }
    }
}

