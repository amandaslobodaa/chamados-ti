package projeto.api_chamados.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size

data class NovaPrioridade(
    @field:NotBlank(message = "O nome da prioridade não pode estar em branco")
    @field:Size(max = 40, message = "O nome da prioridade pode ter até 40 caracteres")
    val nome: String,
    @field:NotNull(message = "A ordem da prioridade não pode estar em branco")
    @field:Positive(message = "A ordem deve ser maior que zero")
    val ordem: Int?,
    @field:NotNull(message = "As horas da primeira resposta são obrigatórias")
    @field:Positive(message = "As horas da primeira resposta devem ser maior que zero")
    val horasPrimeiraResposta: Int?,
    @field:NotNull(message = "As horas de solução são obrigatórias")
    @field:Positive(message = "As horas de solução devem ser maior que zero")
    val horasSolucao : Int?,
    val ativo: Boolean = true
)