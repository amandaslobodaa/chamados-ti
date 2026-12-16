package projeto.api_chamados.dto

import java.time.OffsetDateTime

data class ChamadoDetalhesView(
    val chamadoId: Long,
    val abertoEm: OffsetDateTime,
    val solicitante: UsuarioView,
    val prazoPrimeiraResposta: OffsetDateTime,
    val prazoSolucao: OffsetDateTime,
    val primeiraRespostaEm: OffsetDateTime? = null,
    val resolvidoEm: OffsetDateTime? = null,
    val fechadoEm: OffsetDateTime? = null,
    val canceladoEm: OffsetDateTime? = null,
    val avaliadoEm: OffsetDateTime? = null,
    val motivoCancelamento: String?,
    val version: Int = 0
)
