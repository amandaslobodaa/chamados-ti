package projeto.api_chamados.dto

import java.time.OffsetDateTime

data class ChamadoAnexoView(
    val chamadoAnexoId: Long,
    val enviadoPor: UsuarioView,
    val nomeOriginal: String,
    val tipoConteudo: String,
    val tamanhoBytes: Long,
    val criadoEm: OffsetDateTime
)
