package projeto.api_chamados.mapper

import org.springframework.stereotype.Component
import projeto.api_chamados.dto.ChamadoDetalhesView
import projeto.api_chamados.model.Chamado

@Component
class ChamadoDetalhesViewMapper(
    private val usuarioViewMapper: UsuarioViewMapper
) : Mapper<Chamado, ChamadoDetalhesView> {
    override fun map(i: Chamado): ChamadoDetalhesView {
        return ChamadoDetalhesView(
            chamadoId = i.chamadoId,
            abertoEm = i.abertoEm,
            solicitante = usuarioViewMapper.map(i.solicitante),
            prazoPrimeiraResposta = i.prazoPrimeiraResposta,
            prazoSolucao = i.prazoSolucao,
            primeiraRespostaEm = i.primeiraRespostaEm,
            resolvidoEm = i.resolvidoEm,
            fechadoEm = i.fechadoEm,
            canceladoEm = i.canceladoEm,
            avaliadoEm = i.avaliadoEm,
            motivoCancelamento = i.motivoCancelamento,
            version = i.version
        )
    }
}
