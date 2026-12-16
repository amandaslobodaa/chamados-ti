package projeto.api_chamados.dto

import projeto.api_chamados.model.Status

data class ChamadoView(
    val chamadoId: Long,
    val numero: String,
    val titulo: String,
    val descricao: String,
    val status: Status,
    val nomeCategoria: String,
    val prioridade: String,
    val registradoPor: UsuarioView,
    val responsavel: UsuarioDetalhesView?,
    val solucao: String?,
    val avaliacaoNota: Short?,
    val avaliacaoComentario: String?
)