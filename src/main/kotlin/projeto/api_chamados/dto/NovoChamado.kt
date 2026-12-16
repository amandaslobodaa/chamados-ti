package projeto.api_chamados.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

data class NovoChamado(
    @field:NotBlank(message = "O título não pode estar em branco")
    @field:Size(max = 120, message = "O título deve ter no máximo 120 caracteres")
    var titulo: String,
    @field:NotBlank(message = "A descrição não pode estar em branco") var descricao: String,
    var categoriaId: Long
)
