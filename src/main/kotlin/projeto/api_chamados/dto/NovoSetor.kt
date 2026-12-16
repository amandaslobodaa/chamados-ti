package projeto.api_chamados.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class NovoSetor(
    @field:NotBlank(message = "O nome do setor não pode estar em branco")
    @field:Size(max = 80, message = "O nome do setor deve ter no máximo 80 caracteres")
    var nome: String,
    var ativo: Boolean,
)
