package projeto.api_chamados.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

data class NovoChamado(
    @field:NotBlank(message = "O título não pode estar em branco")
    @field:Size(max = 120, message = "O título deve ter no máximo 120 caracteres")
    val titulo: String,
    @field:NotBlank(message = "A descrição não pode estar em branco")
    val descricao: String,
    @field:NotBlank(message = "O nome da categoria não pode estar em branco")
    @field:Size(max = 80, message = "O nome da categoria deve ter no máximo 80 caracteres")
    val nomeCategoria: String,
    @field:Size(max = 1, message = "A nota deve ser de 1 a 5")
    val avaliacaoNota: String?,
    @field:Size(max = 500, message = "O comentário da avaliação deve ter no máximo 500 caracteres")
    val avaliacaoComentario: String?
)
