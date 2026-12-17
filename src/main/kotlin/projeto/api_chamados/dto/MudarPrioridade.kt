package projeto.api_chamados.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

data class MudarPrioridade(
    @field:NotNull(message = "A prioridade não pode estar em branco")
    val prioridadeId: Long?,
    @field:NotBlank(message = "A justificativa não pode estar em branco")
    @field:Size(max = 500, message = "A justificativa deve ter no máximo 500 caracteres")
    val justificativa: String
)
