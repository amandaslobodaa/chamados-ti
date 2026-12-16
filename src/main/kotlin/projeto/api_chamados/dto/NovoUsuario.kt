package projeto.api_chamados.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import projeto.api_chamados.model.Perfil

data class NovoUsuario(
    @field:NotBlank(message = "O nome não pode estar em branco")
    @field:Size(max = 120, message = "O nome deve ter no máximo 120 caracteres")
    var nome: String,
    @field:NotBlank(message = "O email não pode estar em branco")
    @field:Email(message = "Email inválido")
    @field:Size(max = 160, message = "O email deve ter no máximo 160 caracteres")
    var email: String,
    @field:NotBlank(message = "A senha não pode estar em branco")
    @field:Size(min = 6, message = "A senha deve ter no minímo 6 caracteres")
    var senha: String,
    var perfil: Perfil,
    var setor: Long,
    var ativo: Boolean = true
)