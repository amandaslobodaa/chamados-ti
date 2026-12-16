package projeto.api_chamados.mapper

import org.springframework.stereotype.Component
import projeto.api_chamados.dto.ChamadoComentarioView
import projeto.api_chamados.model.ChamadoComentario

@Component
class ChamadoComentarioViewMapper(
    private val usuarioViewMapper: UsuarioViewMapper
) : Mapper<ChamadoComentario, ChamadoComentarioView> {
    override fun map(i: ChamadoComentario): ChamadoComentarioView {
        return ChamadoComentarioView(
            chamadoComentarioId = i.chamadoComentarioId,
            autor = usuarioViewMapper.map(i.autor),
            texto = i.texto,
            interno = i.interno,
            criadoEm = i.criadoEm,
        )
    }
}
