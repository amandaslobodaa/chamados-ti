package projeto.api_chamados.mapper

import org.springframework.stereotype.Component
import projeto.api_chamados.dto.NovoChamado
import projeto.api_chamados.model.Categoria
import projeto.api_chamados.model.Chamado
import projeto.api_chamados.model.Prioridade
import projeto.api_chamados.model.Status
import projeto.api_chamados.model.Usuario
import java.time.OffsetDateTime

@Component
class ChamadoMapper {
    fun map(
            i: NovoChamado,
            numero: String,
            categoria: Categoria,
            prioridade: Prioridade,
            solicitante: Usuario,
            registradoPor: Usuario,
            abertoEm: OffsetDateTime,
            prazoPrimeiraResposta: OffsetDateTime,
            prazoSolucao: OffsetDateTime
    ): Chamado {
        return Chamado(
            numero = numero,
            titulo = i.titulo,
            descricao = i.descricao,
            status = Status.ABERTO,
            categoria = categoria,
            prioridade = prioridade,
            solicitante = solicitante,
            registradoPor = registradoPor,
            abertoEm = abertoEm,
            prazoPrimeiraResposta = prazoPrimeiraResposta,
            prazoSolucao = prazoSolucao
        )
    }
}