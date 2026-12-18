package projeto.api_chamados.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class ReabrirChamado(
    @field:NotBlank(message = "O motivo não pode estar em branco")
    @field:Size(max = 500, message = "O motivo deve ter no máximo 500 caracteres")
    val motivo: String
)
