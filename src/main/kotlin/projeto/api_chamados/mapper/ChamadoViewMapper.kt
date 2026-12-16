package projeto.api_chamados.mapper

import org.springframework.stereotype.Component
import projeto.api_chamados.dto.ChamadoView
import projeto.api_chamados.model.Chamado

@Component
class ChamadoViewMapper(
    private val usuarioViewMapper: UsuarioViewMapper,
    private val usuarioDetalhesViewMapper: UsuarioDetalhesViewMapper
) : Mapper<Chamado, ChamadoView> {
    override fun map(i: Chamado): ChamadoView {
        return ChamadoView(
            chamadoId = i.chamadoId,
            numero = i.numero,
            titulo = i.titulo,
            descricao = i.descricao,
            status = i.status,
            nomeCategoria = i.categoria.nome,
            prioridade = i.prioridade.nome,
            registradoPor = usuarioViewMapper.map(i.registradoPor),
            responsavel = i.responsavel?.let { usuarioDetalhesViewMapper.map(it) },
            solucao = i.solucao,
            avaliacaoNota = i.avaliacaoNota,
            avaliacaoComentario = i.avaliacaoComentario
        )
    }
}
