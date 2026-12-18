package projeto.api_chamados.dto

import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

data class AvaliarChamado(
    @field:NotNull(message = "A nota não pode estar em branco")
    @field:Min(value = 1, message = "A nota não pode ser menor que 1")
    @field:Max(value = 5, message = "A nota não pode ser maior que 5")
    val nota: Int?,
    @field:Size(max = 500, message = "O comentário deve ter no máximo 500 caracteres")
    val comentario: String?
)
