package projeto.api_chamados.dto

data class ErroView(
    val status: Int,
    val codigo: String,
    val mensagem: String,
    val campos: List<CampoErroView>? = null
)