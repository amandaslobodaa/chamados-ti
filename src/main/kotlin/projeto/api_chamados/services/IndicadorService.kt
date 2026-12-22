package projeto.api_chamados.services

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import projeto.api_chamados.dto.*
import projeto.api_chamados.exceptions.RegraNegocioException
import projeto.api_chamados.model.Chamado
import projeto.api_chamados.model.Status
import projeto.api_chamados.repository.ChamadoPausaRepository
import projeto.api_chamados.repository.ChamadoRepository
import java.time.Duration
import java.time.OffsetDateTime
import java.time.ZoneOffset

@Service
class IndicadorService(
    private val chamadoRepository: ChamadoRepository,
    private val pausaRepository: ChamadoPausaRepository
) {

    @Transactional(readOnly = true)
    fun gerarPainelIndicador(inicio: OffsetDateTime?, fim: OffsetDateTime?): PainelView {
        val agora = OffsetDateTime.now(ZoneOffset.UTC)
        val fimPeriodo = fim ?: agora
        val inicioPeriodo = inicio ?: fimPeriodo.minusDays(30)
        if (inicioPeriodo.isAfter(fimPeriodo)) {
            throw RegraNegocioException("PERIODO_INVALIDO", "A data inicial deve ser anterior da data final")
        } else {
            val chamados = chamadoRepository.buscarEmPeriodo(inicioPeriodo, fimPeriodo)
            val pausadoPorChamado: Map<Long, Duration> = pausaRepository
                .buscarFechadasNoPeriodo(inicioPeriodo, fimPeriodo)
                .groupBy { it.chamado.chamadoId }
                .mapValues { (_, pausas) ->
                    pausas.mapNotNull { pausa -> pausa.fim?.let { Duration.between(pausa.inicio, it) } }
                        .fold(Duration.ZERO) { total, duracao -> total.plus(duracao) }
                }

            return PainelView(
                inicio = inicioPeriodo,
                fim = fimPeriodo,
                totalChamados = chamados.size.toLong(),
                totalStatus = totalPorStatus(chamados),
                totalCategorias = totalPorCategoria(chamados),
                sla = calculoSla(chamados),
                atrasados = listarAtrasados(chamados, agora),
                tecnicos = calculoTecnicos(chamados, pausadoPorChamado)
            )
        }
    }

    @Transactional
    private fun listarAtrasados(chamados: List<Chamado>, agora: OffsetDateTime): List<ChamadoAtrasadoView> {
        val encerrados = setOf(Status.RESOLVIDO, Status.FECHADO, Status.CANCELADO)
        return chamados
            .filter { it.status !in encerrados && it.prazoSolucao.isBefore(agora) }
            .sortedBy { it.prazoSolucao }
            .map {
                ChamadoAtrasadoView(
                    chamadoId = it.chamadoId,
                    numero = it.numero,
                    titulo = it.titulo,
                    status = it.status,
                    responsavel = it.responsavel?.nome,
                    prazoSolucao = it.prazoSolucao
                )
            }
    }

    private fun calculoTecnicos(
        chamados: List<Chamado>,
        pausadoPorChamado: Map<Long, Duration>
    ):
            List<IndicadorTecnicoView> {
        return chamados
            .filter { it.responsavel != null }
            .groupBy { it.responsavel!!.usuarioId }
            .map { (tecnicoId, lista) ->
                val primeiraResposta = lista.mapNotNull { chamado ->
                    chamado.primeiraRespostaEm?.let { horas(Duration.between(chamado.abertoEm, it)) }
                }
                val solucao = lista.mapNotNull { chamado ->
                    chamado.resolvidoEm?.let {
                        val pausado = pausadoPorChamado[chamado.chamadoId] ?: Duration.ZERO
                        horas(Duration.between(chamado.abertoEm, it).minus(pausado))
                    }
                }
                val notas = lista.mapNotNull { it.avaliacaoNota?.toDouble() }

                IndicadorTecnicoView(
                    tecnicoId = tecnicoId,
                    nome = lista.first().responsavel!!.nome,
                    chamados = lista.size.toLong(),
                    mediaPrimeiraResposta = media(primeiraResposta),
                    mediaSolucao = media(solucao),
                    mediaAvaliacao = media(notas),
                    totalAvaliacoes = notas.size.toLong()
                )
            }
            .sortedBy { it.nome }
    }

    private fun calculoSla(chamados: List<Chamado>): SLAView {
        val resolvidos = chamados.filter { it.resolvidoEm != null }
        val noPrazo = resolvidos.count { it.resolvidoEm?.isAfter(it.prazoSolucao) == false }
        val percentual = if (resolvidos.isEmpty()) {
            null
        } else {
            arredondar(noPrazo * 100.0 / resolvidos.size)
        }
        return SLAView(resolvidos.size.toLong(), noPrazo.toLong(), percentual)
    }

    private fun totalPorStatus(chamados: List<Chamado>): List<TotalStatusView> {
        return Status.entries.map { status ->
            TotalStatusView(status, chamados.count { it.status == status }.toLong())
        }
    }

    private fun totalPorCategoria(chamados: List<Chamado>): List<TotalCategoriaView> {
        return chamados.groupBy { it.categoria.nome }
            .map { (nome, lista) -> TotalCategoriaView(nome, lista.size.toLong()) }
            .sortedByDescending { it.total }
    }

    private fun arredondar(valor: Double): Double = Math.round(valor * 100) / 100.0

    private fun media(valores: List<Double>): Double? {
        return if (valores.isEmpty()) {
            null
        } else arredondar(valores.average())
    }

    private fun horas(duracao: Duration): Double = duracao.toMinutes() / 60.0
}
