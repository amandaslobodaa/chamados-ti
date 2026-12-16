package projeto.api_chamados.mapper

import org.springframework.stereotype.Component
import projeto.api_chamados.dto.PrioridadeView
import projeto.api_chamados.model.Prioridade

@Component
class PrioridadeViewMapper : Mapper<Prioridade, PrioridadeView> {
    override fun map(i: Prioridade): PrioridadeView {
        return PrioridadeView(
            prioridadeId = i.prioridadeId,
            nome = i.nome,
            ordem = i.ordem,
            horasPrimeiraResposta = i.horasPrimeiraResposta,
            horasSolucao = i.horasSolucao,
            ativo = i.ativo
        )
    }
}
