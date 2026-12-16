package projeto.api_chamados.dto

import projeto.api_chamados.model.Perfil
import java.time.OffsetDateTime

data class UsuarioDetalhesView(
    val usuarioId: Long,
    val nome: String,
    val email: String,
    val perfil: Perfil,
    val setor: SetorView,
    val ativo: Boolean,
    val criadoEm: OffsetDateTime
)