package projeto.api_chamados.dto

import projeto.api_chamados.model.Prioridade

data class CategoriaView(
    val categoriaId: Long,
    val nome: String,
    val prioridadePadrao: PrioridadeView,
    val ativo: Boolean
)
