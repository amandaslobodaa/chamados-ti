package projeto.api_chamados.mapper

import org.springframework.stereotype.Component
import projeto.api_chamados.dto.NovaPrioridade
import projeto.api_chamados.model.Prioridade

@Component
class PrioridadeMapper() {
    fun map(i: NovaPrioridade): Prioridade {
        return Prioridade(
            nome = i.nome,
            ordem = i.ordem!!,
            ativo = i.ativo,
            horasPrimeiraResposta = i.horasPrimeiraResposta!!,
            horasSolucao = i.horasSolucao!!
        )
    }
}