package projeto.api_chamados.dto

import projeto.api_chamados.model.Status

data class TotalStatusView(
    val status: Status,
    val total: Long
)
