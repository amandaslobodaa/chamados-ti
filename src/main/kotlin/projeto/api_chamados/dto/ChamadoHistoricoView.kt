package projeto.api_chamados.dto

import projeto.api_chamados.model.Campo
import java.time.OffsetDateTime

data class ChamadoHistoricoView(
    val chamadoHistoricoId: Long,
    val usuario: UsuarioView?,
    val campo: Campo,
    val valorAnterior: String?,
    val valorNovo: String,
    val observacao: String?,
    val criadoEm: OffsetDateTime
)
