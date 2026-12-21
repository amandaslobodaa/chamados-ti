package projeto.api_chamados.dto

data class SLAView(
    val totalResolvidos: Long,
    val noPrazo: Long,
    val percentual: Double?
)
