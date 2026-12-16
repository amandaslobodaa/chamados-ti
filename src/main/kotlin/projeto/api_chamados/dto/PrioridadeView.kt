package projeto.api_chamados.dto

data class PrioridadeView (
    val prioridadeId: Long,
    val nome: String,
    val ordem: Int,
    val horasPrimeiraResposta: Int,
    val horasSolucao: Int,
    val ativo: Boolean
)