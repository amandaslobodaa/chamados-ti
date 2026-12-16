package projeto.api_chamados.mapper

import org.springframework.stereotype.Component
import projeto.api_chamados.dto.ChamadoAnexoView
import projeto.api_chamados.model.Chamado
import projeto.api_chamados.model.ChamadoAnexo

@Component
class ChamadoAnexoViewMapper(
    private val usuarioViewMapper: UsuarioViewMapper
) : Mapper<ChamadoAnexo, ChamadoAnexoView> {
    override fun map(i: ChamadoAnexo): ChamadoAnexoView {
        return ChamadoAnexoView(
            chamadoAnexoId = i.chamadoAnexoId,
            enviadoPor = usuarioViewMapper.map(i.enviadoPor),
            nomeOriginal = i.nomeOriginal,
            tipoConteudo = i.tipoConteudo,
            tamanhoBytes = i.tamanhoBytes,
            criadoEm = i.criadoEm
        )
    }
}
