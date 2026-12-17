package projeto.api_chamados.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull


data class TransferirChamado(
    @field:NotNull(message = "O técnico não pode estar em branco")
    val tecnicoId: Long?,
    @field:NotBlank(message = "O motivo não pode estar em branco")
    val motivo: String
)
