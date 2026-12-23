package projeto.api_chamados.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull


data class TransferirChamado(
    @field:NotNull(message = "O técnico é obrigatório")
    val tecnicoId: Long?,
    @field:NotBlank(message = "O motivo é obrigatório")
    val motivo: String
)
