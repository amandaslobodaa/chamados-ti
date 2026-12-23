package projeto.api_chamados.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

data class NovaCategoria(
    @field:NotBlank(message = "O nome é obrigatório")
    @field:Size(max = 80, message = "A categoria deve ter no máximo 80 caracteres")
    val nome: String,
    @field:NotNull(message = "A prioridade padrão é obrigatória")
    val prioridadePadraoId: Long?,
    val ativo: Boolean = true
)
