package projeto.api_chamados.dto

data class IndicadorView(
    val tecnicoId: Long,
    val nome: String,
    val chamados: Long,
    val mediaPrimeiraResposta: Double?,
    val mediaSolucao: Double?,
    val mediaAvaliacao: Double?,
    val totalAvaliacoes: Long
)
