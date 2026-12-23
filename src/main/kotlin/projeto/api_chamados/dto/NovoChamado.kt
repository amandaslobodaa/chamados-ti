package projeto.api_chamados.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

data class NovoChamado(
    @field:NotBlank(message = "O título é obrigatório")
    @field:Size(max = 120, message = "O título deve ter no máximo 120 caracteres")
    val titulo: String,
    @field:NotBlank(message = "A descrição é obrigatória")
    val descricao: String,
    @field:NotNull(message = "A categoria é obrigatória")
    val categoriaId: Long?,
    val solicitanteId: Long? = null
)
