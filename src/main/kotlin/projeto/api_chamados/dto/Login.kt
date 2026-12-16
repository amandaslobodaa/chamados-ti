package projeto.api_chamados.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank

data class Login(
    @field:NotBlank @field:Email val email: String,
    @field:NotBlank val senha: String
)