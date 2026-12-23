package projeto.api_chamados.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import projeto.api_chamados.model.Perfil

data class AtualizarUsuario(
    @field:NotBlank(message = "O nome é obrigatório")
    @field:Size(max = 120, message = "O nome deve ter no máximo 120 caracteres")
    val nome: String,
    @field:NotBlank(message = "O email é obrigatório")
    @field:Email(message = "Email inválido")
    val email: String,
    @field:NotNull(message = "O perfil é obrigatório")
    val perfil: Perfil?,
    @field:NotNull(message = "O setor é obrigatório")
    val setor: Long?,
    @field:NotNull(message = "Informar se o usuário está ativo é obrigatório")
    val ativo: Boolean?
)
