package projeto.api_chamados.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty

data class NovoChamadoComentario(
    @field:NotBlank(message = "O texto é obrigatório")
    var texto: String,
    var interno: Boolean
)
