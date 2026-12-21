package projeto.api_chamados.dto

import projeto.api_chamados.model.Status
import java.time.OffsetDateTime

data class ChamadoAtrasadoView(
    val chamadoId: Long,
    val numero: String,
    val titulo: String,
    val status: Status,
    val responsavel: String?,
    val prazoSolucao: OffsetDateTime
)
