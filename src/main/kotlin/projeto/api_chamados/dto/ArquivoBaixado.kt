package projeto.api_chamados.dto

import org.springframework.core.io.Resource

data class ArquivoBaixado(
    val recurso: Resource,
    val nome: String,
    val tipo: String
)
