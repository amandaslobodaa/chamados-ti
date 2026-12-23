package projeto.api_chamados.dto

import jakarta.validation.constraints.NotBlank

data class ResolverChamado(
    @field:NotBlank(message = "A solução é obrigatória")
    val solucao: String
)
