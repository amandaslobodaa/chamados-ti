package projeto.api_chamados.dto

import jakarta.validation.constraints.NotBlank

data class PedirInformacao(
    @field:NotBlank(message = "A pergunta não pode estar em branco")
    val pergunta: String
)
