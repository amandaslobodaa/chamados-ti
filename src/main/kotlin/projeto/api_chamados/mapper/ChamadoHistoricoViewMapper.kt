package projeto.api_chamados.mapper

import org.springframework.stereotype.Component
import projeto.api_chamados.dto.ChamadoHistoricoView
import projeto.api_chamados.model.ChamadoHistorico

@Component
class ChamadoHistoricoViewMapper(
    private val usuarioViewMapper: UsuarioViewMapper
) : Mapper<ChamadoHistorico, ChamadoHistoricoView> {
    override fun map(i: ChamadoHistorico): ChamadoHistoricoView {
        return ChamadoHistoricoView(
            chamadoHistoricoId = i.chamadoHistoricoId,
            usuario = i.usuario?.let { usuarioViewMapper.map(it) },
            campo = i.campo,
            valorAnterior = i.valorAnterior,
            valorNovo = i.valorNovo,
            observacao = i.observacao,
            criadoEm = i.criadoEm
        )
    }
}
