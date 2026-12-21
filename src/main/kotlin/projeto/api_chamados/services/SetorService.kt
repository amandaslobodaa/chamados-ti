package projeto.api_chamados.services

import jakarta.transaction.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import projeto.api_chamados.dto.NovoSetor
import projeto.api_chamados.dto.SetorView
import projeto.api_chamados.exceptions.RecursoNaoEncontradoException
import projeto.api_chamados.exceptions.RegraNegocioException
import projeto.api_chamados.mapper.SetorMapper
import projeto.api_chamados.mapper.SetorViewMapper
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
   // private fun totaisPorStatus(chamados: List<Chamado>): List<TotalStatusView> {
////        return Status.entries.map { status ->
////            TotalStatusView(status, chamados.count { it.status == status }.toLong())
////        }
////    }
////
////    private fun totaisPorCategoria(chamados: List<Chamado>): List<TotalCategoriaView> {
////        return chamados.groupBy { it.categoria.nome }
////            .map { (nome, lista) -> TotalCategoriaView(nome, lista.size.toLong()) }
////            .sortedByDescending { it.total }
////    }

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

////    @Transactional(readOnly = true)
////    fun gerarPainel(inicio: OffsetDateTime?, fim: OffsetDateTime?): PainelView {
////        val agora = OffsetDateTime.now(ZoneOffset.UTC)
////        val fimPeriodo = fim ?: agora
////        val inicioPeriodo = inicio ?: fimPeriodo.minusDays(30)
////        if (inicioPeriodo.isAfter(fimPeriodo)) {
////            throw RegraNegocioException("PERIODO_INVALIDO", "A data inicial deve ser anterior à data final")
////        }
////
////        val chamados = chamadoRepository.buscarNoPeriodo(inicioPeriodo, fimPeriodo)
////        val pausadoPorChamado: Map<Long, Duration> = pausaRepository
////            .buscarFechadasNoPeriodo(inicioPeriodo, fimPeriodo)
////            .groupBy { it.chamado.chamadoId }
////            .mapValues { (_, pausas) ->
////                pausas.mapNotNull { pausa -> pausa.fim?.let { Duration.between(pausa.inicio, it) } }
////                    .fold(Duration.ZERO) { total, duracao -> total.plus(duracao) }
////            }
////
////        return PainelView(
////            inicio = inicioPeriodo,
////            fim = fimPeriodo,
////            totalChamados = chamados.size.toLong(),
////            porStatus = totaisPorStatus(chamados),
////            porCategoria = totaisPorCategoria(chamados),
////            sla = calcularSla(chamados),
////            atrasados = listarAtrasados(chamados, agora),
////            tecnicos = calcularTecnicos(chamados, pausadoPorChamado)
////        )
////    }
////
////
////    // RF-31: dentro do SLA = resolvido até o prazo de solução (que já inclui as pausas, RN-009)
////    private fun calcularSla(chamados: List<Chamado>): SlaView {
////        val resolvidos = chamados.filter { it.resolvidoEm != null }
////        val dentro = resolvidos.count { it.resolvidoEm?.isAfter(it.prazoSolucao) == false }
////        val percentual = if (resolvidos.isEmpty()) null else arredondar(dentro * 100.0 / resolvidos.size)
////        return SlaView(resolvidos.size.toLong(), dentro.toLong(), percentual)
////    }
////

////
////