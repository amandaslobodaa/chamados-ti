package projeto.api_chamados.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

data class NovaCategoria(
    @field:NotBlank(message = "O nome não pode estar em branco")
    @field:Size(max = 80, message = "A categoria deve ter no máximo 80 caracteres")
    var nome: String,
    @field:NotNull(message = "A prioridade não pode estar em branco") var prioridadePadrao: Long,
    var ativo: Boolean = true
)
