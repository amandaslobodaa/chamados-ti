package projeto.api_chamados.dto

import jakarta.validation.constraints.NotBlank

data class ResolverChamado(
    @field:NotBlank(message = "A solução não pode estar em branco")
    val solucao: String
)
