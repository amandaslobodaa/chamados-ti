package projeto.api_chamados.dto

import java.time.OffsetDateTime

data class ChamadoComentarioView(
    val chamadoComentarioId: Long,
    val autor: UsuarioView,
    val texto: String,
    val interno: Boolean,
    val criadoEm: OffsetDateTime
)
