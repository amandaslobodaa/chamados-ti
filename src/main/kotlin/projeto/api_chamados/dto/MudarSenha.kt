package projeto.api_chamados.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class MudarSenha(
    @field:NotBlank(message = "A senha não pode estar em branco")
    val senhaAtual: String,
    @field:NotBlank(message = "A nova senha não pode estar em branco")
    @field:Size(min = 7, message = "A nova senha precisa ter no mínimo 7 caracteres")
    val novaSenha: String
)